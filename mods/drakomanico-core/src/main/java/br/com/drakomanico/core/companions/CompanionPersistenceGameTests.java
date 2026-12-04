package br.com.drakomanico.core.companions;

import static br.com.drakomanico.core.companions.CompanionGameTests.*;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.gametest.*;

/** Two boots of an explicitly opted-in disposable server; not a network reconnection test. */
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class CompanionPersistenceGameTests {
    @GameTest(template="pet_vault.empty",timeoutTicks=500)
    public void drako_companion_disk_restart(GameTestHelper h) {
        var server=h.getLevel().getServer();var world=server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        h.assertTrue(world.getFileName().toString().equals("DRAKO-COMPANIONS-030"),"Disposable world guard");
        var file=world.resolve("drako-companion-probe.dat").toFile();
        if(!Boolean.getBoolean("drako.companions.persistence.verify")) {
            h.assertTrue(!file.exists(),"Do not overwrite persistence baseline");
            var p=player(h.getLevel());var wolf=spawn(h,"minecraft:wolf",p);var horse=spawn(h,"swem:swem_horse",p);
            h.runAfterDelay(3,()->{try {
                interact(p,wolf);interact(p,horse);var rows=PetVaultRoster.read(p).entries();
                var pet=rows.stream().filter(e->e.kind()==CompanionRules.Kind.PET).findFirst().orElseThrow();
                var mount=rows.stream().filter(e->e.kind()==CompanionRules.Kind.MOUNT).findFirst().orElseThrow();
                CompanionService.operate(p,1,pet.id());var state=CompanionService.operate(p,1,mount.id());
                CompanionJournal.get(server).put(p.getUUID(),pet.id(),new CompanionJournal.Entry(50,700,500,300,1,true));
                var data=new CompoundTag();data.putUUID("owner",p.getUUID());data.putString("name",p.getGameProfile().getName());
                data.putUUID("character",state.character());data.putUUID("pet",pet.id());data.putUUID("mount",mount.id());
                data.put("player",p.saveWithoutId(new CompoundTag()));
                NbtIo.writeCompressed(data,file);server.overworld().getDataStorage().save();
                h.assertTrue(file.length()>0,"Player fixture not written");h.succeed();
            }catch(Exception ex){throw new IllegalStateException("Persist companion baseline",ex);}});
            return;
        }
        try {
            var data=NbtIo.readCompressed(file);var id=data.getUUID("owner");
            var p=new ServerPlayer(server,h.getLevel(),new GameProfile(id,data.getString("name")));
            p.connection=new ServerGamePacketListenerImpl(server,new Connection(PacketFlow.SERVERBOUND),p){@Override public void send(Packet<?> packet){}};
            p.load(data.getCompound("player"));p.setPos(h.absolutePos(new net.minecraft.core.BlockPos(2,2,2)).getCenter());
            var state=CompanionService.operate(p,0,null);var rows=state.roster().entries();
            h.assertTrue(rows.size()==2&&state.character().equals(data.getUUID("character")),"Collection/profile did not survive reboot");
            h.assertTrue(state.loadout().pet().equals(data.getUUID("pet"))&&state.loadout().mount().equals(data.getUUID("mount")),"Selected identities changed on disk");
            var meta=CompanionJournal.get(server).find(id,data.getUUID("pet"));
            h.assertTrue(meta.equals(new CompanionJournal.Entry(50,700,500,300,1,true)),"Journal changed across restart");
            var before=pets(p);var pet=rows.stream().filter(e->e.id().equals(data.getUUID("pet"))).findFirst().orElseThrow();
            CompanionInvocation.toggle(p,pet.id());
            h.runAfterDelay(100,()->{
                h.assertTrue(PetVaultRoster.read(p).entries().stream().anyMatch(e->e.id().equals(pet.id())&&e.summoned()),"Restored pet cannot summon");
                CompanionInvocation.toggle(p,pet.id());h.runAfterDelay(100,()->{
                    var end=PetVaultRoster.read(p).entries();h.assertTrue(end.size()==2&&end.stream().noneMatch(CompanionEntry::summoned),"Recall after restart duplicated or left an active creature");
                    h.assertTrue(pets(p).size()==before.size(),"Native archive count changed");h.succeed();
                });
            });
        }catch(Exception ex){throw new IllegalStateException("Read persisted companions",ex);}
    }
}
