package br.com.drakomanico.core.atlas;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import net.minecraft.nbt.CompoundTag;
import java.util.UUID;
class AtlasStoreTest {
    private static AtlasPoint point(){return new AtlasPoint(UUID.randomUUID(),"minecraft:overworld",-20,70,12,"Covil",0);}
    @Test void markersSurviveNbtRoundtripAndStayPrivate(){var a=UUID.randomUUID();var b=UUID.randomUUID();var store=new AtlasStore();var p=point();store.add(a,p);var restored=AtlasStore.load(store.save(new CompoundTag()));assertEquals(java.util.List.of(p),restored.points(a));assertTrue(restored.points(b).isEmpty());restored.remove(b,p.id());assertEquals(1,restored.points(a).size());restored.remove(a,p.id());assertTrue(restored.points(a).isEmpty());}
    @Test void dimensionSurvivesRoundtrip(){var owner=UUID.randomUUID();var store=new AtlasStore();store.add(owner,new AtlasPoint(UUID.randomUUID(),"drakomanico_core:rupture",1,82,3,"Ruptura",0));assertEquals("drakomanico_core:rupture",AtlasStore.load(store.save(new CompoundTag())).points(owner).get(0).dimension());}
    @Test void capsPersonalMarkersAndRejectsSystemSpoofing(){var owner=UUID.randomUUID();var store=new AtlasStore();for(int i=0;i<64;i++)store.add(owner,point());assertThrows(IllegalStateException.class,()->store.add(owner,point()));assertThrows(IllegalArgumentException.class,()->new AtlasStore().add(owner,new AtlasPoint(UUID.randomUUID(),"minecraft:overworld",0,64,0,"Natal",1)));}
    @Test void futureSchemaIsProtectedAndPreserved(){var tag=new CompoundTag();tag.putInt("schema",99);tag.putString("future","keep");var store=AtlasStore.load(tag);assertThrows(IllegalStateException.class,()->store.add(UUID.randomUUID(),point()));assertEquals(tag,store.save(new CompoundTag()));}
    @Test void corruptCoordinatesCannotSilentlyBecomeOrigin(){var owner=UUID.randomUUID();var store=new AtlasStore();store.add(owner,point());var tag=store.save(new CompoundTag());tag.getList("owners",10).getCompound(0).getList("points",10).getCompound(0).remove("x");var loaded=AtlasStore.load(tag);assertThrows(IllegalStateException.class,()->loaded.points(owner));assertEquals(tag,loaded.save(new CompoundTag()));}
    @Test void namesAndBoundsAreValidated(){assertEquals("Covil",AtlasPoint.cleanName("  Covil\n  "));assertThrows(IllegalArgumentException.class,()->AtlasPoint.cleanName(" "));assertThrows(IllegalArgumentException.class,()->new AtlasPoint(UUID.randomUUID(),"bad dimension",0,64,0,"Ponto",0));assertThrows(IllegalArgumentException.class,()->new AtlasPoint(UUID.randomUUID(),"minecraft:overworld",Integer.MIN_VALUE,64,0,"Ponto",0));}
}
