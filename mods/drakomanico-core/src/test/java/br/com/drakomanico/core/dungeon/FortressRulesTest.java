package br.com.drakomanico.core.dungeon;
import java.util.*;
import net.minecraft.nbt.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FortressRulesTest {
 @Test void modesMatchApprovedDraft(){var n=FortressRules.plan(FortressRules.Mode.NORMAL,45);var h=FortressRules.plan(FortressRules.Mode.DIFICIL,45);assertEquals(7,n.chains()+n.runes());assertEquals(9,h.chains()+h.runes());assertEquals(80,n.reward());assertEquals(100,h.reward());assertEquals(50,h.recommended());assertEquals(100,FortressRules.plan(FortressRules.Mode.DIFICIL,100).recommended());}
 @Test void snapshotCannotBeChangedOrCompletedByScoreboardAlone(){var s=new FortressLabStore();var mode=FortressRules.plan(FortressRules.Mode.DIFICIL,45);s.start(Map.of(UUID.randomUUID(),UUID.randomUUID()),mode);assertThrows(IllegalStateException.class,s::finish);assertThrows(IllegalStateException.class,()->s.start(Map.of(UUID.randomUUID(),UUID.randomUUID()),FortressRules.plan(FortressRules.Mode.NORMAL,45)));var corrupt=mode.save();corrupt.putInt("reward",100000);assertThrows(IllegalArgumentException.class,()->FortressRules.load(corrupt));}
 @Test void enemyRegistryAndCompletionSurviveSerialization(){var s=new FortressLabStore();s.start(Map.of(UUID.randomUUID(),UUID.randomUUID()),FortressRules.plan(FortressRules.Mode.NORMAL,45));var id=UUID.randomUUID();s.arm(id,"c");var copy=FortressLabStore.load(s.save(new CompoundTag()));assertTrue(copy.defeated(id));assertFalse(copy.defeated(id));assertEquals(1,copy.kills("c"));assertFalse(copy.encountersDone());}
 @Test void oldSessionsRemainNormalAndFutureDataIsPreserved(){var s=new FortressLabStore();s.start(Map.of(UUID.randomUUID(),UUID.randomUUID()));var old=s.save(new CompoundTag());old.putInt("schema",1);for(var key:List.of("plan","legacy","enemies","kills0","kills1","kills2"))old.remove(key);var loaded=FortressLabStore.load(old);assertTrue(loaded.legacy());assertEquals(80,loaded.plan().reward());var future=old.copy();future.putInt("schema",999);assertThrows(IllegalStateException.class,()->FortressLabStore.load(future).writable());assertEquals(future,FortressLabStore.load(future).save(new CompoundTag()));}
}
