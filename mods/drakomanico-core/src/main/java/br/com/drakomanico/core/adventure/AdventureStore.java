package br.com.drakomanico.core.adventure;

import java.util.*;
import java.nio.file.Files;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;

/** Persisted independently of the profile, with fail-closed decoding. */
public final class AdventureStore extends SavedData{
    public static final String KEY="drakomanico_adventures";
    final Map<UUID,ReturnPoint> homes=new HashMap<>(),returns=new HashMap<>();
    final Map<UUID,Set<UUID>> pendingRewards=new HashMap<>();
    ReturnPoint portal;
    RiftRun run;
    boolean prepared;
    private String blocked;
    private CompoundTag preserved;
    public static AdventureStore get(MinecraftServer server){
        var s=server.overworld().getDataStorage().computeIfAbsent(AdventureStore::load,()->{
            if(Files.exists(server.getWorldPath(LevelResource.ROOT).resolve("data/"+KEY+".dat")))throw new IllegalStateException("Arquivo de aventura ilegível; restaure um backup.");
            return new AdventureStore();},KEY);s.requireWritable();return s;
    }
    void requireWritable(){if(blocked!=null)throw new IllegalStateException(blocked);}
    public static AdventureStore load(CompoundTag t){var s=new AdventureStore();try{
        if(!t.contains("schema",Tag.TAG_INT)||t.getInt("schema")!=1)throw new IllegalArgumentException("Esquema de aventura desconhecido.");
        for(var key:new String[]{"homes","returns","rewards"})if(!t.contains(key,Tag.TAG_LIST))throw new IllegalArgumentException("Dados de aventura incompletos.");
        s.prepared=t.getBoolean("prepared");loadPoints(t,"homes",s.homes);loadPoints(t,"returns",s.returns);
        if(t.contains("portal",Tag.TAG_COMPOUND))s.portal=ReturnPoint.load(t.getCompound("portal"));
        if(t.contains("run",Tag.TAG_COMPOUND))s.run=RiftRun.load(t.getCompound("run"));
        for(var e:compoundList(t,"rewards")){var r=(CompoundTag)e;if(!r.hasUUID("owner"))throw new IllegalArgumentException("Dono ausente.");var claims=new LinkedHashSet<UUID>();RiftRun.readIds(r,"runs",claims,2048);if(s.pendingRewards.putIfAbsent(r.getUUID("owner"),claims)!=null)throw new IllegalArgumentException("Dono duplicado.");}
    }catch(RuntimeException ex){s.blocked="Aventura protegida: "+ex.getMessage();s.preserved=t.copy();}return s;}
    private static ListTag compoundList(CompoundTag t,String key){var l=(ListTag)t.get(key);if(!l.isEmpty()&&l.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException("Lista inválida.");return l;}
    private static void loadPoints(CompoundTag t,String key,Map<UUID,ReturnPoint> map){for(var e:compoundList(t,key)){var r=(CompoundTag)e;if(!r.hasUUID("owner")||map.putIfAbsent(r.getUUID("owner"),ReturnPoint.load(r))!=null)throw new IllegalArgumentException("Retorno inválido/duplicado.");}}
    private ListTag points(Map<UUID,ReturnPoint> map){var l=new ListTag();map.forEach((id,p)->{var t=p.save();t.putUUID("owner",id);l.add(t);});return l;}
    @Override public CompoundTag save(CompoundTag t){
        if(blocked!=null)return preserved.copy();t.putInt("schema",1);t.putBoolean("prepared",prepared);t.put("homes",points(homes));t.put("returns",points(returns));
        if(portal!=null)t.put("portal",portal.save());if(run!=null)t.put("run",run.save());
        var rewards=new ListTag();pendingRewards.forEach((owner,runs)->{var r=new CompoundTag();r.putUUID("owner",owner);r.put("runs",RiftRun.ids(runs));rewards.add(r);});t.put("rewards",rewards);return t;
    }
}
