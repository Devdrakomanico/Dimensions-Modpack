package br.com.drakomanico.core.worlds;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.*;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.gametest.*;
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class ThemedWorldsGameTests {
 private static final UUID OWNER=UUID.nameUUIDFromBytes("Worlds038Return".getBytes(java.nio.charset.StandardCharsets.UTF_8));
 private static void check(GameTestHelper h,boolean ok,String why){h.assertTrue(ok,why);}
 private static ServerPlayer player(ServerLevel level){return player(level,OWNER);}
 private static ServerPlayer player(ServerLevel level,UUID id){var p=new ServerPlayer(level.getServer(),level,new GameProfile(id,"Worlds038"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,net.minecraft.network.PacketSendListener l){}},p){@Override public void send(Packet<?> packet){}};p.setGameMode(GameType.SURVIVAL);return p;}
 @GameTest(template="pet_vault.empty",timeoutTicks=400)
 public void themed_worlds_native(GameTestHelper h){
  var server=h.getLevel().getServer();var refuge=server.getLevel(ThemedWorlds.REFUGE);var souls=server.getLevel(ThemedWorlds.SOULS);var outer=server.overworld();
  check(h,ThemedWorlds.active()&&refuge!=null&&souls!=null,"Opt-in worlds absent");
  refuge.getChunk(0,0);souls.getChunk(0,0);
  check(h,refuge.getBlockState(new BlockPos(0,0,0)).is(Blocks.GRASS_BLOCK)&&refuge.getBlockState(new BlockPos(0,1,0)).isAir(),"Refuge is not buildable ground at Y0");
  var biomes=server.registryAccess().registryOrThrow(Registries.BIOME);
  var soulBiome=biomes.getHolderOrThrow(net.minecraft.resources.ResourceKey.create(Registries.BIOME,new ResourceLocation("drako_worlds","souls_woodland")));
  var safeBiome=biomes.get(new ResourceLocation("drako_worlds","refuge"));
  int soulsCount=0;
  for(var holder:biomes.holders().toList())for(var cat:MobCategory.values())for(var entry:holder.value().getMobSettings().getMobs(cat).unwrap())if(EntityType.getKey(entry.type).getNamespace().equals("slu")){check(h,holder.equals(soulBiome),"SLU spawn leaked into "+holder.key().location());soulsCount++;}
  check(h,soulsCount==6,"Expected six curated SLU natural entries, got "+soulsCount);
  for(var cat:MobCategory.values())check(h,safeBiome.getMobSettings().getMobs(cat).unwrap().isEmpty(),"Refuge biome has automatic spawns");
  var structures=server.registryAccess().registryOrThrow(Registries.STRUCTURE);
  var safeHolder=biomes.getHolderOrThrow(net.minecraft.resources.ResourceKey.create(Registries.BIOME,new ResourceLocation("drako_worlds","refuge")));
  var allowedStructures=Set.of(new ResourceLocation("dungeons_arise","keep_kayra"),new ResourceLocation("dungeons_arise","plague_asylum"));
  for(var entry:structures.entrySet()){check(h,!entry.getValue().biomes().contains(safeHolder),"Structure leaked into refuge: "+entry.getKey());if(entry.getValue().biomes().contains(soulBiome))check(h,allowedStructures.contains(entry.getKey().location()),"Unexpected Souls structure: "+entry.getKey());}
  for(String name:List.of("keep_kayra","plague_asylum")){Structure s=structures.get(new ResourceLocation("dungeons_arise",name));check(h,s!=null&&s.biomes().size()==1&&s.biomes().contains(soulBiome),"Structure destinations not isolated: "+name);}
  var zombie=new Zombie(EntityType.ZOMBIE,refuge);zombie.setNoAi(true);check(h,!refuge.addFreshEntity(zombie),"Command/programmatic zombie joined refuge");
  var cow=new Cow(EntityType.COW,refuge);cow.setNoAi(true);check(h,refuge.addFreshEntity(cow),"Refuge resident cow blocked");
  var wildWolf=new Wolf(EntityType.WOLF,refuge);check(h,!refuge.addFreshEntity(wildWolf),"Untamed wolf allowed");
  var wolf=new Wolf(EntityType.WOLF,refuge);wolf.setTame(true);wolf.setOwnerUUID(OWNER);wolf.setNoAi(true);check(h,refuge.addFreshEntity(wolf),"Owned wolf blocked");
  var entityTypes=server.registryAccess().registryOrThrow(Registries.ENTITY_TYPE);var type=entityTypes.get(new ResourceLocation("slu","hollow"));check(h,type!=null,"SLU missing");
  var outsideMob=type.create(outer);check(h,outsideMob instanceof Mob&&!outer.addFreshEntity(outsideMob),"SLU escaped to Overworld");
  var soulMob=type.create(souls);((Mob)soulMob).setNoAi(true);check(h,souls.addFreshEntity(soulMob),"SLU refused in Souls");
  var transfer=new EntityTravelToDimensionEvent(soulMob,Level.OVERWORLD);MinecraftForge.EVENT_BUS.post(transfer);check(h,transfer.isCanceled(),"SLU portal escape allowed");
  var load=new EntityJoinLevelEvent(type.create(outer),outer,true);MinecraftForge.EVENT_BUS.post(load);check(h,load.isCanceled(),"Forbidden SLU reload bypass");
  var p=player(outer);p.setPos(256.25,65,256.75);p.setYRot(37);p.setXRot(12);outer.setBlockAndUpdate(new BlockPos(256,64,256),Blocks.STONE.defaultBlockState());outer.setBlockAndUpdate(new BlockPos(256,65,256),Blocks.AIR.defaultBlockState());outer.setBlockAndUpdate(new BlockPos(256,66,256),Blocks.AIR.defaultBlockState());
  p.getInventory().setItem(0,new ItemStack(Items.IRON_SWORD));p.getInventory().getItem(0).getOrCreateTag().putString("external","keep");p.setExperienceLevels(17);var inv=p.getInventory().save(new net.minecraft.nbt.ListTag());int xp=p.experienceLevel;
  if(Boolean.getBoolean("drako.worlds.resume")){
   check(h,WorldTravelStore.get(server).point(OWNER)!=null,"Restart lost pending return");ThemedWorlds.leave(p);check(h,WorldTravelStore.get(server).point(OWNER)==null,"Restart return not consumed");
  }else{
   var untracked=new EntityTravelToDimensionEvent(p,ThemedWorlds.REFUGE);MinecraftForge.EVENT_BUS.post(untracked);check(h,untracked.isCanceled(),"Unjournaled portal entry allowed");
   ThemedWorlds.enter(p,ThemedWorlds.REFUGE);check(h,p.level().dimension().equals(ThemedWorlds.REFUGE),"Travel failed");
   check(h,inv.equals(p.getInventory().save(new net.minecraft.nbt.ListTag()))&&xp==p.experienceLevel,"Travel changed inventory/XP");
   var attack=new LivingAttackEvent(p,refuge.damageSources().mobAttack(zombie),3);MinecraftForge.EVENT_BUS.post(attack);check(h,attack.isCanceled(),"Refuge damage policy failed");
   var build=new BlockPos(8,1,8);refuge.setBlockAndUpdate(build,Blocks.OAK_PLANKS.defaultBlockState());check(h,refuge.getBlockState(build).is(Blocks.OAK_PLANKS),"Buildable refuge failed");
   var originalBlocks=new HashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
   for(int x=252;x<=260;x++)for(int z=252;z<=260;z++)for(int y=65;y<=69;y++){var pos=new BlockPos(x,y,z);originalBlocks.put(pos,outer.getBlockState(pos));outer.setBlockAndUpdate(pos,Blocks.STONE.defaultBlockState());}
   boolean blocked=false;try{ThemedWorlds.leave(p);}catch(IllegalStateException ex){blocked=true;}
   check(h,blocked&&p.level().dimension().equals(ThemedWorlds.REFUGE)&&WorldTravelStore.get(server).point(OWNER)!=null,"Obstructed return lost journal or teleported into blocks");
   originalBlocks.forEach(outer::setBlockAndUpdate);
   ThemedWorlds.leave(p);check(h,p.level().dimension().equals(Level.OVERWORLD)&&p.getX()==256.25&&p.getZ()==256.75&&p.getYRot()==37,"Return/orientation changed");
   check(h,inv.equals(p.getInventory().save(new net.minecraft.nbt.ListTag()))&&xp==p.experienceLevel,"Return changed inventory/XP");
   // Persist one pending original point for a separate real JVM restart, not a same-process reload.
   WorldTravelStore.get(server).begin(OWNER,br.com.drakomanico.core.adventure.ReturnPoint.of(p));server.overworld().getDataStorage().save();
  }
  var explorer=player(outer,UUID.nameUUIDFromBytes("Worlds038SoulEntry".getBytes(java.nio.charset.StandardCharsets.UTF_8)));explorer.setPos(256.25,65,256.75);
  ThemedWorlds.enter(explorer,ThemedWorlds.SOULS);check(h,explorer.level().dimension().equals(ThemedWorlds.SOULS)&&ThemedWorlds.safe(souls,explorer.blockPosition()),"Souls surface landing failed");
  ThemedWorlds.leave(explorer);check(h,explorer.level().dimension().equals(Level.OVERWORLD)&&WorldTravelStore.get(server).point(explorer.getUUID())==null,"Souls return failed");
  cow.discard();wolf.discard();soulMob.discard();h.succeed();
 }
}
