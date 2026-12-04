package br.com.drakomanico.core.dungeon;

import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.*;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.LivingDestroyBlockEvent;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.*;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.gametest.*;

/** Published-JAR probe: actual break/use/explosion/pistons plus explicit Forge event coverage. No LAN. */
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class FortressProtectionGameTests {
    private static ServerPlayer player(ServerLevel level){
        var p=new ServerPlayer(level.getServer(),level,new GameProfile(UUID.randomUUID(),"FortGuardProbe"));
        p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> p){}@Override public void send(Packet<?> p,PacketSendListener l){}},p){@Override public void send(Packet<?> p){}};
        p.setGameMode(GameType.SURVIVAL);p.setPos(128.5,65,10.5);return p;
    }
    private static void check(GameTestHelper h,boolean condition,String message){h.assertTrue(condition,message);}
    private static void item(GameTestHelper h,ServerPlayer p,Item item,boolean denied){
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item));var event=new PlayerInteractEvent.RightClickItem(p,InteractionHand.MAIN_HAND);
        MinecraftForge.EVENT_BUS.post(event);check(h,event.isCanceled()==denied,"Item use policy mismatch: "+item);
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=180)
    public void fortress_protection_native(GameTestHelper h){
        var level=h.getLevel().getServer().getLevel(FortressProtection.DIMENSION);check(h,level!=null,"Test dimension missing");
        check(h,FortressProtection.protectedLevel(level),"Protection not enabled");
        var outer=h.getLevel().getServer().overworld();var p=player(level);var outside=player(outer);
        var block=new BlockPos(128,65,8);level.setBlockAndUpdate(block,Blocks.STONE.defaultBlockState());outer.setBlockAndUpdate(block,Blocks.STONE.defaultBlockState());
        check(h,!p.gameMode.destroyBlock(block)&&level.getBlockState(block).is(Blocks.STONE),"Native break changed protected block");
        p.setGameMode(GameType.CREATIVE);check(h,!p.gameMode.destroyBlock(block),"Creative bypassed protection");p.setGameMode(GameType.SURVIVAL);
        check(h,outside.gameMode.destroyBlock(block)&&outer.getBlockState(block).isAir(),"Overworld break blocked");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STONE,4));
        var hit=new BlockHitResult(Vec3.atCenterOf(block),Direction.UP,block,false);
        p.gameMode.useItemOn(p,level,p.getMainHandItem(),InteractionHand.MAIN_HAND,hit);
        check(h,level.getBlockState(block.above()).isAir()&&p.getMainHandItem().getCount()==4,"Native placement consumed/placed item");
        var snapshot=BlockSnapshot.create(level.dimension(),level,block);
        var placement=new BlockEvent.EntityPlaceEvent(snapshot,Blocks.STONE.defaultBlockState(),null);MinecraftForge.EVENT_BUS.post(placement);check(h,placement.isCanceled(),"Unowned placement bypass");
        var multi=new BlockEvent.EntityMultiPlaceEvent(List.of(snapshot),Blocks.STONE.defaultBlockState(),p);MinecraftForge.EVENT_BUS.post(multi);check(h,multi.isCanceled(),"Multi-place bypass");
        var lever=new BlockPos(6,65,42);var before=level.getBlockState(lever).getValue(LeverBlock.POWERED);
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);p.setPos(6.5,65,43.5);
        p.gameMode.useItemOn(p,level,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(lever),Direction.UP,lever,false));
        check(h,level.getBlockState(lever).getValue(LeverBlock.POWERED)!=before,"Puzzle lever blocked");
        var otherLever=new BlockPos(128,65,12);level.setBlockAndUpdate(otherLever.below(),Blocks.STONE.defaultBlockState());level.setBlockAndUpdate(otherLever,Blocks.LEVER.defaultBlockState());
        var use=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,otherLever,new BlockHitResult(Vec3.atCenterOf(otherLever),Direction.UP,otherLever,false));MinecraftForge.EVENT_BUS.post(use);check(h,use.getUseBlock()==Event.Result.DENY,"Unlisted control allowed");
        var log=new BlockPos(128,65,16);level.setBlockAndUpdate(log,Blocks.OAK_LOG.defaultBlockState());p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_AXE));
        p.gameMode.useItemOn(p,level,p.getMainHandItem(),InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(log),Direction.UP,log,false));
        check(h,level.getBlockState(log).is(Blocks.OAK_LOG)&&p.getMainHandItem().getDamageValue()==0,"Axe modified protected log or lost durability");
        for(var it:List.of(Items.WATER_BUCKET,Items.LAVA_BUCKET,Items.BUCKET,Items.POWDER_SNOW_BUCKET,Items.FLINT_AND_STEEL,Items.FIRE_CHARGE,Items.ZOMBIE_SPAWN_EGG,Items.ENDER_PEARL,Items.CHORUS_FRUIT))item(h,p,it,true);
        for(var it:List.of(Items.BOW,Items.SHIELD,Items.IRON_SWORD,Items.BREAD,Items.POTION))item(h,p,it,false);
        var combatUse=new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,block,hit);MinecraftForge.EVENT_BUS.post(combatUse);
        check(h,!combatUse.isCanceled()&&combatUse.getUseBlock()==Event.Result.DENY&&combatUse.getUseItem()==Event.Result.DEFAULT,"Combat item on wall suppressed");
        var fruit=new EntityTeleportEvent.ChorusFruit(p,48,65,16);MinecraftForge.EVENT_BUS.post(fruit);check(h,fruit.isCanceled(),"Chorus teleport bypass");
        var pearl=new EntityTeleportEvent.EnderPearl(p,48,65,16,null,5,hit);MinecraftForge.EVENT_BUS.post(pearl);check(h,pearl.isCanceled(),"Pearl teleport bypass");
        item(h,outside,Items.WATER_BUCKET,false);
        var bucket=new FillBucketEvent(p,new ItemStack(Items.BUCKET),level,hit);MinecraftForge.EVENT_BUS.post(bucket);check(h,bucket.isCanceled(),"Bucket fill bypass");
        var fluid=new BlockEvent.FluidPlaceBlockEvent(level,block,block.above(),Blocks.COBBLESTONE.defaultBlockState());MinecraftForge.EVENT_BUS.post(fluid);check(h,fluid.isCanceled(),"Fluid block replacement bypass");
        var source=new BlockEvent.CreateFluidSourceEvent(level,block,Blocks.WATER.defaultBlockState());MinecraftForge.EVENT_BUS.post(source);check(h,source.getResult()==Event.Result.DENY,"New fluid source allowed");
        var mob=new Zombie(EntityType.ZOMBIE,level);mob.setNoAi(true);mob.moveTo(129.5,65,8.5,0,0);level.addFreshEntity(mob);
        var grief=new EntityMobGriefingEvent(mob);MinecraftForge.EVENT_BUS.post(grief);check(h,grief.getResult()==Event.Result.DENY,"Mob griefing not denied");
        var destroy=new LivingDestroyBlockEvent(mob,block,Blocks.STONE.defaultBlockState());MinecraftForge.EVENT_BUS.post(destroy);check(h,destroy.isCanceled(),"Mob block destruction allowed");
        // A newly created mob must be indexed before an explosion queries nearby entities.
        h.runAfterDelay(2,()->{
        check(h,level.getEntitiesOfClass(Zombie.class,mob.getBoundingBox().inflate(1)).contains(mob),"Explosion fixture target not indexed");
        float hp=mob.getHealth();var explosion=level.explode(null,128.5,65.5,8.5,3,false,Level.ExplosionInteraction.TNT);
        check(h,explosion.getToBlow().isEmpty()&&level.getBlockState(block).is(Blocks.STONE),"Explosion changed protected terrain");
        check(h,mob.getHealth()<hp||!mob.isAlive(),"Protection suppressed explosion combat damage");
        outer.setBlockAndUpdate(block,Blocks.STONE.defaultBlockState());var outsideExplosion=outer.explode(null,128.5,65.5,8.5,3,false,Level.ExplosionInteraction.TNT);
        check(h,!outsideExplosion.getToBlow().isEmpty()&&outer.getBlockState(block).isAir(),"Overworld explosion suppressed");
        var piston=new BlockPos(144,65,8);
        for(var l:List.of(level,outer)){
            l.setBlockAndUpdate(piston,Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING,Direction.EAST));
            l.setBlockAndUpdate(piston.east(),Blocks.STONE.defaultBlockState());l.setBlockAndUpdate(piston.west(),Blocks.REDSTONE_BLOCK.defaultBlockState());
        }
        h.runAfterDelay(8,()->{
            check(h,!level.getBlockState(piston).getValue(PistonBaseBlock.EXTENDED)&&level.getBlockState(piston.east()).is(Blocks.STONE),"Native piston moved dungeon blocks");
            check(h,outer.getBlockState(piston).getValue(PistonBaseBlock.EXTENDED),"Overworld piston blocked");
            h.succeed();
        });
        });
    }
}
