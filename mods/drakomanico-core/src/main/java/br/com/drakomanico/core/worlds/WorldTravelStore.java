package br.com.drakomanico.core.worlds;

import br.com.drakomanico.core.adventure.ReturnPoint;
import java.nio.file.Files;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;

/** Separate ledger: never rewrites profiles, inventories or rift expedition state. */
public final class WorldTravelStore extends SavedData {
    public static final String KEY="drakomanico_world_travel";
    private final Map<UUID,ReturnPoint> returns=new LinkedHashMap<>();
    private final Set<UUID> nightmare = new HashSet<>();
    private final Set<UUID> recoveryUsed = new HashSet<>();
    private net.minecraft.core.BlockPos sanctuary;
    private CompoundTag preserved;
    public static WorldTravelStore get(MinecraftServer server){
        var store=server.overworld().getDataStorage().computeIfAbsent(WorldTravelStore::load,()->{
            if(Files.exists(server.getWorldPath(LevelResource.ROOT).resolve("data/"+KEY+".dat")))throw new IllegalStateException("Retornos ilegíveis; preserve o backup.");
            return new WorldTravelStore();
        },KEY);store.writable();return store;
    }
    private void writable(){if(preserved!=null)throw new IllegalStateException("Retornos protegidos: formato inválido ou futuro.");}
    public ReturnPoint point(UUID id){writable();return returns.get(id);}
    public void begin(UUID id,ReturnPoint point){writable();if(returns.putIfAbsent(Objects.requireNonNull(id),Objects.requireNonNull(point))!=null)throw new IllegalStateException("Retorno já pendente.");setDirty();}
    void beginNightmare(UUID id, ReturnPoint point) { begin(id, point); nightmare.add(id); }
    boolean inNightmare(UUID id) { writable(); return nightmare.contains(id); }
    boolean claimRecovery(UUID id) {
        writable();
        if (!nightmare.contains(id) || !recoveryUsed.add(id)) return false;
        setDirty();
        return true;
    }
    net.minecraft.core.BlockPos sanctuary() { writable(); return sanctuary; }
    void setSanctuary(net.minecraft.core.BlockPos pos) { writable(); sanctuary = pos.immutable(); setDirty(); }
    public void finish(UUID id){writable();returns.remove(id);nightmare.remove(id);recoveryUsed.remove(id);setDirty();}
    public static WorldTravelStore load(CompoundTag root){
        var s=new WorldTravelStore();
        try{
            if(!root.contains("schema",Tag.TAG_INT)||root.getInt("schema")!=1||!root.contains("returns",Tag.TAG_LIST))throw new IllegalArgumentException();
            var list=(ListTag)root.get("returns");if(list.size()>10000||(!list.isEmpty()&&list.getElementType()!=Tag.TAG_COMPOUND))throw new IllegalArgumentException();
            for(var row:list){var t=(CompoundTag)row;if(!t.hasUUID("owner")||s.returns.putIfAbsent(t.getUUID("owner"),ReturnPoint.load(t))!=null)throw new IllegalArgumentException();
                UUID id=t.getUUID("owner");if(t.getBoolean("nightmare"))s.nightmare.add(id);if(t.getBoolean("nightmareRecoveryUsed"))s.recoveryUsed.add(id);}
            if(root.contains("nightmareSanctuary",Tag.TAG_LONG))s.sanctuary=net.minecraft.core.BlockPos.of(root.getLong("nightmareSanctuary"));
        }catch(RuntimeException e){s.returns.clear();s.nightmare.clear();s.recoveryUsed.clear();s.preserved=root.copy();}
        return s;
    }
    @Override public CompoundTag save(CompoundTag root){
        if(preserved!=null)return preserved.copy();root.putInt("schema",1);var list=new ListTag();
        returns.forEach((id,point)->{var row=point.save();row.putUUID("owner",id);
            if(nightmare.contains(id))row.putBoolean("nightmare",true);
            if(recoveryUsed.contains(id))row.putBoolean("nightmareRecoveryUsed",true);
            list.add(row);});root.put("returns",list);
        if(sanctuary!=null)root.putLong("nightmareSanctuary",sanctuary.asLong());
        return root;
    }
}
