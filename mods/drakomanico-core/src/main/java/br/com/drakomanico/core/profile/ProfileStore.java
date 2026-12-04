package br.com.drakomanico.core.profile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Files;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

/** One prototype character per account, shared by dimensions of this save only. */
public final class ProfileStore extends SavedData {
    public static final String KEY = "drakomanico_core_profiles";
    public static final int SCHEMA = 3;
    private final Map<UUID, CharacterProfile> profiles = new HashMap<>();
    private final Map<UUID,java.util.Set<UUID>> adventureClaims = new HashMap<>();
    private String blockedReason;
    private CompoundTag preserved;

    public static ProfileStore get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(ProfileStore::load, () -> {
            // DimensionDataStorage can fall back to the supplier when NBT decoding fails.
            // Do not replace an existing unreadable file with a newly empty store.
            if (Files.exists(server.getWorldPath(LevelResource.ROOT).resolve("data/" + KEY + ".dat"))) {
                return blocked(null, "O arquivo de personagens existe, mas não pôde ser carregado. Preserve-o e restaure um backup.");
            }
            return new ProfileStore();
        }, KEY);
    }

    public static ProfileStore load(CompoundTag root) {
        try {
            if (!root.contains("schema", Tag.TAG_INT) || root.getInt("schema")<1 || root.getInt("schema")>SCHEMA)
                return blocked(root, "Esquema de personagens desconhecido; atualização/migração necessária.");
            if (!root.contains("profiles", Tag.TAG_LIST)) throw new IllegalArgumentException("Lista ausente.");
            ListTag list = (ListTag) root.get("profiles");
            if (!list.isEmpty() && list.getElementType() != Tag.TAG_COMPOUND)
                throw new IllegalArgumentException("Tipo de lista inválido.");
            ProfileStore store = new ProfileStore();
            HashSet<UUID> characterIds = new HashSet<>();
            for (Tag entry : list) {
                CompoundTag tag = (CompoundTag) entry;
                if (!tag.hasUUID("id") || !tag.hasUUID("owner") || !tag.contains("name", Tag.TAG_STRING)
                        || !tag.contains("xp", Tag.TAG_LONG)) throw new IllegalArgumentException("Perfil incompleto.");
                CharacterProfile profile;
                if(root.getInt("schema")==1) profile=new CharacterProfile(tag.getUUID("id"),tag.getUUID("owner"),tag.getString("name"),tag.getLong("xp"));
                else {
                    for(String key:new String[]{"vitality","strength","dexterity","spirit"})
                        if(!tag.contains(key,Tag.TAG_INT)) throw new IllegalArgumentException("Atributos incompletos.");
                    if(!tag.contains("specialization",Tag.TAG_STRING)) throw new IllegalArgumentException("Caminho ausente.");
                    profile=new CharacterProfile(tag.getUUID("id"),tag.getUUID("owner"),tag.getString("name"),tag.getLong("xp"),tag.getInt("vitality"),tag.getInt("strength"),tag.getInt("dexterity"),tag.getInt("spirit"),br.com.drakomanico.core.rpg.Specialization.valueOf(tag.getString("specialization")));
                }
                if (store.profiles.putIfAbsent(profile.ownerId(), profile) != null || !characterIds.add(profile.id()))
                    throw new IllegalArgumentException("Identidade duplicada.");
            }
            if(root.getInt("schema")==SCHEMA){
                if(!root.contains("adventureClaims",Tag.TAG_LIST))throw new IllegalArgumentException("Registro de recompensas ausente.");
                var claims=(ListTag)root.get("adventureClaims");
                if(!claims.isEmpty()&&claims.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Registro de recompensas inválido.");
                for(var e:claims){var c=(CompoundTag)e;if(!c.hasUUID("owner")||!c.hasUUID("run")||!store.profiles.containsKey(c.getUUID("owner")))throw new IllegalArgumentException("Recompensa sem dono válido.");
                    var owned=store.adventureClaims.computeIfAbsent(c.getUUID("owner"),k->new HashSet<>());
                    if(owned.size()>=2048||!owned.add(c.getUUID("run")))throw new IllegalArgumentException("Registro de recompensa duplicado/excedido.");
                }
            }else store.setDirty();
            return store;
        } catch (RuntimeException error) {
            return blocked(root, "Dados inválidos de personagens: " + error.getMessage());
        }
    }

    private static ProfileStore blocked(CompoundTag original, String reason) {
        ProfileStore store = new ProfileStore();
        store.blockedReason = reason;
        store.preserved = original == null ? null : original.copy();
        return store;
    }

    public boolean isBlocked() { return blockedReason != null; }
    public boolean contains(UUID owner){requireWritable();return profiles.containsKey(owner);}

    private void requireWritable() {
        if (isBlocked()) throw new IllegalStateException(blockedReason);
    }

    public CharacterProfile getOrCreate(UUID owner, String initialName) {
        requireWritable();
        CharacterProfile profile = profiles.get(owner);
        if (profile == null) {
            profile = CharacterProfile.create(owner, initialName);
            profiles.put(owner, profile);
            setDirty();
        }
        return profile;
    }

    public CharacterProfile rename(UUID owner, String name) {
        requireWritable();
        CharacterProfile profile = requireProfile(owner).renamed(name);
        profiles.put(owner, profile);
        setDirty();
        return profile;
    }

    public CharacterProfile grant(UUID owner, long amount) {
        requireWritable();
        CharacterProfile profile = requireProfile(owner).grant(amount);
        profiles.put(owner, profile);
        setDirty();
        return profile;
    }
    /** XP and idempotency key share the same SavedData file and save operation. */
    public boolean claimAdventureReward(UUID owner,UUID run,long amount){
        requireWritable();java.util.Objects.requireNonNull(run);var profile=requireProfile(owner);
        var claims=adventureClaims.computeIfAbsent(owner,k->new HashSet<>());
        if(claims.contains(run))return false;
        if(claims.size()>=2048)throw new IllegalStateException("Limite de histórico de recompensas atingido; preserve os dados.");
        if(amount<1||amount>CharacterProfile.MAX_GRANT)throw new IllegalArgumentException("Recompensa fora do limite.");
        long available=CharacterProfile.MAX_XP-profile.xp();
        var updated=available==0?profile:profile.grant(Math.min(amount,available));profiles.put(owner,updated);claims.add(run);setDirty();return true;
    }
    public CharacterProfile allocate(UUID owner,int stat,int level,int pointsPerLevel){
        requireWritable();var profile=requireProfile(owner).allocate(stat,level,pointsPerLevel);profiles.put(owner,profile);setDirty();return profile;
    }
    public CharacterProfile specialize(UUID owner,br.com.drakomanico.core.rpg.Specialization path){
        requireWritable();var profile=requireProfile(owner).specialize(path);profiles.put(owner,profile);setDirty();return profile;
    }
    public void resetBuild(UUID owner){requireWritable();profiles.put(owner,requireProfile(owner).resetBuild());setDirty();}

    private CharacterProfile requireProfile(UUID owner) {
        CharacterProfile profile = profiles.get(owner);
        if (profile == null) throw new IllegalArgumentException("Personagem não inicializado.");
        return profile;
    }

    @Override public CompoundTag save(CompoundTag root) {
        if (isBlocked()) {
            if (preserved == null) throw new IllegalStateException("Arquivo ilegível: sobrescrita recusada.");
            return preserved.copy();
        }
        root.putInt("schema", SCHEMA);
        ListTag list = new ListTag();
        profiles.values().stream().sorted(java.util.Comparator.comparing(p -> p.ownerId().toString())).forEach(profile -> {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("id", profile.id());
            tag.putUUID("owner", profile.ownerId());
            tag.putString("name", profile.name());
            tag.putLong("xp", profile.xp());
            tag.putInt("vitality",profile.vitality());tag.putInt("strength",profile.strength());
            tag.putInt("dexterity",profile.dexterity());tag.putInt("spirit",profile.spirit());
            tag.putString("specialization",profile.specialization().name());
            list.add(tag);
        });
        root.put("profiles", list);
        var claims=new ListTag();adventureClaims.forEach((owner,runs)->runs.forEach(run->{var c=new CompoundTag();c.putUUID("owner",owner);c.putUUID("run",run);claims.add(c);}));root.put("adventureClaims",claims);
        return root;
    }
}
