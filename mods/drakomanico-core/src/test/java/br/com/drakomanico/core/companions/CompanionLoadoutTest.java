package br.com.drakomanico.core.companions;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CompanionLoadoutTest {
    @Test void selectedIdsSurviveCompressedDiskRoundtrip(@org.junit.jupiter.api.io.TempDir java.nio.file.Path directory)throws Exception{
        var owner=UUID.randomUUID();var character=UUID.randomUUID();var pet=UUID.randomUUID();var mount=UUID.randomUUID();var store=new CompanionSelectionStore();store.put(new CompanionLoadout(owner,character,pet,mount));
        var file=directory.resolve("loadout.dat").toFile();net.minecraft.nbt.NbtIo.writeCompressed(store.save(new CompoundTag()),file);
        var restored=CompanionSelectionStore.load(net.minecraft.nbt.NbtIo.readCompressed(file));assertEquals(new CompanionLoadout(owner,character,pet,mount),restored.find(owner,character));assertNull(restored.find(owner,UUID.randomUUID()).pet());
    }
    private CompanionEntry entry(String type,boolean dead,boolean lost){return new CompanionEntry(UUID.randomUUID(),type,"Luna",false,dead,lost,13,20);}
    @Test void onlyOneSelectionPerCategoryAndNoImplicitSummon(){
        var row=new CompanionLoadout(UUID.randomUUID(),UUID.randomUUID(),null,null);var wolf=entry("minecraft:wolf",false,false);var cat=entry("minecraft:cat",false,false);var horse=entry("swem:swem_horse",false,false);
        row=row.select(wolf).select(horse).select(cat);assertEquals(cat.id(),row.pet());assertEquals(horse.id(),row.mount());assertFalse(cat.summoned());assertEquals(horse.id(),row.clear(true).mount());assertNull(row.clear(true).pet());
    }
    @Test void unknownDeadLostAndInvalidHealthCannotEquip(){
        var row=new CompanionLoadout(UUID.randomUUID(),UUID.randomUUID(),null,null);
        for(var e:List.of(entry("other:creature",false,false),entry("minecraft:wolf",true,false),entry("minecraft:wolf",false,true)))assertThrows(IllegalArgumentException.class,()->row.select(e));
        assertThrows(IllegalArgumentException.class,()->new CompanionEntry(UUID.randomUUID(),"minecraft:wolf","bad",false,false,false,Float.NaN,20));
    }
    @Test void lostOrDeadSelectionIsRetainedUntilActuallyRemoved(){
        var pet=entry("minecraft:wolf",false,false);var mount=entry("minecraft:horse",false,false);var row=new CompanionLoadout(UUID.randomUUID(),UUID.randomUUID(),null,null).select(pet).select(mount);
        assertEquals(row,row.reconcile(Set.of(pet.id(),mount.id())));assertNull(row.reconcile(Set.of(mount.id())).pet());assertEquals(mount.id(),row.reconcile(Set.of(mount.id())).mount());
    }
    @Test void selectionPersistsAndIsIsolatedByOwnerAndCharacter(){
        var owner=UUID.randomUUID();var a=UUID.randomUUID();var b=UUID.randomUUID();var store=new CompanionSelectionStore();var wolf=entry("minecraft:wolf",false,false);
        store.put(new CompanionLoadout(owner,a,wolf.id(),null));var restored=CompanionSelectionStore.load(store.save(new CompoundTag()));
        assertEquals(wolf.id(),restored.find(owner,a).pet());assertNull(restored.find(owner,b).pet());assertThrows(IllegalArgumentException.class,()->restored.find(UUID.randomUUID(),a));
    }
    @Test void futureAndCorruptStorageArePreservedWithoutReset(){
        var future=new CompoundTag();future.putInt("schema",7);future.putString("future","preserve");var protectedStore=CompanionSelectionStore.load(future);assertThrows(IllegalStateException.class,()->protectedStore.find(UUID.randomUUID(),UUID.randomUUID()));assertEquals(future,protectedStore.save(new CompoundTag()));
        var store=new CompanionSelectionStore();store.put(new CompanionLoadout(UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),null));var bad=store.save(new CompoundTag());bad.getList("loadouts",10).getCompound(0).putString("mount","malformed");var blocked=CompanionSelectionStore.load(bad);assertThrows(IllegalStateException.class,()->blocked.find(UUID.randomUUID(),UUID.randomUUID()));assertEquals(bad,blocked.save(new CompoundTag()));
    }
    @Test void duplicateCharacterAndSameLogicalCreatureCannotBeDuplicated(){
        UUID owner=UUID.randomUUID(),character=UUID.randomUUID(),pet=UUID.randomUUID();assertThrows(IllegalArgumentException.class,()->new CompanionLoadout(owner,character,pet,pet));
        var store=new CompanionSelectionStore();store.put(new CompanionLoadout(owner,character,pet,null));var bad=store.save(new CompoundTag());var list=bad.getList("loadouts",10);list.add(list.getCompound(0).copy());var blocked=CompanionSelectionStore.load(bad);assertThrows(IllegalStateException.class,()->blocked.find(owner,character));assertEquals(bad,blocked.save(new CompoundTag()));
    }
}
