package br.com.drakomanico.core.encounters;

import br.com.drakomanico.core.*;
import br.com.drakomanico.core.gear.*;
import br.com.drakomanico.core.profile.ProfileStore;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.gametest.*;

@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class EncounterGameTests {
 private static ServerPlayer player(GameTestHelper h){var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"HuntingProbe"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,net.minecraft.network.PacketSendListener listener){}},p){@Override public void send(Packet<?> packet){}};p.setGameMode(GameType.SURVIVAL);return p;}
 private static <T extends Mob>T atSpawn(T mob,int offset){var spawn=mob.level().getSharedSpawnPos();mob.setPos(spawn.getX()+offset,spawn.getY(),spawn.getZ());return mob;}
 private static Zombie mob(GameTestHelper h,int offset){var z=atSpawn(EntityType.ZOMBIE.create(h.getLevel()),offset);if(!FrontierEncounters.enroll(z,MobSpawnType.NATURAL))throw new IllegalStateException("Enrollment refused");return z;}
 private static LivingDropsEvent drops(Zombie z,ServerPlayer p){z.setHealth(0);return new LivingDropsEvent(z,z.level().damageSources().playerAttack(p),new ArrayList<>(),0,true);}
 @GameTest(template="pet_vault.empty",timeoutTicks=100)
 public void drako_frontier_natural_bands_and_attributes(GameTestHelper h){
  int[] offsets={0,512,2048,6144};for(int b=0;b<4;b++)for(var type:List.of(EntityType.ZOMBIE,EntityType.HUSK,EntityType.DROWNED,EntityType.SKELETON,EntityType.STRAY,EntityType.SPIDER)){var z=atSpawn(type.create(h.getLevel()),offsets[b]);float health=z.getMaxHealth();var attributes=z.getAttributes().save();h.assertTrue(FrontierEncounters.enroll(z,MobSpawnType.NATURAL),"Natural common mob not enrolled");h.assertTrue(z.getPersistentData().getCompound(FrontierEncounters.KEY).getInt("band")==b&&z.getMaxHealth()==health&&z.getAttributes().save().equals(attributes),"Band/attributes mismatch");atSpawn(z,9000);h.assertTrue(!FrontierEncounters.enroll(z,MobSpawnType.NATURAL)&&z.getPersistentData().getCompound(FrontierEncounters.KEY).getInt("band")==b,"Moving or repeated spawn changed band");}h.succeed();
 }
 @GameTest(template="pet_vault.empty",timeoutTicks=100)
 public void drako_frontier_spawners_dimensions_and_optin(GameTestHelper h){
  for(var reason:List.of(MobSpawnType.SPAWNER,MobSpawnType.SPAWN_EGG,MobSpawnType.COMMAND,MobSpawnType.CONVERSION,MobSpawnType.STRUCTURE))h.assertTrue(!FrontierEncounters.enroll(atSpawn(EntityType.ZOMBIE.create(h.getLevel()),0),reason),"Non-natural spawn enrolled");
  h.assertTrue(!FrontierEncounters.enroll(EntityType.WITHER.create(h.getLevel()),MobSpawnType.NATURAL),"Boss enrolled");h.assertTrue(!FrontierEncounters.enroll(EntityType.COW.create(h.getLevel()),MobSpawnType.NATURAL),"Animal enrolled");
  var nether=h.getLevel().getServer().getLevel(Level.NETHER);h.assertTrue(!FrontierEncounters.enroll(EntityType.ZOMBIE.create(nether),MobSpawnType.NATURAL),"Nether enrolled");var named=EntityType.ZOMBIE.create(h.getLevel());named.setCustomName(net.minecraft.network.chat.Component.literal("Guardião"));h.assertTrue(!FrontierEncounters.enroll(named,MobSpawnType.NATURAL),"Named encounter enrolled");var future=EntityType.ZOMBIE.create(h.getLevel());var tag=new CompoundTag();tag.putInt("schema",999);future.getPersistentData().put(FrontierEncounters.KEY,tag);h.assertTrue(!FrontierEncounters.enroll(future,MobSpawnType.NATURAL)&&tag.getInt("schema")==999,"Future data overwritten");
  boolean before=CoreConfig.FRONTIER_ENCOUNTERS.get();try{CoreConfig.FRONTIER_ENCOUNTERS.set(false);h.assertTrue(!FrontierEncounters.enroll(EntityType.ZOMBIE.create(h.getLevel()),MobSpawnType.NATURAL),"Default-off switch ignored");}finally{CoreConfig.FRONTIER_ENCOUNTERS.set(before);}h.succeed();
 }
 @GameTest(template="pet_vault.empty",timeoutTicks=100)
 public void drako_frontier_melee_arrows_and_exclusions(GameTestHelper h){
  var p=player(h);var z=mob(h,0);var melee=new LivingHurtEvent(p,h.getLevel().damageSources().mobAttack(z),8);FrontierEncounters.hurt(melee);h.assertTrue(melee.getAmount()==6,"Near melee damage not softened");var s=atSpawn(EntityType.SKELETON.create(h.getLevel()),6144);FrontierEncounters.enroll(s,MobSpawnType.NATURAL);var arrow=new Arrow(h.getLevel(),s);var ranged=new LivingHurtEvent(p,h.getLevel().damageSources().arrow(arrow,s),8);FrontierEncounters.hurt(ranged);h.assertTrue(ranged.getAmount()==10,"Far arrows did not use same policy");
  var other=player(h);for(var source:List.of(h.getLevel().damageSources().playerAttack(other),h.getLevel().damageSources().fall())){var e=new LivingHurtEvent(p,source,8);FrontierEncounters.hurt(e);h.assertTrue(e.getAmount()==8,"PvP/environment modified");}
  var unmarked=EntityType.ZOMBIE.create(h.getLevel());var e=new LivingHurtEvent(p,h.getLevel().damageSources().mobAttack(unmarked),8);FrontierEncounters.hurt(e);h.assertTrue(e.getAmount()==8,"Existing unmarked mob changed");z.addTag("drako_rift_enemy");e=new LivingHurtEvent(p,h.getLevel().damageSources().mobAttack(z),8);FrontierEncounters.hurt(e);h.assertTrue(e.getAmount()==8,"Dungeon encounter changed");h.succeed();
 }
 @GameTest(template="pet_vault.empty",timeoutTicks=100)
 public void drako_frontier_drops_preserved_once_and_serialized(GameTestHelper h){
  var p=player(h);var z=mob(h,0);var event=drops(z,p);var nativeDrop=new ItemEntity(h.getLevel(),0,70,0,new ItemStack(Items.ROTTEN_FLESH,3));event.getDrops().add(nativeDrop);h.assertTrue(FrontierEncounters.supplement(event,0,0)&&event.getDrops().size()==3&&event.getDrops().contains(nativeDrop)&&nativeDrop.getItem().getCount()==3,"Supplement replaced native loot");var glove=event.getDrops().stream().map(ItemEntity::getItem).filter(GearRules::eligible).findFirst().orElseThrow();h.assertTrue(GearData.read(glove).orElseThrow().tier()==0&&GearData.read(glove).orElseThrow().xp()==0,"Early glove not common/unleveled");h.assertTrue(!FrontierEncounters.supplement(event,0,0)&&event.getDrops().size()==3,"Duplicate drops on replay");var saved=z.saveWithoutId(new CompoundTag());var reload=EntityType.ZOMBIE.create(h.getLevel());reload.load(saved);h.assertTrue(!FrontierEncounters.supplement(drops(reload,p),0,0),"Serialized receipt rerolled");h.succeed();
 }
 @GameTest(template="pet_vault.empty",timeoutTicks=100)
 public void drako_frontier_reward_guards(GameTestHelper h){
  var p=player(h);var event=drops(mob(h,0),p);event.setCanceled(true);h.assertTrue(!FrontierEncounters.supplement(event,0,0),"Cancelled drops rewarded");event.setCanceled(false);boolean before=h.getLevel().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT);try{h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(false,h.getLevel().getServer());h.assertTrue(!FrontierEncounters.supplement(event,0,0),"doMobLoot ignored");}finally{h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(before,h.getLevel().getServer());}
  p.setGameMode(GameType.CREATIVE);h.assertTrue(!FrontierEncounters.supplement(event,0,0),"Creative farm rewarded");p.setGameMode(GameType.SURVIVAL);event.getEntity().setHealth(20);h.assertTrue(!FrontierEncounters.supplement(event,0,0),"Living mob rewarded");var ai=mob(h,0);ai.setNoAi(true);h.assertTrue(!FrontierEncounters.supplement(drops(ai,p),0,0),"NoAI rewarded");var miss=drops(mob(h,0),p);h.assertTrue(FrontierEncounters.supplement(miss,999,999)&&miss.getDrops().isEmpty()&&!FrontierEncounters.supplement(miss,0,0),"Failed roll could be retried");h.succeed();
 }
 @GameTest(template="pet_vault.empty",timeoutTicks=100)
 public void drako_frontier_keeps_existing_xp_once(GameTestHelper h){
  var p=player(h);var sword=new ItemStack(Items.IRON_SWORD);GearSystem.initialize(sword,0,0);p.setItemInHand(InteractionHand.MAIN_HAND,sword);var store=ProfileStore.get(p.server);long before=store.getOrCreate(p.getUUID(),"HuntingProbe").xp();var z=mob(h,0);var event=drops(z,p);var death=new LivingDeathEvent(z,event.getSource());RpgSystem.death(death);RpgSystem.serverTick(new TickEvent.ServerTickEvent(TickEvent.Phase.END,()->true,p.server));h.assertTrue(store.getOrCreate(p.getUUID(),"HuntingProbe").xp()==before+10,"Core XP changed");h.assertTrue(GearSystem.reward(death,p)&&GearData.read(sword).orElseThrow().xp()==10,"Gear XP changed");FrontierEncounters.supplement(event,0,999);RpgSystem.death(death);RpgSystem.serverTick(new TickEvent.ServerTickEvent(TickEvent.Phase.END,()->true,p.server));h.assertTrue(store.getOrCreate(p.getUUID(),"HuntingProbe").xp()==before+10&&!GearSystem.reward(death,p),"Supplement duplicated existing XP");h.succeed();
 }
}
