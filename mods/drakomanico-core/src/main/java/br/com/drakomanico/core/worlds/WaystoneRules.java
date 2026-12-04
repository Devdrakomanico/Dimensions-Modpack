package br.com.drakomanico.core.worlds;

import br.com.drakomanico.core.AlphaConfig;
import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.adventure.AllyRecovery;
import br.com.drakomanico.core.dungeon.FortressProtection;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.waystones.api.WaystoneTeleportEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/** Uses the Waystones pre-warp event, including scrolls and warp plates. */
@Mod.EventBusSubscriber(modid = DrakomanicoCore.MOD_ID)
public final class WaystoneRules {
    private WaystoneRules() {}

    @Mod.EventBusSubscriber(modid = DrakomanicoCore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        private Setup() {}
        @SubscribeEvent public static void setup(FMLCommonSetupEvent event) {
            if (ModList.get().isLoaded("waystones") && ModList.get().isLoaded("balm")) {
                event.enqueueWork(Bridge::register);
            }
        }
    }

    private static final class Bridge {
        private static void register() {
            Balm.getEvents().onEvent(WaystoneTeleportEvent.Pre.class, Bridge::beforeWarp);
            DrakomanicoCore.LOGGER.info("DRAKO WAYSTONES: pre-warp protection registered");
        }

        private static void beforeWarp(WaystoneTeleportEvent.Pre event) {
            if (!AlphaConfig.integrated()) return;
            var traveler = event.getContext().getEntity();
            var destination = event.getDestination();
            if (destination == null || restricted(traveler.level()) || restricted(destination.getLevel())
                || !traveler.level().dimension().equals(destination.getLevel().dimension())
                || traveler instanceof ServerPlayer player && AllyRecovery.isDowned(player)) {
                event.setCanceled(true);
                if (traveler instanceof ServerPlayer player) {
                    player.displayClientMessage(Component.literal(
                        "Waystones só funcionam na mesma dimensão, fora de dungeons e rupturas."), true);
                }
            }
        }
    }

    public static boolean restricted(Level level) {
        var dimension = level.dimension();
        return dimension.equals(FortressProtection.DIMENSION)
            || dimension.equals(NightmareExpedition.DIMENSION)
            || dimension.location().toString().equals("drakomanico_core:ruptura_carmesim");
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void place(BlockEvent.EntityPlaceEvent event) {
        if (AlphaConfig.integrated() && event.getLevel() instanceof Level level && !level.isClientSide
            && restricted(level) && BuiltInRegistries.BLOCK.getKey(event.getPlacedBlock().getBlock())
                .getNamespace().equals("waystones")) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void useBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!AlphaConfig.integrated() || event.getLevel().isClientSide || !restricted(event.getLevel())) return;
        var block = event.getLevel().getBlockState(event.getPos()).getBlock();
        if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals("waystones")
            || BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()).getNamespace().equals("waystones")) {
            event.setCancellationResult(InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void useItem(PlayerInteractEvent.RightClickItem event) {
        if (AlphaConfig.integrated() && !event.getLevel().isClientSide && restricted(event.getLevel())
            && BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()).getNamespace().equals("waystones")) {
            event.setCancellationResult(InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }
}
