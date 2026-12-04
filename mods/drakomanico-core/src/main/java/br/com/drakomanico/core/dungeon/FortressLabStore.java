package br.com.drakomanico.core.dungeon;

import java.nio.file.Files;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;

/** One laboratory expedition; no new XP ledger, entity archive or automatic reset. */
public final class FortressLabStore extends SavedData {
    public static final String KEY="drakomanico_fortress_lab";
    private UUID run;
    private boolean completed,blocked;
    private CompoundTag preserved;
    private final Map<UUID,UUID> members=new LinkedHashMap<>();
    private final Set<UUID> withdrawn=new HashSet<>();
    private FortressRules.Plan plan=FortressRules.plan(FortressRules.Mode.NORMAL,45);
    private boolean legacy=true;
    private final Map<UUID,String> enemies=new HashMap<>();
    private final int[] kills=new int[3];
    public FortressRules.Plan plan(){writable();return plan;}
    public boolean legacy(){writable();return legacy;}
    private static int role(String role){return switch(role){case "c"->0;case "r"->1;case "boss"->2;default->throw new IllegalArgumentException("Encontro inválido");};}
    public String roleOf(UUID id){writable();return enemies.get(id);}
    public int kills(String role){writable();return kills[role(role)];}
    public void arm(UUID id,String role){writable();run();if(completed||legacy)throw new IllegalStateException("Encontro indisponível");int at=role(role),goal=at==0?plan.chains():at==1?plan.runes():1;long alive=enemies.values().stream().filter(role::equals).count();if(enemies.containsKey(id)||alive+kills[at]>=goal)throw new IllegalStateException("Encontro já registrado/completo");enemies.put(id,role);setDirty();}
    public boolean defeated(UUID id){writable();if(completed)return false;String role=enemies.remove(id);if(role==null)return false;kills[role(role)]++;setDirty();return true;}
    public boolean encountersDone(){writable();return kills[0]==plan.chains()&&kills[1]==plan.runes()&&kills[2]==1&&enemies.isEmpty();}
    public UUID start(Map<UUID,UUID> roster,FortressRules.Plan selected){if(started())throw new IllegalStateException("Dificuldade já congelada");var checked=FortressRules.load(selected.save());UUID id=start(roster);plan=checked;legacy=false;setDirty();return id;}

