package br.com.drakomanico.core.companions;
import java.util.*;
import java.nio.file.Files;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
/** Supplemental metadata only. The native vault remains the sole creature archive. */
public final class CompanionJournal extends SavedData {
    public static final String KEY="drakomanico_companion_journal";
    public record Entry(int hunger,int hungerTicks,int xp,int travelTicks,int rank,boolean favorite){
        public Entry{if(hunger<0||hunger>100||hungerTicks<0||hungerTicks>=1200||xp<0||xp>2000||travelTicks<0||travelTicks>=1200||rank<0||rank>2)throw new IllegalArgumentException("Progresso inválido");}
        public static Entry initial(){return new Entry(100,0,0,0,0,false);}
        public int level(){return 1+xp/100;}
        public Entry favoriteToggle(){return new Entry(hunger,hungerTicks,xp,travelTicks,rank,!favorite);}
        public Entry food(){return new Entry(Math.min(100,hunger+25),hungerTicks,xp,travelTicks,rank,favorite);}
        public Entry evolve(){if(rank>=2||level()<5*(rank+1))throw new IllegalArgumentException("Requer vínculo nível "+(5*(rank+1)));return new Entry(hunger,hungerTicks,xp,travelTicks,rank+1,favorite);}
        public Entry advance(boolean pet,boolean moving,int ticks){
            if(ticks<0||ticks>1200)throw new IllegalArgumentException("Intervalo inválido");
            int ht=pet?hungerTicks+ticks:hungerTicks,tt=travelTicks+(moving?ticks:0);
            return new Entry(pet?Math.max(0,hunger-ht/1200):hunger,ht%1200,Math.min(2000,xp+tt/1200*5),tt%1200,rank,favorite);
        }
    }
    private record Key(UUID owner,UUID creature){}
    private final Map<Key,Entry> rows=new HashMap<>();private CompoundTag preserved;private boolean blocked;
    public static CompanionJournal get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(CompanionJournal::load,()->{var s=new CompanionJournal();s.blocked=Files.exists(server.getWorldPath(LevelResource.ROOT).resolve("data/"+KEY+".dat"));return s;},KEY);}
    public Entry find(UUID owner,UUID creature){if(blocked)throw new IllegalStateException("Diário de companheiros protegido; preserve backup");return rows.getOrDefault(new Key(owner,creature),Entry.initial());}
    public void prepare(UUID owner,UUID creature){find(owner,creature);if(!rows.containsKey(new Key(owner,creature))&&rows.size()>=16384)throw new IllegalStateException("Limite do diário atingido");}
    public void put(UUID owner,UUID creature,Entry value){var old=find(owner,creature);if(old.equals(value))return;var key=new Key(owner,creature);if(!rows.containsKey(key)&&rows.size()>=16384)throw new IllegalStateException("Limite do diário atingido");rows.put(key,value);setDirty();}
    public static CompanionJournal load(CompoundTag root){
        var s=new CompanionJournal();try{
            if(root.getInt("schema")!=1||!root.contains("entries",Tag.TAG_LIST))throw new IllegalArgumentException();
            var list=root.getList("entries",Tag.TAG_COMPOUND);if(list.size()>16384)throw new IllegalArgumentException();
            if(((ListTag)root.get("entries")).size()!=list.size())throw new IllegalArgumentException();
            for(var item:list){var t=(CompoundTag)item;if(!t.hasUUID("owner")||!t.hasUUID("creature"))throw new IllegalArgumentException();
                for(var n:List.of("hunger","hungerTicks","xp","travelTicks","rank"))if(!t.contains(n,Tag.TAG_INT))throw new IllegalArgumentException();
                var key=new Key(t.getUUID("owner"),t.getUUID("creature"));var e=new Entry(t.getInt("hunger"),t.getInt("hungerTicks"),t.getInt("xp"),t.getInt("travelTicks"),t.getInt("rank"),t.getBoolean("favorite"));if(s.rows.putIfAbsent(key,e)!=null)throw new IllegalArgumentException();
            }
        }catch(RuntimeException error){s.blocked=true;s.preserved=root.copy();}return s;
    }
    @Override public CompoundTag save(CompoundTag root){if(blocked){if(preserved!=null)return preserved.copy();throw new IllegalStateException("Diário ilegível");}root.putInt("schema",1);var list=new ListTag();rows.forEach((k,e)->{var t=new CompoundTag();t.putUUID("owner",k.owner());t.putUUID("creature",k.creature());t.putInt("hunger",e.hunger());t.putInt("hungerTicks",e.hungerTicks());t.putInt("xp",e.xp());t.putInt("travelTicks",e.travelTicks());t.putInt("rank",e.rank());t.putBoolean("favorite",e.favorite());list.add(t);});root.put("entries",list);return root;}
}
