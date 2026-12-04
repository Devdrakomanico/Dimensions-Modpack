package br.com.drakomanico.core.adventure;

import br.com.drakomanico.core.profile.ProfileStore;
import net.minecraft.nbt.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AdventureTest{
    @Test void waveMustBeConfirmedBeforeBossAndCompletion(){
        var r=new RiftRun(UUID.randomUUID());var player=UUID.randomUUID();r.join(player);assertFalse(r.advance());
        var enemy=UUID.randomUUID();r.arm(List.of(enemy));assertFalse(r.advance());assertFalse(r.death(UUID.randomUUID()));
        assertTrue(r.death(enemy));assertFalse(r.death(enemy));assertTrue(r.advance());assertEquals(RiftRun.Phase.BOSS,r.phase);
        var boss=UUID.randomUUID();r.arm(List.of(boss));assertTrue(r.death(boss));assertTrue(r.advance());assertFalse(r.active());assertFalse(r.advance());assertTrue(r.eligible(player));
    }
    @Test void rosterIsBoundedAndWithdrawnCannotRejoin(){
        var r=new RiftRun(UUID.randomUUID());var a=UUID.randomUUID();r.join(a);assertFalse(r.join(a));r.withdrawn.add(a);assertFalse(r.eligible(a));assertThrows(IllegalStateException.class,()->r.join(a));
        for(int i=0;i<7;i++)r.join(UUID.randomUUID());assertThrows(IllegalStateException.class,()->r.join(UUID.randomUUID()));
    }
    @Test void runRoundTripRetainsRosterEnemyAndStage(){
        var r=new RiftRun(UUID.randomUUID());r.join(UUID.randomUUID());r.arm(List.of(UUID.randomUUID()));r.elapsedSeconds=23;r.idleSeconds=2;
        var copy=RiftRun.load(r.save());assertEquals(r.id,copy.id);assertEquals(r.members,copy.members);assertEquals(r.enemies,copy.enemies);assertTrue(copy.armed);assertEquals(23,copy.elapsedSeconds);
    }
    @Test void malformedRunAndFutureStoreAreProtected(){
        var r=new RiftRun(UUID.randomUUID());r.join(UUID.randomUUID());r.arm(List.of(UUID.randomUUID()));var bad=r.save();bad.putString("phase","COMPLETE");assertThrows(IllegalArgumentException.class,()->RiftRun.load(bad));
        var root=new CompoundTag();root.putInt("schema",999);var store=AdventureStore.load(root);assertThrows(IllegalStateException.class,store::requireWritable);assertEquals(root,store.save(new CompoundTag()));
    }
    @Test void adventureStoreRetainsHomeReturnPortalAndOfflineReward(){
        var s=new AdventureStore();var owner=UUID.randomUUID();var point=new ReturnPoint("minecraft:overworld",0.5,100,-6.5,30,0);s.homes.put(owner,point);s.returns.put(owner,point);s.portal=point;s.prepared=true;
        s.run=new RiftRun(UUID.randomUUID());s.run.join(owner);s.pendingRewards.put(owner,new LinkedHashSet<>(List.of(s.run.id)));
        var copy=AdventureStore.load(s.save(new CompoundTag()));copy.requireWritable();assertEquals(point,copy.homes.get(owner));assertEquals(point,copy.returns.get(owner));assertEquals(point,copy.portal);assertEquals(s.run.id,copy.pendingRewards.get(owner).iterator().next());
    }
    @Test void rewardIsIdempotentAcrossProfileSaveAndIsolatedByOwner(){
        var s=new ProfileStore();var a=UUID.randomUUID();var b=UUID.randomUUID();var run=UUID.randomUUID();s.getOrCreate(a,"A");s.getOrCreate(b,"B");
        assertTrue(s.claimAdventureReward(a,run,40));assertFalse(s.claimAdventureReward(a,run,40));
        var copy=ProfileStore.load(s.save(new CompoundTag()));assertFalse(copy.claimAdventureReward(a,run,40));assertEquals(40,copy.getOrCreate(a,"A").xp());assertTrue(copy.claimAdventureReward(b,run,40));assertEquals(40,copy.getOrCreate(b,"B").xp());
    }
    @Test void schemaTwoMigratesWithoutLosingBuildAndRejectsMalformedLedger(){
        var s=new ProfileStore();var id=UUID.randomUUID();s.getOrCreate(id,"Drako");s.grant(id,250);s.allocate(id,0,3,2);
        var old=s.save(new CompoundTag());old.putInt("schema",2);old.remove("adventureClaims");var copy=ProfileStore.load(old);assertFalse(copy.isBlocked());assertTrue(copy.isDirty());assertEquals(250,copy.getOrCreate(id,"A").xp());assertEquals(1,copy.getOrCreate(id,"A").vitality());
        var bad=copy.save(new CompoundTag());bad.remove("adventureClaims");assertTrue(ProfileStore.load(bad).isBlocked());
    }
    @Test void returnPointRejectsNonFiniteOrIncompleteCoordinates(){
        assertThrows(IllegalArgumentException.class,()->new ReturnPoint("minecraft:overworld",Double.NaN,80,0,0,0));
        assertThrows(IllegalArgumentException.class,()->ReturnPoint.load(new CompoundTag()));
    }
}
