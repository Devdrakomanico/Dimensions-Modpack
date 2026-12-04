package br.com.drakomanico.core.atlas;

import java.util.*;
import java.nio.file.Files;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.resources.ResourceLocation;

/** Separate from personal markers and RPG profiles; deduplication by dimension/type/start chunk. */
public final class DiscoveryStore extends SavedData {
    public static final String KEY="drakomanico_discoveries";
    public record Site(String structure,String dimension,int chunkX,int chunkZ,int x,int y,int z) {
        public Site {if(structure==null||dimension==null||structure.length()>128||dimension.length()>128||ResourceLocation.tryParse(structure)==null||ResourceLocation.tryParse(dimension)==null||Math.abs((long)chunkX)>1875000||Math.abs((long)chunkZ)>1875000)throw new IllegalArgumentException("Local inválido");new AtlasPoint(new UUID(0,0),dimension,x,y,z,"Local",3);}
        public UUID id(){return UUID.nameUUIDFromBytes((dimension+"|"+structure+"|"+chunkX+"|"+chunkZ).getBytes(java.nio.charset.StandardCharsets.UTF_8));}
        public AtlasPoint point(){String path=structure.substring(structure.indexOf(':')+1).replace('_',' ').replace('/',' ');String title=path.substring(0,1).toUpperCase(Locale.ROOT)+path.substring(1);if(title.length()>48)title=title.substring(0,48);return new AtlasPoint(id(),dimension,x,y,z,title,3);}
    }
    private final Map<UUID,LinkedHashMap<UUID,Site>> owners=new HashMap<>();private CompoundTag preserved;
    public static DiscoveryStore get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(DiscoveryStore::load,()->{if(Files.exists(server.getWorldPath(LevelResource.ROOT).resolve("data/"+KEY+".dat")))throw new IllegalStateException("Descobertas ilegíveis; restaure backup");return new DiscoveryStore();},KEY);}
    private void writable(){if(preserved!=null)throw new IllegalStateException("Descobertas protegidas: dados inválidos");}
    public List<Site> sites(UUID owner){writable();return List.copyOf(owners.getOrDefault(owner,new LinkedHashMap<>()).values());}
    public boolean discover(UUID owner,Site site,int limit){writable();if(limit<1||limit>256)throw new IllegalArgumentException("Limite inválido");var points=owners.computeIfAbsent(owner,id->new LinkedHashMap<>());if(points.containsKey(site.id())||points.size()>=limit)return false;points.put(site.id(),site);setDirty();return true;}
    public static DiscoveryStore load(CompoundTag root){var store=new DiscoveryStore();try{if(!root.contains("schema",Tag.TAG_INT)||root.getInt("schema")!=1||!root.contains("owners",Tag.TAG_LIST))throw new IllegalArgumentException();var list=root.getList("owners",Tag.TAG_COMPOUND);if(list.size()!=((ListTag)root.get("owners")).size())throw new IllegalArgumentException();for(var e:list){var t=(CompoundTag)e;UUID owner=t.getUUID("owner");if(store.owners.containsKey(owner)||!t.contains("sites",Tag.TAG_LIST))throw new IllegalArgumentException();var sites=t.getList("sites",Tag.TAG_COMPOUND);if(sites.size()>256||sites.size()!=((ListTag)t.get("sites")).size())throw new IllegalArgumentException();var rows=new LinkedHashMap<UUID,Site>();for(var s:sites){var p=(CompoundTag)s;for(var key:List.of("chunkX","chunkZ","x","y","z"))if(!p.contains(key,Tag.TAG_INT))throw new IllegalArgumentException();var site=new Site(p.getString("structure"),p.getString("dimension"),p.getInt("chunkX"),p.getInt("chunkZ"),p.getInt("x"),p.getInt("y"),p.getInt("z"));if(rows.putIfAbsent(site.id(),site)!=null)throw new IllegalArgumentException();}store.owners.put(owner,rows);}}catch(RuntimeException ex){store.owners.clear();store.preserved=root.copy();}return store;}
    @Override public CompoundTag save(CompoundTag root){if(preserved!=null)return preserved.copy();root.putInt("schema",1);var list=new ListTag();owners.forEach((id,sites)->{var owner=new CompoundTag();owner.putUUID("owner",id);var rows=new ListTag();for(var site:sites.values()){var t=new CompoundTag();t.putString("structure",site.structure);t.putString("dimension",site.dimension);t.putInt("chunkX",site.chunkX);t.putInt("chunkZ",site.chunkZ);t.putInt("x",site.x);t.putInt("y",site.y);t.putInt("z",site.z);rows.add(t);}owner.put("sites",rows);list.add(owner);});root.put("owners",list);return root;}
}
