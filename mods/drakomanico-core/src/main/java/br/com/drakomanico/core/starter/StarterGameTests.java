package br.com.drakomanico.core.starter;
import java.util.*;
import java.nio.file.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.nbt.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import br.com.drakomanico.core.profile.*;
import br.com.drakomanico.core.rpg.Specialization;

@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class StarterGameTests {
    @GameTest(template="pet_vault.empty",timeoutTicks=120)
    public void drako_intro_managed_spectator_finish_and_basic_weapons(GameTestHelper h){
        h.assertTrue(StarterKit.available(),"Pinned WoM weapons missing");
        for(var kit:StarterKit.values())h.assertTrue(br.com.drakomanico.core.gear.GearRules.eligible(kit.main().get(0)),"Starter WoM item cannot evolve: "+kit.weaponId);
        var p=player(h);double x=p.getX(),y=p.getY(),z=p.getZ();IntroService.begin(p);
        h.assertTrue(p.isSpectator()&&IntroService.active(p),"Managed introduction not spectator");
        h.assertTrue(!IntroService.finish(p)&&!StarterService.claim(p,0).claimed(),"Incomplete name allowed finish or reward");
        h.assertTrue(ProfileNaming.save(p,"Herói do Alfa").accepted()&&IntroService.named(p),"Real name save did not advance introduction");
        h.assertTrue(StarterService.claim(p,0).claimed()&&p.isSpectator(),"Managed spectator could not receive kit or left too early");
        h.assertTrue(p.getInventory().countItem(StarterKit.SWORD.weapon())==1&&p.getInventory().getItem(38).is(Items.IRON_CHESTPLATE),"Action kit missing weapon/iron armor");
        var items=inventory(p);h.assertTrue(IntroService.finish(p)&&p.gameMode.getGameModeForPlayer()==GameType.SURVIVAL&&!IntroService.pending(p),"Finish failed to restore survival");
        h.assertTrue(p.getX()==x&&p.getY()==y&&p.getZ()==z&&!IntroService.finish(p)&&items.equals(inventory(p)),"Completion moved/rewarded twice");h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=120)
    public void drako_intro_suspend_reload_resume_and_original_modes(GameTestHelper h){
        for(var mode:List.of(GameType.SURVIVAL,GameType.CREATIVE,GameType.ADVENTURE)){
            var p=player(h);p.setGameMode(mode);IntroService.begin(p);IntroService.begin(p);h.assertTrue(p.isSpectator(),"Begin did not enter spectator");
            IntroService.suspend(p);h.assertTrue(p.gameMode.getGameModeForPlayer()==mode&&!IntroService.active(p)&&IntroService.pending(p),"Suspend lost original mode/resume record");
            var disk=p.saveWithoutId(new CompoundTag());var joined=player(h,p.getUUID());joined.load(disk);IntroService.begin(joined);
            h.assertTrue(joined.isSpectator()&&IntroService.active(joined),"Pending introduction did not resume after native NBT load");
            h.assertTrue(ProfileNaming.save(joined,"Ressonante").accepted(),"Resume could not save name");h.assertTrue(StarterService.claim(joined,1).claimed()&&IntroService.finish(joined),"Resume could not complete");
            h.assertTrue(joined.gameMode.getGameModeForPlayer()==mode,"Completion granted/lost original game mode");
        }h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=120)
    public void drako_intro_hold_damage_and_foreign_owner(GameTestHelper h){
        var p=player(h);var other=player(h);double x=p.getX();IntroService.begin(p);p.setPos(x+12,p.getY(),p.getZ());p.setDeltaMovement(1,1,1);
        IntroService.tick(new net.minecraftforge.event.TickEvent.PlayerTickEvent(net.minecraftforge.event.TickEvent.Phase.END,p));
        h.assertTrue(p.getX()==x&&p.getDeltaMovement().lengthSqr()==0,"Spectator escaped anchor");
        var event=new net.minecraftforge.event.entity.living.LivingAttackEvent(p,p.damageSources().generic(),8);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);h.assertTrue(event.isCanceled(),"Incoming damage not protected");
        var outgoing=new net.minecraftforge.event.entity.living.LivingAttackEvent(other,p.damageSources().playerAttack(p),8);net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(outgoing);h.assertTrue(outgoing.isCanceled(),"Held player could damage another player");
        h.assertTrue(!IntroService.finish(other)&&other.gameMode.getGameModeForPlayer()==GameType.SURVIVAL&&IntroService.active(p),"Other player ended hold or gained mode");
        IntroService.suspend(p);h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=120)
    public void drako_intro_legacy_receipt_and_corrupt_hold_preserved(GameTestHelper h){
        var p=player(h);h.assertTrue(StarterService.claim(p,2).claimed(),"Staff/bow kit refused");p.getPersistentData().getCompound(StarterService.KEY).remove("edition");var before=inventory(p);
        IntroService.begin(p);h.assertTrue(!p.isSpectator()&&!IntroService.active(p)&&StarterService.edition(p)==1,"Legacy claim started new hold/reward");
        h.assertTrue(StarterService.status(p).claimed()&&!StarterService.claim(p,0).available()&&before.equals(inventory(p)),"Legacy receipt reset on edition change");
        var broken=player(h);broken.getPersistentData().putString(IntroService.KEY,"preserve");IntroService.begin(broken);h.assertTrue(!broken.isSpectator()&&broken.getPersistentData().getString(IntroService.KEY).equals("preserve"),"Invalid hold changed mode/data");h.succeed();
    }
    private static ServerPlayer player(GameTestHelper h,UUID id){var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(id,"StarterProbe"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,PacketSendListener listener){}},p){@Override public void send(Packet<?> packet){}};p.setGameMode(GameType.SURVIVAL);return p;}
    private static ServerPlayer player(GameTestHelper h){return player(h,UUID.randomUUID());}
    private static ListTag inventory(ServerPlayer p){return p.getInventory().save(new ListTag());}
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_starter_once_pig_equipment_and_profile_preserved(GameTestHelper h){
        var p=player(h);var store=ProfileStore.get(p.server);var profile=store.getOrCreate(p.getUUID(),"José");store.grant(p.getUUID(),300);store.specialize(p.getUUID(),Specialization.VANGUARD);var before=store.getOrCreate(p.getUUID(),"Ignored");
        h.assertTrue(!StarterService.claim(p,99).claimed()&&!p.getPersistentData().contains(StarterService.KEY),"Invalid choice mutated receipt");
        h.assertTrue(StarterService.claim(p,0).claimed(),"Valid starter rejected");
        h.assertTrue(p.getInventory().countItem(StarterKit.SWORD.weapon())==1&&p.getInventory().countItem(Items.PIG_SPAWN_EGG)==1&&p.getInventory().countItem(Items.SADDLE)==1&&p.getInventory().countItem(Items.CARROT_ON_A_STICK)==1,"Starter weapon/mount contents incorrect");
        h.assertTrue(p.getInventory().getItem(38).is(Items.IRON_CHESTPLATE)&&p.getInventory().getItem(40).isEmpty(),"Empty armor/offhand not equipped");
        var items=inventory(p);StarterService.claim(p,2);h.assertTrue(items.equals(inventory(p)),"Replay/change of choice duplicated items");
        store.rename(p.getUUID(),"Outro nome");store.resetBuild(p.getUUID());StarterService.claim(p,1);h.assertTrue(items.equals(inventory(p)),"Rename/build reset reset starter receipt");
        h.assertTrue(store.getOrCreate(p.getUUID(),"Ignored").id().equals(profile.id())&&store.getOrCreate(p.getUUID(),"Ignored").xp()==before.xp(),"Kit changed identity or XP");h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=150)
    public void drako_starter_full_inventory_retry_and_existing_armor(GameTestHelper h){
        var p=player(h);for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.DIRT,64));p.getInventory().setItem(38,new ItemStack(Items.DIAMOND_CHESTPLATE));var before=inventory(p);
        h.assertTrue(!StarterService.claim(p,1).claimed()&&before.equals(inventory(p))&&!p.getPersistentData().contains(StarterService.KEY),"Full inventory partially received kit");
        for(int i=1;i<36;i++)p.getInventory().setItem(i,ItemStack.EMPTY);
        h.runAfterDelay(21,()->{h.assertTrue(StarterService.claim(p,1).claimed(),"Retry after space freed failed");h.assertTrue(p.getInventory().getItem(38).is(Items.DIAMOND_CHESTPLATE)&&p.getInventory().getItem(0).is(Items.DIRT)&&p.getInventory().getItem(0).getCount()==64&&p.getInventory().countItem(Items.IRON_CHESTPLATE)==1,"Existing gear replaced or gift lost");h.succeed();});
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=150)
    public void drako_starter_native_player_nbt_reload_and_clone(GameTestHelper h)throws Exception{
        var p=player(h);h.assertTrue(StarterService.claim(p,2).claimed(),"Bow kit rejected");
        // Simulated players are not connected to PlayerList. Round-trip the real native
        // player serializer on disk; production uses PlayerList.saveAll for connected players.
        var file=p.server.getWorldPath(LevelResource.ROOT).resolve("starter-test-data").resolve(p.getUUID()+".dat");Files.createDirectories(file.getParent());try(var out=Files.newOutputStream(file)){NbtIo.writeCompressed(p.saveWithoutId(new CompoundTag()),out);}CompoundTag disk;try(var in=Files.newInputStream(file)){disk=NbtIo.readCompressed(in);}
        var receipt=disk.getCompound("ForgeData").getCompound(StarterService.KEY);h.assertTrue(receipt.getBoolean("claimed")&&receipt.getInt("choice")==2,"Receipt not saved alongside player inventory");
        var joined=player(h,p.getUUID());joined.load(disk);var items=inventory(joined);StarterService.claim(joined,0);h.assertTrue(items.equals(inventory(joined))&&joined.getInventory().countItem(Items.ARROW)==32,"Reload allowed duplicate starter");
        var clone=player(h,p.getUUID());StarterService.copyReceipt(joined,clone);h.assertTrue(StarterService.status(clone).claimed()&&!StarterService.status(player(h)).claimed(),"Clone lost receipt or leaked to other owner");h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_starter_spectator_and_corrupt_receipt_fail_closed(GameTestHelper h){
        var spectator=player(h);spectator.setGameMode(GameType.SPECTATOR);h.assertTrue(!StarterService.claim(spectator,0).claimed()&&inventory(spectator).isEmpty(),"Spectator received starter");
        var corrupt=player(h);corrupt.getPersistentData().putString(StarterService.KEY,"invalid");h.assertTrue(!StarterService.claim(corrupt,0).claimed()&&!StarterService.status(corrupt).available()&&inventory(corrupt).isEmpty(),"Corrupt receipt silently reset");h.succeed();
    }
}
