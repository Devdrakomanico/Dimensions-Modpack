package br.com.drakomanico.core.worlds;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.*;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.resources.*;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.gametest.*;
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class WorldDistributionGameTests {
 private static final UUID OWNER=UUID.nameUUIDFromBytes("WorldDistribution039".getBytes(java.nio.charset.StandardCharsets.UTF_8));
 private static void check(GameTestHelper h,boolean ok,String why){h.assertTrue(ok,why);}
 private static ServerPlayer player(ServerLevel level,UUID id){var p=new ServerPlayer(level.getServer(),level,new GameProfile(id,"Worlds039"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,net.minecraft.network.PacketSendListener l){}},p){@Override public void send(Packet<?> packet){}};p.setGameMode(GameType.SURVIVAL);return p;}
 private static ResourceLocation id(String s){return new ResourceLocation(s);}
 @GameTest(template="pet_vault.empty",timeoutTicks=500)
 public void unified_world_generation_and_acquisition(GameTestHelper h)throws Exception{
  var server=h.getLevel().getServer();var outer=server.overworld();var souls=server.getLevel(ThemedWorlds.SOULS);var refuge=server.getLevel(ThemedWorlds.REFUGE);
  check(h,ThemedWorlds.active()&&souls!=null&&refuge!=null,"Worlds missing");
  for(var level:List.of(outer,souls))check(h,level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator noise&&noise.generatorSettings().unwrapKey().orElseThrow().location().equals(id("drakomanico:terras_do_legado")),"Soft terrain not selected in "+level.dimension());
  JsonObject contract;
  try(var reader=server.getResourceManager().getResource(id("drako_worlds:distribution/contract.json")).orElseThrow().openAsReader()){contract=JsonParser.parseReader(reader).getAsJsonObject();}
  var biomes=server.registryAccess().registryOrThrow(Registries.BIOME);var structures=server.registryAccess().registryOrThrow(Registries.STRUCTURE);var types=server.registryAccess().registryOrThrow(Registries.ENTITY_TYPE);
  var soulKeys=new HashSet<ResourceLocation>();contract.getAsJsonArray("biomes").forEach(b->soulKeys.add(id(b.getAsString())));
  var moved=new HashSet<ResourceLocation>();contract.getAsJsonArray("moved").forEach(b->moved.add(id(b.getAsString())));
  var safeHolder=biomes.getHolderOrThrow(ResourceKey.create(Registries.BIOME,id("drako_worlds:refuge")));
  for(var c:MobCategory.values())check(h,safeHolder.value().getMobSettings().getMobs(c).unwrap().isEmpty(),"Refuge automatic spawn");
  var matrix=new JsonArray();int audited=0;
  for(var value:contract.getAsJsonArray("allStructures")){
   var name=id(value.getAsString());var s=structures.get(name);check(h,s!=null,"Missing structure: "+name);audited++;
   var row=new JsonObject();row.addProperty("structure",name.toString());var habitats=new JsonArray();var destinations=new TreeSet<String>();
   check(h,!s.biomes().contains(safeHolder),"Refuge structure leak: "+name);
   for(var b:s.biomes()){
    var key=b.unwrapKey().orElseThrow().location();habitats.add(key.toString());
    boolean soul=soulKeys.contains(key);check(h,soul==moved.contains(name),"Wrong destination for "+name+" in "+key);
    if(soul)destinations.add("Souls");else if(b.is(BiomeTags.IS_NETHER))destinations.add("Nether");else if(b.is(BiomeTags.IS_END))destinations.add("End");else destinations.add("Overworld/native biome");
   }
   check(h,!s.biomes().stream().toList().isEmpty(),"Structure has no biome: "+name);row.add("biomes",habitats);row.addProperty("destinations",String.join(",",destinations));matrix.add(row);
  }
  check(h,audited==108,"Expected108 source structures");
  // Check full registry, not only the seven definitions we changed.
  for(var entry:structures.entrySet())for(var b:entry.getValue().biomes())if(soulKeys.contains(b.unwrapKey().orElseThrow().location()))check(h,moved.contains(entry.getKey().location()),"Unselected structure entered Souls");
  int sluNatural=0;
  var naturalTag=net.minecraft.tags.TagKey.create(Registries.ENTITY_TYPE,id("drako_worlds:souls_natural_mobs"));
  for(var b:biomes.holders().toList())for(var c:MobCategory.values())for(var spawn:b.value().getMobSettings().getMobs(c).unwrap()){
   var key=b.key().location();var name=EntityType.getKey(spawn.type);if(soulKeys.contains(key))check(h,spawn.type.is(naturalTag),"Uncurated Souls natural spawn: "+name);
   if(name.getNamespace().equals("slu")){check(h,soulKeys.contains(key),"SLU escaped to "+key);check(h,spawn.minCount==1&&spawn.maxCount==1,"SLU group not singleton");sluNatural++;}
   if(name.equals(id("wom:hollow"))||name.equals(id("wom:lycanth")))check(h,soulKeys.contains(key)&&spawn.minCount==1&&spawn.maxCount==1,"WoM global spawn escaped: "+name+" in "+key);
  }
  check(h,sluNatural==6,"Expected six split SLU entries, got "+sluNatural);
  for(var value:contract.getAsJsonArray("slu")){
   var row=value.getAsJsonObject();check(h,types.containsKey(id(row.get("id").getAsString())),"SLU provider removed");
   for(var route:row.getAsJsonArray("encounterRoutes"))check(h,BuiltInRegistries.BLOCK.containsKey(id(route.getAsString()))&&BuiltInRegistries.ITEM.containsKey(id(route.getAsString())),"Native seal unavailable");
   for(var route:row.getAsJsonArray("encounterRoutes")){var type=types.get(id(row.get("providerAlias").getAsString()));var e=type.create(souls);check(h,e!=null&&ThemedWorlds.allowed(e,ThemedWorlds.SOULS),"Seal provider refused: "+row);}
  }
  for(var recipe:contract.getAsJsonArray("criticalRecipes"))check(h,server.getRecipeManager().byKey(id(recipe.getAsString())).isPresent(),"Summon recipe unavailable: "+recipe);
  for(String name:List.of("irons_spellbooks:dead_king","irons_spellbooks:catacombs_zombie","irons_spellbooks:necromancer","mowziesmobs:ferrous_wroughtnaut")){
   var entity=types.get(id(name)).create(souls);check(h,entity!=null&&ThemedWorlds.allowed(entity,ThemedWorlds.SOULS)&&!ThemedWorlds.allowed(entity,ThemedWorlds.REFUGE),"Encounter mob wrong policy: "+name);
  }
  // Mowzie has an additional biome/config filter beyond the vanilla Structure.biomes holder set.
  var configured=(Set<?>)Class.forName("com.bobmowzie.mowziesmobs.server.world.feature.structure.StructureTypeHandler").getField("FERROUS_WROUGHTNAUT_BIOMES").get(null);
  for(var key:soulKeys)check(h,configured.contains(biomes.getHolderOrThrow(ResourceKey.create(Registries.BIOME,key))),"Mowzie secondary biome filter refuses Souls");
  refuge.getChunk(0,0);check(h,refuge.getBlockState(new BlockPos(0,0,0)).is(Blocks.GRASS_BLOCK),"Refuge ground changed");
  check(h,!refuge.addFreshEntity(new Zombie(EntityType.ZOMBIE,refuge)),"Refuge hostile admitted");
  var p=player(outer,OWNER);var base=new BlockPos(256,100,256);outer.setBlockAndUpdate(base.below(),Blocks.STONE.defaultBlockState());outer.setBlockAndUpdate(base,Blocks.AIR.defaultBlockState());outer.setBlockAndUpdate(base.above(),Blocks.AIR.defaultBlockState());p.setPos(256.25,100,256.75);p.setYRot(37);
  p.getInventory().setItem(0,new ItemStack(Items.IRON_SWORD));p.getInventory().getItem(0).getOrCreateTag().putString("external","preserve039");p.setExperienceLevels(17);var inventory=p.getInventory().save(new net.minecraft.nbt.ListTag());
  if(Boolean.getBoolean("drako.worlds.resume")){check(h,WorldTravelStore.get(server).point(OWNER)!=null,"Restart lost return");ThemedWorlds.leave(p);}
  else{ThemedWorlds.enter(p,ThemedWorlds.REFUGE);ThemedWorlds.leave(p);WorldTravelStore.get(server).begin(OWNER,br.com.drakomanico.core.adventure.ReturnPoint.of(p));outer.getDataStorage().save();}
  check(h,inventory.equals(p.getInventory().save(new net.minecraft.nbt.ListTag()))&&p.experienceLevel==17,"Travel changed gear/XP");
  var scout=player(outer,UUID.nameUUIDFromBytes("World039Scout".getBytes(java.nio.charset.StandardCharsets.UTF_8)));scout.setPos(256.25,100,256.75);ThemedWorlds.enter(scout,ThemedWorlds.SOULS);check(h,ThemedWorlds.safe(souls,scout.blockPosition()),"Souls landing unsafe");ThemedWorlds.leave(scout);
  var sealItem=BuiltInRegistries.ITEM.get(id("slu:sealstone_monster"));
  var grid=new TransientCraftingContainer(p.inventoryMenu,3,3);for(int i=0;i<9;i++)grid.setItem(i,new ItemStack(i==4?Items.BONE:Items.COBBLESTONE));
  var recipe=server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,grid,outer).orElseThrow();check(h,recipe.assemble(grid,server.registryAccess()).is(sealItem),"Native recipe does not craft monster encounter stone");
  p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(sealItem,2));var hit=new BlockHitResult(Vec3.atCenterOf(base.below()),Direction.UP,base.below(),false);
  p.gameMode.useItemOn(p,outer,p.getMainHandItem(),InteractionHand.MAIN_HAND,hit);check(h,p.getMainHandItem().getCount()==2&&outer.getBlockState(base).isAir(),"Outside Souls seal use consumed item or placed block");
  p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(BuiltInRegistries.ITEM.get(id("slu:spawn_magic_gundyr"))));
  var outsideSummon=new net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem(p,InteractionHand.MAIN_HAND);MinecraftForge.EVENT_BUS.post(outsideSummon);check(h,outsideSummon.isCanceled()&&p.getMainHandItem().getCount()==1,"Outside Souls summon consumable not protected");
  var altar=new BlockPos(512,128,512);for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)souls.setBlockAndUpdate(altar.offset(x,-1,z),Blocks.STONE.defaultBlockState());
  souls.setBlockAndUpdate(altar,BuiltInRegistries.BLOCK.get(id("slu:sealstone_monster")).defaultBlockState());
  var altarPlayer=player(souls,UUID.randomUUID());altarPlayer.setPos(512.5,128,514.5);
  var spawned=new ArrayList<Mob>();java.util.function.Consumer<EntityJoinLevelEvent> watcher=e->{if(e.getLevel()==souls&&e.getEntity() instanceof Mob m&&EntityType.getKey(m.getType()).getNamespace().equals("slu")&&m.distanceToSqr(512.5,129,512.5)<4096){m.setNoAi(true);m.setNoGravity(true);m.setInvulnerable(true);spawned.add(m);}};
  MinecraftForge.EVENT_BUS.addListener(watcher);
  altarPlayer.gameMode.useItemOn(altarPlayer,souls,ItemStack.EMPTY,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(altar),Direction.UP,altar,false));
  check(h,!souls.getBlockState(altar).is(BuiltInRegistries.BLOCK.get(id("slu:sealstone_monster"))),"Native seal did not consume itself");
  var audit=new JsonObject();audit.addProperty("seed",outer.getSeed());audit.addProperty("structures",audited);audit.addProperty("SLUNaturalEntries",sluNatural);audit.addProperty("originalSummonRecipes",contract.getAsJsonArray("criticalRecipes").size());audit.add("structureDestinations",matrix);
  h.runAfterDelay(85,()->{try{
   check(h,!spawned.isEmpty(),"Native delayed SLU seal produced no admitted mob");audit.addProperty("nativeSealSpawned",EntityType.getKey(spawned.get(0).getType()).toString());
   Files.writeString(FMLPaths.GAMEDIR.get().resolve("world-distribution-audit.json"),new GsonBuilder().setPrettyPrinting().create().toJson(audit));h.succeed();
  }catch(java.io.IOException ex){throw new IllegalStateException(ex);}finally{MinecraftForge.EVENT_BUS.unregister(watcher);spawned.forEach(Entity::discard);}});
 }
}
