package br.com.drakomanico.core;

import br.com.drakomanico.core.profile.*;
import br.com.drakomanico.core.rpg.*;
import net.minecraft.nbt.*;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class RpgProgressionTest {
    @Test void schemaOneMigrationKeepsIdentityAndXp(){
        UUID id=UUID.randomUUID(),owner=UUID.randomUUID();CompoundTag root=new CompoundTag(),p=new CompoundTag();ListTag list=new ListTag();
        root.putInt("schema",1);p.putUUID("id",id);p.putUUID("owner",owner);p.putString("name","Drako Laboratório");p.putLong("xp",250);list.add(p);root.put("profiles",list);
        var store=ProfileStore.load(root);assertFalse(store.isBlocked());assertTrue(store.isDirty());
        var value=store.getOrCreate(owner,"OutroNome");assertEquals(id,value.id());assertEquals(250,value.xp());assertEquals(4,value.availablePoints(3,2));assertEquals(0,value.spentPoints());
        assertEquals(ProfileStore.SCHEMA,store.save(new CompoundTag()).getInt("schema"));assertEquals(id,root.getList("profiles",10).getCompound(0).getUUID("id"));
    }
    @Test void spendingUsesServerBudgetAndKeepsOtherAccountIsolated(){
        var store=new ProfileStore();UUID a=UUID.randomUUID(),b=UUID.randomUUID();store.getOrCreate(a,"A");store.getOrCreate(b,"B");store.grant(a,250);
        for(int i=0;i<4;i++)store.allocate(a,0,3,2);
        assertThrows(IllegalArgumentException.class,()->store.allocate(a,1,3,2));assertThrows(IllegalArgumentException.class,()->store.allocate(a,99,3,2));
        var copy=ProfileStore.load(store.save(new CompoundTag()));assertEquals(4,copy.getOrCreate(a,"A").vitality());assertEquals(0,copy.getOrCreate(b,"B").vitality());
    }
    @Test void pathIsOneTimeAndAdminResetDoesNotResetXpOrIdentity(){
        var store=new ProfileStore();UUID owner=UUID.randomUUID();var original=store.getOrCreate(owner,"Drako");store.grant(owner,250);store.allocate(owner,3,3,2);store.specialize(owner,Specialization.ARCANIST);
        assertThrows(IllegalArgumentException.class,()->store.specialize(owner,Specialization.VANGUARD));
        var round=ProfileStore.load(store.save(new CompoundTag()));assertEquals(Specialization.ARCANIST,round.getOrCreate(owner,"Drako").specialization());
        round.resetBuild(owner);var reset=round.getOrCreate(owner,"Drako");assertEquals(original.id(),reset.id());assertEquals(250,reset.xp());assertEquals(4,reset.availablePoints(3,2));
    }
    @Test void invalidNewSchemaNeverDropsOrReinitializesStats(){
        var store=new ProfileStore();store.getOrCreate(UUID.randomUUID(),"Drako");var root=store.save(new CompoundTag());root.getList("profiles",10).getCompound(0).putInt("strength",101);
        var bad=ProfileStore.load(root);assertTrue(bad.isBlocked());assertEquals(root,bad.save(new CompoundTag()));
    }
    @Test void killRewardCapsAndXpLimitAreSafe(){
        assertEquals(10,RewardRules.reward(20,.5,1000,0));assertEquals(1000,RewardRules.reward(10000000,.5,1000,0));
        assertEquals(0,RewardRules.reward(Double.NaN,.5,1000,0));assertEquals(0,RewardRules.reward(-20,.5,1000,0));
        assertEquals(1,RewardRules.reward(100,.5,1000,CharacterProfile.MAX_XP-1));assertEquals(0,RewardRules.reward(100,.5,1000,CharacterProfile.MAX_XP));
    }
}
