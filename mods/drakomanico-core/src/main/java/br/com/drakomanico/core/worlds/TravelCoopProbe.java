package br.com.drakomanico.core.worlds;

import br.com.drakomanico.core.DrakomanicoCore;
import br.com.drakomanico.core.adventure.RiftAdventure;
import br.com.drakomanico.core.dungeon.FortressProtection;
import java.lang.reflect.Proxy;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.waystones.api.IWaystoneTeleportContext;
import net.blay09.mods.waystones.api.TeleportDestination;
import net.blay09.mods.waystones.api.WaystoneTeleportEvent;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Explicit smoke for a disposable server with the pinned Waystones/Balm pair. */
@Mod.EventBusSubscriber(modid = DrakomanicoCore.MOD_ID)
public final class TravelCoopProbe {
    private TravelCoopProbe() {}

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("drako.travel048.probe")) return;
        var server = event.getServer();
        var overworld = server.overworld();
        var nether = server.getLevel(Level.NETHER);
        var landing = ThemedWorlds.netherLanding(nether, overworld.getSharedSpawnPos());
        check(ThemedWorlds.safe(nether, landing) && landing.getY() < 119, "Nether landing");
        check(server.getCommands().getDispatcher().findNode(java.util.List.of("drako", "mundos", "nether")) != null,
              "Nether command");
        var fortress = server.getLevel(FortressProtection.DIMENSION);
        var rift = server.getLevel(RiftAdventure.ARENA);
        check(!cancels(overworld,overworld), "local Overworld warp");
        check(cancels(overworld,nether), "cross-dimension warp");
        check(cancels(fortress,fortress) && cancels(overworld,fortress) && cancels(fortress,overworld), "Fortress warps");
        check(cancels(rift,rift) && cancels(overworld,rift) && cancels(rift,overworld), "Rift warps");
        DrakomanicoCore.LOGGER.info("DRAKO048 PROBE PASS: Nether landing {}, command and eight Waystones routes",landing);
    }

    private static boolean cancels(ServerLevel from,ServerLevel to) {
        var entity = EntityType.ARMOR_STAND.create(from);
        var destination = new TeleportDestination(to, Vec3.ZERO, Direction.NORTH);
        var context = (IWaystoneTeleportContext) Proxy.newProxyInstance(
            IWaystoneTeleportContext.class.getClassLoader(), new Class<?>[]{IWaystoneTeleportContext.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "getEntity" -> entity;
                case "getDestination" -> destination;
                default -> throw new UnsupportedOperationException(method.getName());
            });
        var event = new WaystoneTeleportEvent.Pre(context);
        Balm.getEvents().fireEvent(event);
        return event.isCanceled();
    }

    private static void check(boolean condition,String description) {
        if(!condition)throw new IllegalStateException("DRAKO048 probe failed: " + description);
    }
}
