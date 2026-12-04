package br.com.drakomanico.core.dungeon;

import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.LivingDestroyBlockEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Event-driven laboratory protection. No tick listener, chunk ticket or client renderer. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class FortressProtection {
    public static final ResourceKey<Level> DIMENSION=ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,new ResourceLocation("drako_fort_test","fortress"));
    private static boolean enabled(){return Boolean.getBoolean("drako.fortress.protection")||br.com.drakomanico.core.AlphaConfig.integrated();}
    public static boolean protectedLevel(LevelAccessor accessor){
        return enabled()&&accessor instanceof Level l&&!l.isClientSide&&l.dimension().equals(DIMENSION);
    }
    public static boolean puzzleLever(BlockPos p){
        return FortressProtectionPolicy.puzzleLever(p.getX(),p.getY(),p.getZ());
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void breakBlock(BlockEvent.BreakEvent e){if(protectedLevel(e.getLevel()))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void place(BlockEvent.EntityPlaceEvent e){if(protectedLevel(e.getLevel()))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void piston(PistonEvent.Pre e){if(protectedLevel(e.getLevel()))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void explosion(ExplosionEvent.Detonate e){if(protectedLevel(e.getLevel()))e.getAffectedBlocks().clear();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void mob(EntityMobGriefingEvent e){if(protectedLevel(e.getEntity().level()))e.setResult(Event.Result.DENY);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void destroy(LivingDestroyBlockEvent e){if(protectedLevel(e.getEntity().level()))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void bucket(FillBucketEvent e){if(protectedLevel(e.getLevel()))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void fluid(BlockEvent.FluidPlaceBlockEvent e){if(protectedLevel(e.getLevel()))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void source(BlockEvent.CreateFluidSourceEvent e){if(protectedLevel(e.getLevel()))e.setResult(Event.Result.DENY);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void trample(BlockEvent.FarmlandTrampleEvent e){if(protectedLevel(e.getLevel()))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void blockUse(PlayerInteractEvent.RightClickBlock e){
        if(!protectedLevel(e.getLevel()))return;
        // Deny held-item placement even at an allowed lever. Never un-cancel another mod's veto.
        e.setUseItem(Event.Result.DENY);
        if(puzzleLever(e.getPos())&&e.getLevel().getBlockState(e.getPos()).is(Blocks.LEVER))return;
        e.setUseBlock(Event.Result.DENY);
        // Let combat/food use fall through normally when looking at a wall or floor.
        if(!restrictedOnBlock(e.getItemStack().getItem())){e.setUseItem(Event.Result.DEFAULT);return;}
        e.setCancellationResult(InteractionResult.FAIL);e.setCanceled(true);
    }
    private static boolean restrictedItem(Item item){
        return item instanceof BucketItem||item instanceof SolidBucketItem||item instanceof BlockItem
            ||item instanceof SpawnEggItem||item==Items.FLINT_AND_STEEL||item==Items.FIRE_CHARGE
            ||item==Items.ENDER_PEARL||item==Items.CHORUS_FRUIT;
    }
    private static boolean restrictedOnBlock(Item item){
        return restrictedItem(item)||item instanceof DiggerItem||item instanceof DyeItem
            ||item==Items.SHEARS||item==Items.BONE_MEAL||item==Items.HONEYCOMB
            ||item==Items.GLOW_INK_SAC||item==Items.INK_SAC||item==Items.BRUSH;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void itemUse(PlayerInteractEvent.RightClickItem e){
        if(!protectedLevel(e.getLevel()))return;
        var item=e.getItemStack().getItem();
        if(restrictedItem(item)){
            e.setCancellationResult(InteractionResult.FAIL);e.setCanceled(true);
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void pearl(EntityTeleportEvent.EnderPearl e){if(protectedLevel(e.getPlayer().level()))e.setCanceled(true);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void chorus(EntityTeleportEvent.ChorusFruit e){if(protectedLevel(e.getEntity().level()))e.setCanceled(true);}
    private FortressProtection(){}
}
