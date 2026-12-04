package br.com.drakomanico.core.worlds;
import br.com.drakomanico.core.adventure.ReturnPoint;
import java.util.UUID;
import net.minecraft.nbt.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class WorldTravelStoreTest {
 @Test void nightmareOriginAndOneTimeRecoverySurviveReload() {
     var store = new WorldTravelStore();
     var id = UUID.randomUUID();
     var origin = new ReturnPoint("minecraft:overworld", 1, 64, 2, 0, 0);
     store.beginNightmare(id, origin);
     store.setSanctuary(new net.minecraft.core.BlockPos(96, 65, 0));
     org.junit.jupiter.api.Assertions.assertTrue(store.claimRecovery(id));
     var copy = WorldTravelStore.load(store.save(new CompoundTag()));
     assertEquals(origin, copy.point(id));
     org.junit.jupiter.api.Assertions.assertTrue(copy.inNightmare(id));
     assertEquals(store.sanctuary(), copy.sanctuary());
     org.junit.jupiter.api.Assertions.assertFalse(copy.claimRecovery(id));
     copy.finish(id);
     org.junit.jupiter.api.Assertions.assertFalse(copy.inNightmare(id));
     assertNull(copy.point(id));
 }
 @Test void aSecondEntryCannotReplaceTheOriginalReturn(){var s=new WorldTravelStore();var id=UUID.randomUUID();var p=new ReturnPoint("minecraft:overworld",1.25,64,3.75,30,12);s.begin(id,p);assertThrows(IllegalStateException.class,()->s.begin(id,new ReturnPoint("minecraft:overworld",99,88,77,0,0)));var copy=WorldTravelStore.load(s.save(new CompoundTag()));assertEquals(p,copy.point(id));copy.finish(id);assertNull(copy.point(id));}
 @Test void futureOrMalformedDataIsPreservedWithoutWrites(){for(int version:new int[]{1,999}){var t=new CompoundTag();t.putInt("schema",version);t.putString("returns","bad");var s=WorldTravelStore.load(t);assertThrows(IllegalStateException.class,()->s.point(UUID.randomUUID()));assertEquals(t,s.save(new CompoundTag()));}}
 @Test void duplicateOwnersFailClosed(){var s=new WorldTravelStore();s.begin(UUID.randomUUID(),new ReturnPoint("minecraft:overworld",1,64,2,0,0));var t=s.save(new CompoundTag());var l=(ListTag)t.get("returns");l.add(l.getCompound(0).copy());var copy=WorldTravelStore.load(t);assertThrows(IllegalStateException.class,()->copy.point(UUID.randomUUID()));assertEquals(t,copy.save(new CompoundTag()));}
}