    public static FortressLabStore get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FortressLabStore::load,()->{
            var s=new FortressLabStore();
            s.blocked=Files.exists(server.getWorldPath(LevelResource.ROOT).resolve("data/"+KEY+".dat"));
            return s;
        },KEY);
    }
    public void writable(){if(blocked)throw new IllegalStateException("Expedição protegida; preserve os dados e o backup.");}
    public boolean started(){writable();return run!=null;}
    public boolean completed(){writable();return completed;}
    public UUID run(){writable();if(run==null)throw new IllegalStateException("Expedição não iniciada.");return run;}
    public Map<UUID,UUID> members(){writable();return Map.copyOf(members);}
    public UUID character(UUID owner){writable();return members.get(owner);}
    public boolean participating(UUID owner){writable();return run!=null&&!completed&&members.containsKey(owner)&&!withdrawn.contains(owner);}
    public UUID start(Map<UUID,UUID> roster) {
        writable();
        if(run!=null){if(completed)throw new IllegalStateException("Laboratório já concluído; utilize outra cópia para repetir.");return run;}
        if(roster.isEmpty()||roster.size()>4||roster.entrySet().stream().anyMatch(e->e.getKey()==null||e.getValue()==null)||new HashSet<>(roster.values()).size()!=roster.size())
            throw new IllegalArgumentException("Reúna de um a quatro personagens distintos em sobrevivência ou aventura.");
        members.putAll(roster);run=UUID.randomUUID();setDirty();return run;
    }
    public boolean finish(){writable();run();if(completed)return false;if(!legacy&&!encountersDone())throw new IllegalStateException("Inimigos da expedição ainda pendentes");completed=true;setDirty();return true;}
    public void withdraw(UUID owner){writable();if(!completed&&members.containsKey(owner)&&withdrawn.add(owner))setDirty();}
    public boolean eligible(UUID owner,UUID character){writable();return owner!=null&&character!=null&&completed&&Objects.equals(members.get(owner),character)&&!withdrawn.contains(owner);}
    public static FortressLabStore load(CompoundTag root){
        var s=new FortressLabStore();
        try {
            if(!root.contains("schema",Tag.TAG_INT)||(root.getInt("schema")!=1&&root.getInt("schema")!=2)||!root.contains("started",Tag.TAG_BYTE))throw new IllegalArgumentException();
            if(!root.getBoolean("started")) {
                if(root.contains("run")||root.contains("members")||root.contains("completed"))throw new IllegalArgumentException();
                return s;
            }
            if(!root.hasUUID("run")||!root.contains("completed",Tag.TAG_BYTE)||!root.contains("members",Tag.TAG_LIST))throw new IllegalArgumentException();
            s.run=root.getUUID("run");s.completed=root.getBoolean("completed");
            var list=(ListTag)root.get("members");
            if(list.size()<1||list.size()>4||list.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException();
            var characters=new HashSet<UUID>();
            for(var item:list){var t=(CompoundTag)item;
                if(!t.hasUUID("owner")||!t.hasUUID("character")||!t.contains("withdrawn",Tag.TAG_BYTE))throw new IllegalArgumentException();
                var owner=t.getUUID("owner");var character=t.getUUID("character");
                if(s.members.putIfAbsent(owner,character)!=null||!characters.add(character))throw new IllegalArgumentException();
                if(t.getBoolean("withdrawn"))s.withdrawn.add(owner);
            }
            if(root.getInt("schema")==2){if(!root.contains("plan",Tag.TAG_COMPOUND)||!root.contains("legacy",Tag.TAG_BYTE)||!root.contains("enemies",Tag.TAG_LIST))throw new IllegalArgumentException();s.plan=FortressRules.load(root.getCompound("plan"));s.legacy=root.getBoolean("legacy");for(int i=0;i<3;i++){String key="kills"+i;if(!root.contains(key,Tag.TAG_INT))throw new IllegalArgumentException();s.kills[i]=root.getInt(key);int max=i==0?s.plan.chains():i==1?s.plan.runes():1;if(s.kills[i]<0||s.kills[i]>max)throw new IllegalArgumentException();}var raw=(ListTag)root.get("enemies");if(!raw.isEmpty()&&raw.getElementType()!=Tag.TAG_COMPOUND)throw new IllegalArgumentException();var alive=root.getList("enemies",Tag.TAG_COMPOUND);if(alive.size()>10)throw new IllegalArgumentException();for(var entry:alive){var e=(CompoundTag)entry;String role=e.getString("role");role(role);if(!e.hasUUID("id")||s.enemies.putIfAbsent(e.getUUID("id"),role)!=null)throw new IllegalArgumentException();}for(String r:List.of("c","r","boss")){int max=r.equals("c")?s.plan.chains():r.equals("r")?s.plan.runes():1;if(s.enemies.values().stream().filter(r::equals).count()+s.kills(r)>max)throw new IllegalArgumentException();}if(s.completed&&!s.legacy&&!s.encountersDone())throw new IllegalArgumentException();}
        } catch(RuntimeException error){s.blocked=true;s.preserved=root.copy();}
        return s;
    }
    @Override public CompoundTag save(CompoundTag root){
        if(blocked){if(preserved!=null)return preserved.copy();throw new IllegalStateException("Recusada sobrescrita de expedição ilegível.");}
        root.putInt("schema",2);root.putBoolean("started",run!=null);
        if(run!=null){root.putUUID("run",run);root.putBoolean("completed",completed);var list=new ListTag();
            members.forEach((owner,character)->{var t=new CompoundTag();t.putUUID("owner",owner);t.putUUID("character",character);t.putBoolean("withdrawn",withdrawn.contains(owner));list.add(t);});root.put("members",list);
            root.put("plan",plan.save());root.putBoolean("legacy",legacy);for(int i=0;i<3;i++)root.putInt("kills"+i,kills[i]);var alive=new ListTag();enemies.forEach((id,role)->{var e=new CompoundTag();e.putUUID("id",id);e.putString("role",role);alive.add(e);});root.put("enemies",alive);
        }
        return root;
    }
}
