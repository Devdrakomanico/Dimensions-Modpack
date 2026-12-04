package br.com.drakomanico.core;

import br.com.drakomanico.core.profile.CharacterProfile;
import br.com.drakomanico.core.profile.ProfileStore;
import br.com.drakomanico.core.rpg.ProgressionRules;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class CorePersistenceTest {
    @Test void levelThresholdsAndCap() {
        var rules = new ProgressionRules(100, 50, 100);
        assertEquals(1, rules.levelFor(99));
        assertEquals(2, rules.levelFor(100));
        assertEquals(2, rules.levelFor(249));
        assertEquals(3, rules.levelFor(250));
        assertEquals(100, rules.levelFor(CharacterProfile.MAX_XP));
        assertThrows(IllegalArgumentException.class, () -> rules.levelFor(-1));
    }

    @Test void ownerIsolationAndRoundTrip() {
        UUID owner = UUID.randomUUID(), other = UUID.randomUUID();
        var store = new ProfileStore();
        UUID character = store.getOrCreate(owner, "Drako").id();
        store.getOrCreate(other, "Convidado");
        store.grant(owner, 250);
        store.rename(owner, "Drako Carmesim");
        assertTrue(store.isDirty());
        var restored = ProfileStore.load(store.save(new CompoundTag()));
        var profile = restored.getOrCreate(owner, "NomeDaContaMudou");
        assertEquals(character, profile.id());
        assertEquals("Drako Carmesim", profile.name());
        assertEquals(250, profile.xp());
        assertEquals(0, restored.getOrCreate(other, "Convidado").xp());
        assertFalse(restored.isDirty());
        assertNotEquals(owner, character);
    }

    @Test void rejectedGrantDoesNotMutateStore() {
        UUID owner = UUID.randomUUID();
        var store = new ProfileStore();
        store.getOrCreate(owner, "Drako");
        CompoundTag before = store.save(new CompoundTag());
        assertThrows(IllegalArgumentException.class, () -> store.grant(owner, -1));
        assertThrows(IllegalArgumentException.class, () -> store.grant(owner, CharacterProfile.MAX_GRANT + 1));
        assertEquals(before, store.save(new CompoundTag()));
        var capped = new CharacterProfile(UUID.randomUUID(), owner, "Drako", CharacterProfile.MAX_XP);
        assertThrows(IllegalArgumentException.class, () -> capped.grant(1));
    }

    @Test void futureSchemaIsPreservedAndNeverSilentlyReset() {
        CompoundTag future = new CompoundTag();
        future.putInt("schema", 999);
        future.putString("future_data", "must survive");
        var store = ProfileStore.load(future);
        assertTrue(store.isBlocked());
        assertFalse(store.isDirty());
        assertThrows(IllegalStateException.class, () -> store.getOrCreate(UUID.randomUUID(), "Drako"));
        assertEquals(future, store.save(new CompoundTag()));
    }

    @Test void malformedAndDuplicateProfilesAreNotDropped() {
        var valid = new ProfileStore();
        valid.getOrCreate(UUID.randomUUID(), "Drako");
        CompoundTag root = valid.save(new CompoundTag());
        ListTag entries = root.getList("profiles", 10);
        entries.add(entries.getCompound(0).copy());
        var duplicate = ProfileStore.load(root);
        assertTrue(duplicate.isBlocked());
        assertEquals(root, duplicate.save(new CompoundTag()));
        entries.getCompound(0).remove("xp");
        var malformed = ProfileStore.load(root);
        assertTrue(malformed.isBlocked());
        assertEquals(root, malformed.save(new CompoundTag()));
    }

    @Test void invalidNamesCannotEnterProfile() {
        UUID owner = UUID.randomUUID();
        for (String name : new String[]{" ", "a\nb", "a\u202Eb", "§cDrako", "x".repeat(25)})
            assertThrows(IllegalArgumentException.class, () -> CharacterProfile.create(owner, name));
        assertEquals("Crônicas", CharacterProfile.create(owner, " Crônicas ").name());
    }
}
