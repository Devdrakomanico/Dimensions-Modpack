package br.com.drakomanico.core.companions;
import java.nio.file.Files;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;

/** Only the two selected logical IDs, isolated by character/save; Pet Vault remains the archive. */
public final class CompanionSelectionStore extends SavedData {
    public static final String KEY="drakomanico_companion_loadouts";
    public static final int MAX_RECORDS=4096;
    private final Map<UUID,CompanionLoadout> rows=new HashMap<>();
    private CompoundTag preserved;private String blocked;
    public static CompanionSelectionStore get(MinecraftServer server){
        return server.overworld().getDataStorage().computeIfAbsent(CompanionSelectionStore::load,()->{
            if(Files.exists(server.getWorldPath(LevelResource.ROOT).resolve("data/"+KEY+".dat")))return blocked(null,"Arquivo de vínculos ilegível; preserve o backup");
            return new CompanionSelectionStore();
        },KEY);
    }
    private static CompanionSelectionStore blocked(CompoundTag root,String message){var s=new CompanionSelectionStore();s.preserved=root==null?null:root.copy();s.blocked=message;return s;}
    public static CompanionSelectionStore load(CompoundTag root){
        try{
            if(!root.contains("schema",Tag.TAG_INT)||root.getInt("schema")!=1)return blocked(root,"Esquema de vínculos desconhecido");
            if(!root.contains("loadouts",Tag.TAG_LIST))throw new IllegalArgumentException("Lista ausente");
            var list=(ListTag)root.get("loadouts");
            if(list.size()>MAX_RECORDS||(!list.isEmpty()&&list.getElementType()!=Tag.TAG_COMPOUND))throw new IllegalArgumentException("Lista inválida");
            var store=new CompanionSelectionStore();
            for(var value:list){var tag=(CompoundTag)value;
                if(!tag.hasUUID("owner")||!tag.hasUUID("character")||(tag.contains("pet")&&!tag.hasUUID("pet"))||(tag.contains("mount")&&!tag.hasUUID("mount")))throw new IllegalArgumentException("Identidade inválida");
                var row=new CompanionLoadout(tag.getUUID("owner"),tag.getUUID("character"),tag.hasUUID("pet")?tag.getUUID("pet"):null,tag.hasUUID("mount")?tag.getUUID("mount"):null);
                if(store.rows.putIfAbsent(row.character(),row)!=null)throw new IllegalArgumentException("Personagem duplicado");
            }return store;
        }catch(RuntimeException error){return blocked(root,"Dados de vínculos inválidos; preserve o backup");}
    }
    private void writable(){if(blocked!=null)throw new IllegalStateException(blocked);}
    public CompanionLoadout find(UUID owner,UUID character){
        writable();var row=rows.get(character);
        if(row!=null&&!row.owner().equals(owner))throw new IllegalArgumentException("Vínculo pertence a outra conta");
        return row==null?new CompanionLoadout(owner,character,null,null):row;
    }
    public void put(CompanionLoadout row){
        var previous=find(row.owner(),row.character());if(previous.equals(row))return;
        if(row.pet()==null&&row.mount()==null)rows.remove(row.character());
        else {if(!rows.containsKey(row.character())&&rows.size()>=MAX_RECORDS)throw new IllegalStateException("Limite de personagens com vínculos atingido");rows.put(row.character(),row);}
        setDirty();
    }
    @Override public CompoundTag save(CompoundTag root){
        if(blocked!=null){if(preserved!=null)return preserved.copy();throw new IllegalStateException(blocked);}
        root.putInt("schema",1);var list=new ListTag();
        rows.values().stream().sorted(Comparator.comparing(r->r.character().toString())).forEach(row->{var tag=new CompoundTag();tag.putUUID("owner",row.owner());tag.putUUID("character",row.character());if(row.pet()!=null)tag.putUUID("pet",row.pet());if(row.mount()!=null)tag.putUUID("mount",row.mount());list.add(tag);});
        root.put("loadouts",list);return root;
    }
}
