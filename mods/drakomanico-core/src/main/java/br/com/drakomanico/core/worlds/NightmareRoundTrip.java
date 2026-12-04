package br.com.drakomanico.core.worlds;

import br.com.drakomanico.core.DrakomanicoCore;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = DrakomanicoCore.MOD_ID)
public final class NightmareRoundTrip {
    private NightmareRoundTrip() {}

    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        var server = event.getServer();
        if (!Boolean.getBoolean("drako.nightmare.probe") || !server.getWorldPath(LevelResource.ROOT)
            .normalize().getFileName().toString().equals("DRAKO-PESADELO-051")) return;
        var overworld = server.overworld();
        var origin = overworld.getSharedSpawnPos().atY(180);
        overworld.setBlockAndUpdate(origin.below(), Blocks.STONE.defaultBlockState());
        var scout = new ServerPlayer(server, overworld, new GameProfile(UUID.randomUUID(), "PesadeloProbe"));
        scout.connection = new ServerGamePacketListenerImpl(server, new Connection(PacketFlow.SERVERBOUND) {
            @Override public boolean isConnected() { return true; }
            @Override public void send(Packet<?> packet) {}
            @Override public void send(Packet<?> packet, PacketSendListener listener) {}
        }, scout) {
            @Override public void send(Packet<?> packet) {}
        };
        scout.setGameMode(GameType.SURVIVAL);
        scout.setPos(origin.getX() + .25, origin.getY(), origin.getZ() + .75);
        scout.setYRot(28);
        var start = scout.position();
        var store = WorldTravelStore.get(server);
        try {
            denied(() -> NightmareExpedition.enter(scout), "inventário sem pedra");
            check(store.point(scout.getUUID()) == null, "origem criada após rejeição");
            check(MinecraftForge.EVENT_BUS.post(new EntityTravelToDimensionEvent(scout, NightmareExpedition.DIMENSION)),
                "teleporte externo de entrada");
            var stone = new ItemStack(NightmareExpedition.STONE.get(), 2);
            scout.getInventory().setItem(0, stone);
            NightmareExpedition.enter(scout);
            var nightmare = scout.serverLevel();
            check(nightmare.dimension().equals(NightmareExpedition.DIMENSION) && stone.getCount() == 2, "entrada");
            check(!nightmare.dimensionType().hasSkyLight() && ThemedWorlds.safe(nightmare, scout.blockPosition()), "escuridão e chegada");
            check(store.sanctuary() != null && nightmare.getBlockState(store.sanctuary()).is(Blocks.LODESTONE), "santuário");
            countOre(nightmare, scout.blockPosition());
            if (ModList.get().isLoaded("cave_dweller")) {
                var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("cave_dweller", "cave_dweller"));
                check(type != null, "registro do habitante");
                var outside = type.create(overworld);
                var inside = type.create(nightmare);
                check(outside != null && inside != null, "entidades do habitante");
                outside.setPos(start);
                inside.setPos(scout.position().add(4, 0, 0));
                check(!overworld.addFreshEntity(outside), "habitante entrou no Overworld");
                check(nightmare.addFreshEntity(inside), "habitante não entrou no Pesadelo");
                check(MinecraftForge.EVENT_BUS.post(new EntityTravelToDimensionEvent(inside, Level.OVERWORLD)),
                    "habitante atravessou a fronteira");
                inside.discard();
                DrakomanicoCore.LOGGER.info("DRAKO051 DWELLER PASS: rejected outside, accepted inside, outbound travel denied");
            }
            denied(() -> ThemedWorlds.leave(scout), "volta pelo Hub");
            check(WaystoneRules.restricted(nightmare), "Waystones");
            check(MinecraftForge.EVENT_BUS.post(new EntityTravelToDimensionEvent(scout, Level.OVERWORLD)),
                "teleporte externo de saída");
            scout.teleportTo(overworld, start.x, start.y, start.z, 28, 0);
            check(scout.serverLevel() == nightmare && stone.getCount() == 2, "teleporte direto recusado");
            for (var pos : BlockPos.betweenClosed(origin.offset(-4, 0, -4), origin.offset(4, 4, 4)))
                overworld.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
            denied(() -> NightmareExpedition.returnWithStone(scout, stone), "origem obstruída");
            check(scout.serverLevel() == nightmare && stone.getCount() == 2 && store.inNightmare(scout.getUUID()),
                "falha preserva pedra e origem");
            overworld.setBlockAndUpdate(origin, Blocks.AIR.defaultBlockState());
            overworld.setBlockAndUpdate(origin.above(), Blocks.AIR.defaultBlockState());
            NightmareExpedition.returnWithStone(scout, stone);
            check(scout.serverLevel() == overworld && scout.position().equals(start) && scout.getYRot() == 28,
                "posição e orientação");
            check(stone.getCount() == 1 && store.point(scout.getUUID()) == null, "uma carga por retorno");
            denied(() -> NightmareExpedition.returnWithStone(scout, stone), "repetição do retorno");
            DrakomanicoCore.LOGGER.info("DRAKO051 PROBE PASS: entry, darkness, sanctuary, external-route rejection, failure preserves charge and normal stone return");
        } finally {
            scout.serverLevel().removePlayerImmediately(scout, Entity.RemovalReason.DISCARDED);
            store.finish(scout.getUUID());
        }
    }

    private static void denied(Runnable action, String description) {
        try { action.run(); }
        catch (IllegalStateException expected) { return; }
        throw new IllegalStateException("Nightmare probe should reject: " + description);
    }

    private static void countOre(ServerLevel level, BlockPos center) {
        int iron = 0, gold = 0, diamond = 0;
        var pos = new BlockPos.MutableBlockPos();
        for (int cx = (center.getX() >> 4) - 1; cx <= (center.getX() >> 4) + 1; cx++) {
            for (int cz = (center.getZ() >> 4) - 1; cz <= (center.getZ() >> 4) + 1; cz++) {
                var chunk = level.getChunk(cx, cz);
                for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = -61; y <= 35; y++) {
                    var state = chunk.getBlockState(pos.set((cx << 4) + x, y, (cz << 4) + z));
                    if (state.is(Blocks.IRON_ORE) || state.is(Blocks.DEEPSLATE_IRON_ORE)) iron++;
                    if (state.is(Blocks.GOLD_ORE) || state.is(Blocks.DEEPSLATE_GOLD_ORE)) gold++;
                    if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)) diamond++;
                }
            }
        }
        check(iron > 0 && gold > 0 && diamond > 0, "presença de ferro, ouro e diamante");
        DrakomanicoCore.LOGGER.info("DRAKO051 ORE SAMPLE 9 chunks Y -61..35 iron={} gold={} diamond={}", iron, gold, diamond);
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new IllegalStateException("Nightmare probe failed: " + description);
    }
}
