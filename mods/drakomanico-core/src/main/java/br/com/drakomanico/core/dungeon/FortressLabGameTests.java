package br.com.drakomanico.core.dungeon;

import java.util.*;
import com.mojang.authlib.GameProfile;
import br.com.drakomanico.core.profile.ProfileStore;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraftforge.gametest.*;

/** Simulated players; no sockets. End-to-end reward/exit integration, not real combat or LAN. */
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class FortressLabGameTests {
    private static ServerPlayer player(GameTestHelper h,String name,GameType mode){
        var level=h.getLevel().getServer().overworld();var p=new ServerPlayer(level.getServer(),level,new GameProfile(UUID.nameUUIDFromBytes(("fortress-test:"+name).getBytes(java.nio.charset.StandardCharsets.UTF_8)),name));
        p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,PacketSendListener listener){}},p){@Override public void send(Packet<?> packet){}};
        p.setGameMode(mode);p.setPos(48.5,65,84.5);return p;
    }
    private static void command(GameTestHelper h,String s){h.getLevel().getServer().getCommands().performPrefixedCommand(h.getLevel().getServer().createCommandSourceStack(),s);}
    private static void fails(Runnable action,GameTestHelper h,String message){boolean failed=false;try{action.run();}catch(IllegalArgumentException|IllegalStateException e){failed=true;}h.assertTrue(failed,message);}
    @GameTest(template="pet_vault.empty",timeoutTicks=160)
    public void drako_fortress_roster_reward_restart_exit(GameTestHelper h){
        if(Boolean.getBoolean("drako.fortress.resume")){resume(h);return;}
        var server=h.getLevel().getServer();var data=server.overworld().getDataStorage();var saved=FortressLabStore.get(server);data.set(FortressLabStore.KEY,new FortressLabStore());
        FortressLabStore retained=saved;
        var a=player(h,"FortA",GameType.SURVIVAL);var b=player(h,"FortB",GameType.SURVIVAL);var d=player(h,"FortD",GameType.SURVIVAL);var outsider=player(h,"FortLate",GameType.SURVIVAL);var observer=player(h,"FortView",GameType.SPECTATOR);var creative=player(h,"FortCreative",GameType.CREATIVE);
        try {
            command(h,"scoreboard objectives add drkfort dummy");command(h,"scoreboard players set #built drkfort 1");
            for(var key:List.of("#started","#cseal","#rseal","#gate","#boss","#complete"))command(h,"scoreboard players set "+key+" drkfort 0");
            var sword=new ItemStack(Items.IRON_SWORD);sword.setHoverName(net.minecraft.network.chat.Component.literal("Espada de validação"));sword.getOrCreateTag().putString("external_fixture","preserve");a.getInventory().setItem(0,sword);var inventory=a.getInventory().save(new ListTag());
            var profiles=ProfileStore.get(server);var pa=profiles.getOrCreate(a.getUUID(),"A");var pb=profiles.getOrCreate(b.getUUID(),"B");profiles.getOrCreate(d.getUUID(),"D");profiles.getOrCreate(outsider.getUUID(),"Late");
            var pending=player(h,"FortPending",GameType.SURVIVAL);
            var run=FortressLabBridge.start(server,List.of(a,b,d,pending,observer,creative));var state=FortressLabStore.get(server);
            h.assertTrue(state.members().size()==4&&!state.members().containsKey(observer.getUUID())&&!state.members().containsKey(creative.getUUID()),"Observer/creative enrolled");
            h.assertTrue(run.equals(FortressLabBridge.start(server,List.of(outsider)))&&!state.members().containsKey(outsider.getUUID()),"Retry changed frozen roster");
            fails(()->FortressLabBridge.claim(a),h,"Reward before completion");fails(()->FortressLabBridge.finish(server),h,"Incomplete seal/boss accepted");
            // A blocked return must not teleport, withdraw or change inventory.
            command(h,"fill 48 65 106 50 70 110 minecraft:stone");
            fails(()->FortressLabBridge.leave(d),h,"Blocked exit accepted");h.assertTrue(d.getZ()==84.5,"Blocked exit moved participant");
            command(h,"fill 48 65 106 50 70 110 minecraft:air");command(h,"fill 48 64 106 50 64 110 minecraft:polished_blackstone_bricks");
            FortressLabBridge.leave(d);h.assertTrue(d.getZ()>100,"Early exit failed");
            for(var key:List.of("#started","#cseal","#rseal","#gate","#boss","#complete"))command(h,"scoreboard players set "+key+" drkfort 1");
            h.assertTrue(FortressLabBridge.finish(server)&&!FortressLabBridge.finish(server),"Completion not idempotent");
            h.assertTrue(FortressLabBridge.claim(a)&&!FortressLabBridge.claim(a),"Reward duplicate");h.assertTrue(profiles.getOrCreate(a.getUUID(),"A").xp()==pa.xp()+80,"XP amount mismatch");
            fails(()->FortressLabBridge.claim(outsider),h,"Late joiner received reward");fails(()->FortressLabBridge.claim(d),h,"Withdrawn participant received reward");
            // Disk-format round trip preserves completed session + the central XP/receipt pair.
            var profileCopy=ProfileStore.load(profiles.save(new CompoundTag()));var stateCopy=FortressLabStore.load(state.save(new CompoundTag()));data.set(ProfileStore.KEY,profileCopy);data.set(FortressLabStore.KEY,stateCopy);
            h.assertTrue(!FortressLabBridge.claim(a)&&FortressLabBridge.claim(b)&&!FortressLabBridge.claim(b),"Reload duplicated/lost pending reward");h.assertTrue(profileCopy.getOrCreate(b.getUUID(),"B").xp()==pb.xp()+80,"Offline pending XP mismatch");
            h.assertTrue(inventory.equals(a.getInventory().save(new ListTag())),"Reward modified gear/inventory NBT");
            // Corrupt reward data must preserve an independent, safe exit.
            var bad=new CompoundTag();bad.putInt("schema",999);data.set(FortressLabStore.KEY,FortressLabStore.load(bad));
            a.setPos(48.5,65,84.5);FortressLabBridge.leave(a);h.assertTrue(a.getZ()>100&&inventory.equals(a.getInventory().save(new ListTag())),"Protected ledger blocked/modified exit");
            retained=stateCopy;
        } finally {data.set(FortressLabStore.KEY,retained);retained.setDirty();data.save();}
        h.succeed();
    }
    private static void resume(GameTestHelper h){
        var server=h.getLevel().getServer();var state=FortressLabStore.get(server);var profiles=ProfileStore.get(server);
        h.assertTrue(state.completed()&&state.members().size()==4,"Completed roster did not survive process restart");
        var a=player(h,"FortA",GameType.SURVIVAL);var pending=player(h,"FortPending",GameType.SURVIVAL);var d=player(h,"FortD",GameType.SURVIVAL);
        long before=profiles.getOrCreate(pending.getUUID(),"FortPending").xp();
        h.assertTrue(!FortressLabBridge.claim(a),"Restart duplicated already paid reward");
        h.assertTrue(FortressLabBridge.claim(pending)&&!FortressLabBridge.claim(pending),"Restart lost/duplicated offline reward");
        h.assertTrue(profiles.getOrCreate(pending.getUUID(),"FortPending").xp()==before+80,"Restart reward amount wrong");
        fails(()->FortressLabBridge.claim(d),h,"Restart lost withdrawal");
        server.overworld().getDataStorage().save();h.succeed();
    }
}
