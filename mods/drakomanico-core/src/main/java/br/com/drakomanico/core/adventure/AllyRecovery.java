package br.com.drakomanico.core.adventure;

import br.com.drakomanico.core.AlphaConfig;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Short rescue window before a normal death. Never copies or transfers inventory. */
@Mod.EventBusSubscriber(modid = DrakomanicoCore.MOD_ID)
public final class AllyRecovery {
    private static final String DEADLINE = "drako_rescue_until";
    private static final String X = "drako_rescue_x";
    private static final String Y = "drako_rescue_y";
    private static final String Z = "drako_rescue_z";
    private static final String LAST_RESCUE = "drako_last_rescue";
    private static final int WINDOW = 20 * 30;

    private AllyRecovery() {}

    public static boolean isDowned(ServerPlayer player) {
        return player.getPersistentData().contains(DEADLINE, net.minecraft.nbt.Tag.TAG_LONG);
    }

    private static long tick(ServerPlayer player) {
        return player.server.overworld().getGameTime();
    }

    private static boolean canHelp(ServerPlayer helper, ServerPlayer target) {
        return helper != target && helper.level() == target.level() && helper.isAlive()
            && !helper.isCreative() && !helper.isSpectator() && !helper.isPassenger()
            && !isDowned(helper)
            && (target.getTeam() == null || helper.isAlliedTo(target));
    }

    private static void clear(ServerPlayer player) {
        var data = player.getPersistentData();
        data.remove(DEADLINE);
        data.remove(X);
        data.remove(Y);
        data.remove(Z);
        player.setForcedPose(null);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void beforeDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (isDowned(player)) {
            clear(player);
            return;
        }
        if (!AlphaConfig.integrated() || !net.minecraftforge.fml.ModList.get().isLoaded("corpse")
            || player.isCreative() || player.isSpectator()
            || br.com.drakomanico.core.worlds.WaystoneRules.restricted(player.level()) || player.isPassenger() || !player.onGround()
            || player.isOnFire() || player.isInWaterOrBubble()
            || event.getSource().getEntity() instanceof net.minecraft.world.entity.player.Player
            || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        var history = player.getPersistentData();
        if (history.contains(LAST_RESCUE) && tick(player) - history.getLong(LAST_RESCUE) < 1200) return;
        boolean helperNearby = player.server.getPlayerList().getPlayers().stream()
            .anyMatch(helper -> canHelp(helper, player) && helper.distanceToSqr(player) <= 32 * 32);
        if (!helperNearby) return;

        event.setCanceled(true);
        player.setHealth(1f);
        player.setDeltaMovement(Vec3.ZERO);
        player.setForcedPose(Pose.SWIMMING);
        var data = player.getPersistentData();
        data.putLong(DEADLINE, tick(player) + WINDOW);
        data.putDouble(X, player.getX());
        data.putDouble(Y, player.getY());
        data.putDouble(Z, player.getZ());
        player.displayClientMessage(Component.literal("Caído. Um aliado pode usar agachar + botão direito para levantar você."), false);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
            || !isDowned(player)) return;
        var data = player.getPersistentData();
        long remaining = data.getLong(DEADLINE) - tick(player);
        if (remaining <= 0 || !AlphaConfig.integrated()) {
            // Leave the marker until the final death event to prevent a second rescue window.
            player.hurt(player.damageSources().genericKill(), Float.MAX_VALUE);
            return;
        }
        player.setForcedPose(Pose.SWIMMING);
        player.setDeltaMovement(Vec3.ZERO);
        double x = data.getDouble(X), y = data.getDouble(Y), z = data.getDouble(Z);
        if (player.distanceToSqr(x, y, z) > 0.16) {
            player.connection.teleport(x, y, z, player.getYRot(), player.getXRot());
        }
        if (remaining % 20 == 0) {
            player.displayClientMessage(Component.literal("Resgate: " + (remaining / 20) + " s"), true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer helper)) return;
        if (isDowned(helper)) {
            event.setCanceled(true);
            return;
        }
        if (!(event.getTarget() instanceof ServerPlayer target) || !isDowned(target)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getHand() != InteractionHand.MAIN_HAND || !helper.isShiftKeyDown()
            || !canHelp(helper, target) || helper.distanceToSqr(target) > 9
            || !helper.hasLineOfSight(target) || tick(target) >= target.getPersistentData().getLong(DEADLINE)) {
            return;
        }
        clear(target);
        target.getPersistentData().putLong(LAST_RESCUE, tick(target));
        target.setHealth(Math.max(1f, target.getMaxHealth() * 0.30f));
        target.invulnerableTime = Math.max(target.invulnerableTime, 40);
        target.displayClientMessage(Component.literal("Seu aliado levantou você."), true);
        helper.displayClientMessage(Component.literal("Aliado reanimado."), true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attack(LivingAttackEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && isDowned(attacker)
            || event.getEntity() instanceof ServerPlayer target && isDowned(target)
               && !event.getSource().is(DamageTypes.GENERIC_KILL)
               && !event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) event.setCanceled(true);
    }

    @SubscribeEvent public static void heal(LivingHealEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isDowned(player)) event.setCanceled(true);
    }

    @SubscribeEvent public static void travel(EntityTravelToDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isDowned(player)) event.setCanceled(true);
    }

    @SubscribeEvent public static void useItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity() instanceof ServerPlayer player && isDowned(player)) event.setCanceled(true);
    }

    @SubscribeEvent public static void useBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && isDowned(player)) event.setCanceled(true);
    }

    @SubscribeEvent public static void breakBlock(net.minecraftforge.event.level.BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player && isDowned(player)) event.setCanceled(true);
    }
}
