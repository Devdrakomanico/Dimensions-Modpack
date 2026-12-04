package br.com.drakomanico.core.atlas;

import java.util.*;
import java.nio.file.Files;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;

/** Personal markers, per save and UUID. Unknown/corrupt data is kept intact. */
public final class AtlasStore extends SavedData {
    public static final String KEY="drakomanico_atlas";
    public static final int LIMIT=64;
    private final Map<UUID,List<AtlasPoint>> owners=new HashMap<>();
    private CompoundTag preserved;
    public static AtlasStore get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(AtlasStore::load,()->{if(Files.exists(server.getWorldPath(LevelResource.ROOT).resolve("data/"+KEY+".dat")))throw new IllegalStateException("Atlas ilegível; restaure um backup");return new AtlasStore();},KEY);}
    private void writable(){if(preserved!=null)throw new IllegalStateException("Atlas protegido: esquema ou dados inválidos");}
    public List<AtlasPoint> points(UUID owner){writable();return List.copyOf(owners.getOrDefault(owner,List.of()));}
    public void add(UUID owner,AtlasPoint point){writable();var list=owners.computeIfAbsent(owner,k->new ArrayList<>());if(list.size()>=LIMIT)throw new IllegalStateException("Limite de 64 marcadores pessoais");if(point.kind()!=0||list.stream().anyMatch(p->p.id().equals(point.id())))throw new IllegalArgumentException("Marcador inválido");list.add(point);setDirty();}
    public void remove(UUID owner,UUID point){writable();var list=owners.get(owner);if(list!=null&&list.removeIf(p->p.id().equals(point)))setDirty();}
    public static AtlasStore load(CompoundTag tag){var store=new AtlasStore();try{
        if(!tag.contains("schema",Tag.TAG_INT)||tag.getInt("schema")!=1||!tag.contains("owners",Tag.TAG_LIST))throw new IllegalArgumentException();
        var list=tag.getList("owners",Tag.TAG_COMPOUND);if(((ListTag)tag.get("owners")).size()!=list.size())throw new IllegalArgumentException();
        for(var entry:list){var t=(CompoundTag)entry;UUID owner=t.getUUID("owner");if(store.owners.containsKey(owner)||!t.contains("points",Tag.TAG_LIST))throw new IllegalArgumentException();var points=t.getList("points",Tag.TAG_COMPOUND);if(points.size()>LIMIT||((ListTag)t.get("points")).size()!=points.size())throw new IllegalArgumentException();
            var loaded=new ArrayList<AtlasPoint>();var ids=new HashSet<UUID>();for(var e:points){var p=(CompoundTag)e;for(var key:List.of("x","y","z"))if(!p.contains(key,Tag.TAG_INT))throw new IllegalArgumentException();var point=new AtlasPoint(p.getUUID("id"),p.getString("dimension"),p.getInt("x"),p.getInt("y"),p.getInt("z"),p.getString("name"),0);if(!ids.add(point.id()))throw new IllegalArgumentException();loaded.add(point);}store.owners.put(owner,loaded);
        }
    }catch(RuntimeException ex){store.owners.clear();store.preserved=tag.copy();}return store;}
    @Override public CompoundTag save(CompoundTag tag){if(preserved!=null)return preserved.copy();tag.putInt("schema",1);var all=new ListTag();owners.forEach((owner,points)->{var t=new CompoundTag();t.putUUID("owner",owner);var list=new ListTag();for(var p:points){var e=new CompoundTag();e.putUUID("id",p.id());e.putString("dimension",p.dimension());e.putInt("x",p.x());e.putInt("y",p.y());e.putInt("z",p.z());e.putString("name",p.name());list.add(e);}t.put("points",list);all.add(t);});tag.put("owners",all);return tag;}
}
