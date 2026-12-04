package br.com.drakomanico.core.dungeon;
import java.util.*;
import br.com.drakomanico.core.worlds.*;
import br.com.drakomanico.core.profile.ProfileStore;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.*;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.gametest.*;
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class AlphaIntegrationGameTests {
 private static UUID uuid(String name){return UUID.nameUUIDFromBytes(name.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
 private static ServerPlayer player(ServerLevel level,String name){var p=new ServerPlayer(level.getServer(),level,new GameProfile(uuid(name),name));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,net.minecraft.network.PacketSendListener l){}},p){@Override public void send(Packet<?> packet){}};p.setGameMode(GameType.SURVIVAL);return p;}
 private static void check(GameTestHelper h,boolean ok,String why){h.assertTrue(ok,why);}
 private static int cmd(ServerLevel level,String c){return level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withLevel(level),c);}
 private static List<Mob> enemies(ServerLevel level,String role){var out=new ArrayList<Mob>();for(var e:level.getAllEntities())if(e instanceof Mob m&&e.getTags().contains("drako_fort_"+role))out.add(m);return out;}
 private static void death(ServerLevel level,Mob m){m.setHealth(0);FortressLabBridge.death(new LivingDeathEvent(m,level.damageSources().genericKill()));FortressLabBridge.tick(new TickEvent.ServerTickEvent(TickEvent.Phase.END,()->true,level.getServer()));m.discard();}
 @GameTest(template="pet_vault.empty",timeoutTicks=300)
 public void integrated_fortress_dimension(GameTestHelper h){
  var server=h.getLevel().getServer();var outer=server.overworld();var arena=FortressLabBridge.arena(server);
  check(h,FortressLabBridge.dimensional()&&arena!=outer&&FortressProtection.protectedLevel(arena),"DG dimension/protection not enabled");
  check(h,outer.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)&&outer.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)&&!outer.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)&&outer.getGameRules().getInt(GameRules.RULE_RANDOMTICKING)==3,"DG build leaked global lab gamerules");
  check(h,br.com.drakomanico.core.CoreConfig.FRONTIER_ENCOUNTERS.get(),"Integrated frontier profile disabled");
  if(Boolean.getBoolean("drako.worlds.resume")){
   var state=FortressLabStore.get(server);check(h,state.completed()&&state.plan().mode()==FortressRules.Mode.DIFICIL&&state.encountersDone(),"Hard DG state not persisted");
   var paid=player(outer,"Alpha40DIFICIL");check(h,!FortressLabBridge.claim(paid),"DG reward replayed after restart");h.succeed();return;
  }
  var origin=new BlockPos(400,100,400);outer.setBlockAndUpdate(origin.below(),Blocks.STONE.defaultBlockState());outer.setBlockAndUpdate(origin,Blocks.AIR.defaultBlockState());outer.setBlockAndUpdate(origin.above(),Blocks.AIR.defaultBlockState());
  for(var mode:FortressRules.Mode.values()){
   server.overworld().getDataStorage().set(FortressLabStore.KEY,new FortressLabStore());if(mode==FortressRules.Mode.DIFICIL)check(h,cmd(arena,"function drakofort:build")>0,"DG rebuild failed");
   var a=player(outer,"Alpha40"+mode);a.setPos(400.25,100,400.75);a.getInventory().setItem(0,new ItemStack(Items.IRON_SWORD));a.getInventory().getItem(0).getOrCreateTag().putString("external","keep040");a.giveExperienceLevels(17);var inv=a.getInventory().save(new ListTag());
   ThemedWorlds.enter(a,FortressProtection.DIMENSION);check(h,a.serverLevel()==arena&&WorldTravelStore.get(server).point(a.getUUID())!=null,"DG travel not journaled");
   check(h,outer.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)&&outer.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)&&!outer.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY),"First-entry DG initialization changed global rules");
   check(h,server.getCommands().performPrefixedCommand(a.createCommandSourceStack(),"drako ruptura entrar")==0&&a.serverLevel()==arena,"Nested Carmesim bypassed DG return ledger");
   var floor=new BlockPos(48,64,108);check(h,!a.gameMode.destroyBlock(floor)&&arena.getBlockState(floor).is(Blocks.POLISHED_BLACKSTONE_BRICKS),"DG floor break allowed");
   FortressLabBridge.choose(a,mode);FortressLabBridge.start(server,List.of(a));cmd(arena,"scoreboard players set #started drkfort 1");
   check(h,FortressLabStore.get(server).participating(a.getUUID()),"DG participant missing");
   cmd(arena,"function drakofort:spawn_correntes");cmd(arena,"function drakofort:spawn_runas");var state=FortressLabStore.get(server);var c=enemies(arena,"c");var r=enemies(arena,"r");check(h,c.size()==state.plan().chains()&&r.size()==state.plan().runes(),"DG guard counts wrong dimension");
   for(var m:c)death(arena,m);for(var m:r)death(arena,m);
   for(String score:List.of("#cseal","#rseal","#gate"))cmd(arena,"scoreboard players set "+score+" drkfort 1");
   var artPos=new BlockPos(84,66,42);var outerBefore=outer.getBlockState(artPos);cmd(arena,"function drakofort:spawn_boss");var bosses=enemies(arena,"boss");check(h,bosses.size()==1,"DG boss not created");death(arena,bosses.get(0));check(h,state.completed(),"DG completion not registered");check(h,outer.getBlockState(artPos).equals(outerBefore)&&arena.getBlockState(artPos).is(Blocks.OCHRE_FROGLIGHT),"DG victory decoration changed Overworld instead of arena");
   var profiles=ProfileStore.get(server);long before=profiles.getOrCreate(a.getUUID(),a.getGameProfile().getName()).xp();check(h,FortressLabBridge.claim(a)&&!FortressLabBridge.claim(a),"DG reward lost/duplicated");check(h,profiles.getOrCreate(a.getUUID(),a.getGameProfile().getName()).xp()==before+state.plan().reward(),"DG reward wrong amount");
   a.setPos(-12.5,112,128.5);ThemedWorlds.leave(a);check(h,a.serverLevel()==outer&&a.getX()==400.25&&a.getZ()==400.75&&a.experienceLevel==17&&inv.equals(a.getInventory().save(new ListTag()))&&WorldTravelStore.get(server).point(a.getUUID())==null,"DG safe return from outside walls changed state");
   if(mode==FortressRules.Mode.NORMAL){a.setOnGround(true);check(h,server.getCommands().performPrefixedCommand(a.createCommandSourceStack(),"drako ruptura entrar")==1&&a.serverLevel().dimension().equals(br.com.drakomanico.core.adventure.RiftAdventure.ARENA),"Integrated Carmesim entry failed");check(h,server.getCommands().performPrefixedCommand(a.createCommandSourceStack(),"drako ruptura sair")==1&&a.serverLevel()==outer&&inv.equals(a.getInventory().save(new ListTag()))&&a.experienceLevel==17,"Integrated Carmesim return changed inventory/XP");check(h,server.getLevel(br.com.drakomanico.core.adventure.RiftAdventure.ARENA).getForcedChunks().isEmpty(),"Carmesim left forced chunks after withdrawal");}
  }
  // An unfinished run must also release its travel restriction when a player withdraws.
  var retained=FortressLabStore.get(server);var temp=new FortressLabStore();var id=uuid("withdrawn040");temp.start(Map.of(id,UUID.randomUUID()));temp.withdraw(id);check(h,!temp.participating(id)&&retained.completed(),"Withdrawal keeps global travel lock");h.succeed();
 }
}
