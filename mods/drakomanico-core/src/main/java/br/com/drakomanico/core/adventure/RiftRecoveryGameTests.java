package br.com.drakomanico.core.adventure;

import java.util.*;
import com.mojang.authlib.GameProfile;
import br.com.drakomanico.core.profile.ProfileStore;
import br.com.drakomanico.core.gear.*;
import br.com.drakomanico.core.companions.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.*;

/** Explicit disposable-server probes. Login events and native teleport, without real sockets. */
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class RiftRecoveryGameTests {
    private static ServerPlayer player(GameTestHelper h){
        var arena=h.getLevel().getServer().getLevel(RiftAdventure.ARENA);
        if(arena==null)throw new IllegalStateException("Rift dimension absent");
        var p=new ServerPlayer(arena.getServer(),arena,new GameProfile(UUID.randomUUID(),"RiftProbe"));
        p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,PacketSendListener listener){}},p){@Override public void send(Packet<?> packet){}};
        p.setPos(.5,81,.5);arena.addNewPlayer(p);return p;
    }
    private static UUID returning(GameTestHelper h,ServerPlayer p){
        var pos=h.absolutePos(new BlockPos(2,2,2));var level=h.getLevel();
        level.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(pos.above(),Blocks.AIR.defaultBlockState());
        var s=AdventureStore.get(p.server);var point=new ReturnPoint(level.dimension().location().toString(),pos.getX()+.5,pos.getY(),pos.getZ()+.5,45,0);
        s.homes.put(p.getUUID(),point);s.returns.put(p.getUUID(),point);s.run=new RiftRun(UUID.randomUUID());s.run.join(p.getUUID());s.run.fail();s.setDirty();return s.run.id;
    }
    private static void cleanup(ServerPlayer p){p.serverLevel().removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);}
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_rift_return_with_protected_reward(GameTestHelper h){
        var p=player(h);var run=returning(h,p);var s=AdventureStore.get(p.server);s.pendingRewards.put(p.getUUID(),new LinkedHashSet<>(List.of(run)));
        var data=p.server.overworld().getDataStorage();var original=ProfileStore.get(p.server);var future=new CompoundTag();future.putInt("schema",999);var protectedStore=ProfileStore.load(future);
        try{data.set(ProfileStore.KEY,protectedStore);RiftAdventure.login(new PlayerEvent.PlayerLoggedInEvent(p));
            h.assertTrue(p.level().dimension().equals(h.getLevel().dimension())&&!s.returns.containsKey(p.getUUID()),"Protected reward prevented safe return");
            h.assertTrue(s.pendingRewards.get(p.getUUID()).contains(run)&&protectedStore.save(new CompoundTag()).equals(future),"Protected reward/data lost or overwritten");
        }finally{data.set(ProfileStore.KEY,original);original.setDirty();data.save();cleanup(p);}
        h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_rift_return_preserves_gear_and_companion_metadata(GameTestHelper h){
        var p=player(h);var home=h.absolutePos(new BlockPos(2,2,2));p.teleportTo(h.getLevel(),home.getX()+.5,home.getY(),home.getZ()+.5,0,0);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("pet_vault","pet_necklace"))));
        var wolf=CompanionGameTests.spawn(h,"minecraft:wolf",p);
        h.runAfterDelay(3,()->{try{CompanionGameTests.interact(p,wolf);var roster=PetVaultRoster.read(p).entries();h.assertTrue(roster.size()==1&&!roster.get(0).summoned(),"Native wolf was not stored");
            var run=returning(h,p);var s=AdventureStore.get(p.server);s.pendingRewards.put(p.getUUID(),new LinkedHashSet<>(List.of(run)));
            var profile=ProfileStore.get(p.server).getOrCreate(p.getUUID(),"RiftProbe");long xp=profile.xp();
            var sword=new ItemStack(Items.IRON_SWORD);GearData.write(sword,new GearData(500,2,1,"frost"));sword.getOrCreateTag().putString("external_marker","keep");p.getInventory().setItem(0,sword);var before=sword.save(new CompoundTag());
            var creature=roster.get(0).id();var journal=CompanionJournal.get(p.server);var meta=new CompanionJournal.Entry(75,700,500,300,1,true);journal.put(p.getUUID(),creature,meta);
            var loadouts=CompanionSelectionStore.get(p.server);var loadout=new CompanionLoadout(p.getUUID(),profile.id(),creature,null);loadouts.put(loadout);
            p.teleportTo(p.server.getLevel(RiftAdventure.ARENA),.5,81,.5,0,0);RiftAdventure.login(new PlayerEvent.PlayerLoggedInEvent(p));RiftAdventure.login(new PlayerEvent.PlayerLoggedInEvent(p));
            h.assertTrue(!s.returns.containsKey(p.getUUID())&&p.level().dimension().equals(h.getLevel().dimension()),"Ended run did not return player");
            h.assertTrue(before.equals(p.getInventory().getItem(0).save(new CompoundTag())),"Return changed actual gear/NBT");
            h.assertTrue(journal.find(p.getUUID(),creature).equals(meta)&&loadouts.find(p.getUUID(),profile.id()).equals(loadout),"Return changed companion journal/loadout");
            h.assertTrue(ProfileStore.get(p.server).getOrCreate(p.getUUID(),"RiftProbe").xp()==xp+40&&s.pendingRewards.get(p.getUUID()).isEmpty(),"Repeated login lost or duplicated reward");
        }finally{cleanup(p);}h.succeed();});
    }
}
