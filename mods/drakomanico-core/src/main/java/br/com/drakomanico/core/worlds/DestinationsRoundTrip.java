package br.com.drakomanico.core.worlds;

import br.com.drakomanico.core.DrakomanicoCore;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Round-trip test for a disposable copy of the production server configuration. */
@Mod.EventBusSubscriber(modid = DrakomanicoCore.MOD_ID)
public final class DestinationsRoundTrip {
    private DestinationsRoundTrip() {}

    @SubscribeEvent
    public static void afterStartup(ServerStartedEvent event) {
        if (!Boolean.getBoolean("drako.destinations.roundtrip")) return;
        var server = event.getServer();
        if (!server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
                .toAbsolutePath().normalize().getFileName().toString().equals("DRAKO-DESTINOS-050")) return;

        var world = server.overworld();
        var origin = world.getSharedSpawnPos().atY(170);
        world.setBlockAndUpdate(origin.below(), Blocks.STONE.defaultBlockState());
        world.setBlockAndUpdate(origin, Blocks.AIR.defaultBlockState());
        world.setBlockAndUpdate(origin.above(), Blocks.AIR.defaultBlockState());
        var scout = new ServerPlayer(server, world, new GameProfile(UUID.randomUUID(), "Destinos050"));
        scout.connection = new ServerGamePacketListenerImpl(server, new Connection(PacketFlow.SERVERBOUND) {
            @Override public boolean isConnected() { return true; }
            @Override public void send(Packet<?> packet) {}
            @Override public void send(Packet<?> packet, PacketSendListener listener) {}
        }, scout) {
            @Override public void send(Packet<?> packet) {}
        };
        scout.setGameMode(GameType.SURVIVAL);
        scout.setPos(origin.getX() + 0.25, origin.getY(), origin.getZ() + 0.75);
        scout.setYRot(31);
        scout.getInventory().setItem(0, new ItemStack(Items.IRON_SWORD));
        scout.getInventory().getItem(0).getOrCreateTag().putString("drako_probe", "preserve");
        scout.setExperienceLevels(12);
        ListTag inventory = scout.getInventory().save(new ListTag());
        var start = scout.position();

        try {
            ThemedWorlds.enter(scout, Level.NETHER);
            check(scout.level().dimension().equals(Level.NETHER), "Nether arrival");
            check(ThemedWorlds.safe(scout.serverLevel(), scout.blockPosition()), "safe arrival");
            check(WorldTravelStore.get(server).point(scout.getUUID()) != null, "return recorded");
            ThemedWorlds.leave(scout);
            check(scout.level().dimension().equals(Level.OVERWORLD) && scout.position().equals(start)
                && Math.abs(scout.getYRot() - 31) < .01, "return position and orientation");
            check(WorldTravelStore.get(server).point(scout.getUUID()) == null, "return cleared");
            check(inventory.equals(scout.getInventory().save(new ListTag())) && scout.experienceLevel == 12,
                "inventory and experience");
            DrakomanicoCore.LOGGER.info("DRAKO050 ROUND TRIP PASS: arrival, return, inventory and XP");
        } finally {
            scout.serverLevel().removePlayerImmediately(scout, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
            WorldTravelStore.get(server).finish(scout.getUUID());
        }
    }

    private static void check(boolean ok, String description) {
        if (!ok) throw new IllegalStateException("Destinations round trip: " + description);
    }
}
