package br.com.drakomanico.core;

import br.com.drakomanico.core.profile.CharacterProfile;
import br.com.drakomanico.core.profile.ProfileStore;
import br.com.drakomanico.core.rpg.ProgressionRules;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(DrakomanicoCore.MOD_ID)
public final class DrakomanicoCore {
    public static final String MOD_ID = "drakomanico_core";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DrakomanicoCore(FMLJavaModLoadingContext context) {
        br.com.drakomanico.core.worlds.WorldGeneration.register(context.getModEventBus());
        br.com.drakomanico.core.worlds.NightmareExpedition.registerItem(context.getModEventBus());
        br.com.drakomanico.core.martial.MartialIntegration.register(context.getModEventBus());
        br.com.drakomanico.core.decor.CoreDecorations.register(context.getModEventBus());
        br.com.drakomanico.core.gear.GearRegistration.register(context.getModEventBus());
        br.com.drakomanico.core.inventory.InventoryRegistration.register(context.getModEventBus());
        context.registerConfig(ModConfig.Type.COMMON, AlphaConfig.SPEC);
        context.registerConfig(ModConfig.Type.SERVER, CoreConfig.SPEC);
        context.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        RpgNetwork.init();
        br.com.drakomanico.core.starter.StarterNetwork.init();
        br.com.drakomanico.core.starter.IntroNetwork.init();
        br.com.drakomanico.core.atlas.AtlasNetwork.init();
        br.com.drakomanico.core.companions.CompanionNetwork.init();
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
        MinecraftForge.EVENT_BUS.addListener(this::onLogin);
        MinecraftForge.EVENT_BUS.addListener(br.com.drakomanico.core.companions.CompanionSafety::onAttack);
        if(Boolean.getBoolean("drako.companions.probe"))MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ServerTickEvent e)->{
            if(e.phase==net.minecraftforge.event.TickEvent.Phase.END)net.minecraft.gametest.framework.GameTestTicker.SINGLETON.tick();
        });
        LOGGER.info("DRAKO CORE 0.12.0: Bestiary draft, optional Pet Vault view and attributed owner damage protection");
    }

    private void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        try {
            var profiles=ProfileStore.get(player.server);boolean fresh=!profiles.contains(player.getUUID())&&!player.getPersistentData().contains(br.com.drakomanico.core.starter.StarterService.KEY);
            profiles.getOrCreate(player.getUUID(), player.getGameProfile().getName());
            RpgSystem.refresh(player,true);
            if(fresh||br.com.drakomanico.core.starter.IntroService.pending(player))br.com.drakomanico.core.starter.IntroService.begin(player);
            else br.com.drakomanico.core.starter.IntroNetwork.sync(player,"");
            player.sendSystemMessage(Component.literal("[Drakomanico] F6: personagem • F7: HUD • /drako perfil"));
        } catch (IllegalArgumentException | IllegalStateException error) {
            LOGGER.error("DRAKO CORE: profile writes blocked: {}", error.getMessage());
            player.sendSystemMessage(Component.literal("[Drakomanico] Dados protegidos: " + error.getMessage()));
        }
    }

    private void registerCommands(RegisterCommandsEvent event) {
        // Forge disables automatic GameTest discovery in production. This explicit lab-only
        // harness exercises the published, obfuscated JARs instead of a differently mapped dev run.
        if(Boolean.getBoolean("drako.companions.probe")) {
            net.minecraft.gametest.framework.GlobalTestReporter.replaceWith(new br.com.drakomanico.core.companions.CompanionProbeReporter());
            if(Boolean.getBoolean("drako.alpha.integration.probe")){net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.worlds.WorldDistributionGameTests.class);net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.dungeon.AlphaIntegrationGameTests.class);}
            else if(Boolean.getBoolean("drako.worlds.distribution.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.worlds.WorldDistributionGameTests.class);
            else if(Boolean.getBoolean("drako.worlds.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.worlds.ThemedWorldsGameTests.class);
            else if(Boolean.getBoolean("drako.fortress.protection.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.dungeon.FortressProtectionGameTests.class);
            else if(Boolean.getBoolean("drako.fortress.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.dungeon.FortressLabGameTests.class);
            else if(Boolean.getBoolean("drako.starter.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.starter.StarterGameTests.class);
            else if(Boolean.getBoolean("drako.interface.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.integration.InterfaceIntegrationGameTests.class);
            else if(Boolean.getBoolean("drako.naming.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.profile.ProfileNamingGameTests.class);
            else if(Boolean.getBoolean("drako.rift.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.adventure.RiftRecoveryGameTests.class);
            else if(Boolean.getBoolean("drako.fortress.consolidation.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.dungeon.FortressConsolidationGameTests.class);
            else if(Boolean.getBoolean("drako.encounters.probe")){net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.encounters.EncounterGameTests.class);}
            else if(Boolean.getBoolean("drako.martial.arsenal.probe")){net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.martial.MartialDynamicGameTests.class);net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.martial.MartialArsenalGameTests.class);}
            else if(Boolean.getBoolean("drako.martial.dynamic.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.martial.MartialDynamicGameTests.class);
            else if(Boolean.getBoolean("drako.martial.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.martial.MartialGameTests.class);
            else if(Boolean.getBoolean("drako.rifts.fortress.probe")){net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.dungeon.FortressLabGameTests.class);if(!Boolean.getBoolean("drako.fortress.resume")){net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.adventure.RiftRecoveryGameTests.class);net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.adventure.RiftSafetyGameTests.class);net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.dungeon.FortressProtectionGameTests.class);}}
            else if(Boolean.getBoolean("drako.combat.progression.probe")){net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.gear.GearGameTests.class);net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.gear.CombatProgressionGameTests.class);}
            else if(Boolean.getBoolean("drako.gear.probe"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.gear.GearGameTests.class);
            else if(Boolean.getBoolean("drako.companions.review.probe")){if(!Boolean.getBoolean("drako.companions.persistence.verify")){net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.companions.CompanionAlphaGameTests.class);net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.companions.CompanionRecoveryGameTests.class);}net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.companions.CompanionPersistenceGameTests.class);}
            else if(Boolean.getBoolean("drako.companions.probe.alphaOnly"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.companions.CompanionAlphaGameTests.class);
            else if(Boolean.getBoolean("drako.companions.probe.bonusOnly"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.companions.CompanionBonusGameTests.class);
            else if(Boolean.getBoolean("drako.companions.probe.recoveryOnly"))net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.companions.CompanionRecoveryGameTests.class);
            else net.minecraft.gametest.framework.GameTestRegistry.register(br.com.drakomanico.core.companions.CompanionGameTests.class);
            if(Boolean.getBoolean("drako.companions.probe.nativeTests")) {
                try { net.minecraft.gametest.framework.GameTestRegistry.register(Class.forName("net.creativity0.petvault.gametest.ForgeGameTests")); }
                catch(ClassNotFoundException ex) { LOGGER.warn("DRAKO COMPANIONS PROBE: Pet Vault tests unavailable"); }
            }
            net.minecraft.gametest.framework.TestCommand.register(event.getDispatcher());
            LOGGER.info("DRAKO COMPANIONS PROBE: explicit disposable-world test harness enabled");
        }
        br.com.drakomanico.core.worlds.ThemedWorlds.register(event.getDispatcher());
        br.com.drakomanico.core.atlas.WorldNuclei.register(event.getDispatcher());
        br.com.drakomanico.core.adventure.RiftAdventure.register(event.getDispatcher());
        event.getDispatcher().register(Commands.literal("drako")
            .then(Commands.literal("status").executes(ctx -> {
                ctx.getSource().sendSuccess(() -> Component.literal("Drakomanico Core 0.12.0 | esquema 3 | HUD + atributos + especializações | XP por abates hostis: "+CoreConfig.AUTO_XP.get()+" | personagem deste save"), false);
                return 1;
            }))
            .then(Commands.literal("perfil")
                .executes(ctx -> show(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                .then(Commands.literal("nome").then(Commands.argument("nome", StringArgumentType.greedyString()).executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    try {
                        ProfileStore store = ProfileStore.get(ctx.getSource().getServer());
                        store.getOrCreate(player.getUUID(), player.getGameProfile().getName());
                        store.rename(player.getUUID(), StringArgumentType.getString(ctx, "nome"));
                        return show(ctx.getSource(), player);
                    } catch (IllegalArgumentException | IllegalStateException error) { return fail(ctx.getSource(), error); }
                }))))
            .then(Commands.literal("admin").requires(source -> source.hasPermission(2))
                .then(Commands.literal("diagnostico").executes(ctx -> RegistryDiagnostics.export(ctx.getSource())))
                .then(Commands.literal("redefinir").then(Commands.argument("jogador",EntityArgument.player()).executes(ctx->{
                    var target=EntityArgument.getPlayer(ctx,"jogador");
                    try {var store=ProfileStore.get(target.server);store.getOrCreate(target.getUUID(),target.getGameProfile().getName());store.resetBuild(target.getUUID());RpgSystem.refresh(target,true);return show(ctx.getSource(),target);}catch(RuntimeException ex){return fail(ctx.getSource(),ex);}
                })))
                .then(Commands.literal("xp").then(Commands.literal("add")
                    .then(Commands.argument("jogador", EntityArgument.player())
                        .then(Commands.argument("valor", LongArgumentType.longArg(1, CharacterProfile.MAX_GRANT)).executes(ctx -> {
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "jogador");
                            try {
                                ProfileStore store = ProfileStore.get(ctx.getSource().getServer());
                                store.getOrCreate(target.getUUID(), target.getGameProfile().getName());
                                store.grant(target.getUUID(), LongArgumentType.getLong(ctx, "valor"));
                                return show(ctx.getSource(), target);
                            } catch (IllegalArgumentException | IllegalStateException error) { return fail(ctx.getSource(), error); }
                        })))))));
    }

    private static int show(CommandSourceStack source, ServerPlayer player) {
        try {
            CharacterProfile profile = ProfileStore.get(source.getServer()).getOrCreate(player.getUUID(), player.getGameProfile().getName());
            ProgressionRules rules = CoreConfig.rules();
            int level = rules.levelFor(profile.xp());
            String next = level == rules.maxLevel() ? "nível máximo" : "próximo nível em " + rules.xpForLevel(level + 1) + " XP totais";
            source.sendSuccess(() -> Component.literal("[Drakomanico] " + profile.name() + " | nível " + level + " | XP " + profile.xp() + " | " + next + " | personagem " + profile.id()), false);
            return level;
        } catch (IllegalArgumentException | IllegalStateException error) { return fail(source, error); }
    }

    private static int fail(CommandSourceStack source, RuntimeException error) {
        source.sendFailure(Component.literal("[Drakomanico] " + error.getMessage()));
        return 0;
    }
}











