package br.com.drakomanico.core.profile;

import java.util.*;
import com.mojang.authlib.GameProfile;
import br.com.drakomanico.core.rpg.Specialization;
import br.com.drakomanico.core.gear.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.gametest.*;

@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class ProfileNamingGameTests {
    private static ServerPlayer player(GameTestHelper h){var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"NameProbe"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,PacketSendListener listener){}},p){@Override public void send(Packet<?> packet){}};return p;}
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_character_name_saved_without_reset(GameTestHelper h){
        var p=player(h);var other=player(h);var store=ProfileStore.get(p.server);var original=store.getOrCreate(p.getUUID(),"Original");store.grant(p.getUUID(),500);store.allocate(p.getUUID(),0,3,2);store.specialize(p.getUUID(),Specialization.VANGUARD);store.getOrCreate(other.getUUID(),"Outro");
        var sword=new ItemStack(Items.IRON_SWORD);GearData.write(sword,new GearData(500,2,1,"frost"));p.getInventory().setItem(0,sword);var itemBefore=sword.save(new CompoundTag());var before=store.save(new CompoundTag());
        h.assertTrue(!ProfileNaming.save(p,"§inválido").accepted()&&before.equals(store.save(new CompoundTag())),"Invalid name changed profile");
        h.assertTrue(!ProfileNaming.save(p,"Spam").accepted(),"Immediate replay bypassed throttle");
        h.runAfterDelay(21,()->{
            h.assertTrue(ProfileNaming.save(p,"  José das Brumas  ").accepted(),"Valid accented name refused");
            var now=store.getOrCreate(p.getUUID(),"Ignored");h.assertTrue(now.id().equals(original.id())&&now.name().equals("José das Brumas")&&now.xp()==500&&now.vitality()==1&&now.specialization()==Specialization.VANGUARD,"Name save reset identity/progression/build");
            h.assertTrue(store.getOrCreate(other.getUUID(),"Ignored").name().equals("Outro")&&itemBefore.equals(p.getInventory().getItem(0).save(new CompoundTag())),"Rename changed another owner or equipment");
            try(var input=java.nio.file.Files.newInputStream(p.server.getWorldPath(LevelResource.ROOT).resolve("data/"+ProfileStore.KEY+".dat"))){var disk=ProfileStore.load(NbtIo.readCompressed(input).getCompound("data"));h.assertTrue(!disk.isBlocked()&&disk.getOrCreate(p.getUUID(),"Ignored").equals(now),"Name not persisted in real compressed save");}catch(java.io.IOException error){throw new IllegalStateException(error);}
            var fresh=player(h);h.assertTrue(ProfileNaming.save(fresh,"Raven").accepted(),"Fresh character name refused");var created=store.getOrCreate(fresh.getUUID(),"Ignored");h.assertTrue(created.name().equals("Raven")&&created.xp()==0&&!created.id().equals(fresh.getUUID()),"New character slot incorrect");h.succeed();
        });
    }
}
