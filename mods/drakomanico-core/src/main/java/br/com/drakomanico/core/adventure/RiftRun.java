package br.com.drakomanico.core.adventure;

import java.util.*;
import net.minecraft.nbt.*;

/** Server-owned, single cooperative expedition. No player can select its phase or reward. */
public final class RiftRun{
    public enum Phase{WAVE,BOSS,COMPLETE,FAILED}
    public final UUID id;
    Phase phase=Phase.WAVE;
    final Set<UUID> members=new LinkedHashSet<>(),withdrawn=new HashSet<>(),enemies=new LinkedHashSet<>();
    boolean armed;
    int elapsedSeconds,idleSeconds;
    public RiftRun(UUID id){this.id=Objects.requireNonNull(id);}
    public boolean active(){return phase==Phase.WAVE||phase==Phase.BOSS;}
    public boolean eligible(UUID owner){return members.contains(owner)&&!withdrawn.contains(owner);}
    public boolean join(UUID owner){
        if(!active())throw new IllegalStateException("Expedição encerrada.");
        if(withdrawn.contains(owner))throw new IllegalStateException("Você já abandonou esta expedição.");
        if(members.contains(owner))return false;
        if(members.size()>=8)throw new IllegalStateException("Expedição cheia (8 participantes).");
        return members.add(owner);
    }
    void arm(Collection<UUID> ids){
        if(!active()||armed||!enemies.isEmpty()||ids.isEmpty()||new HashSet<>(ids).size()!=ids.size())throw new IllegalStateException("Onda inválida.");
        enemies.addAll(ids);armed=true;
    }
    boolean death(UUID enemy){return active()&&armed&&enemies.remove(enemy);}
    boolean advance(){
        if(!active()||!armed||!enemies.isEmpty())return false;
        phase=phase==Phase.WAVE?Phase.BOSS:Phase.COMPLETE;armed=false;return true;
    }
    void fail(){if(active())phase=Phase.FAILED;}
    CompoundTag save(){var t=new CompoundTag();t.putUUID("id",id);t.putString("phase",phase.name());t.putBoolean("armed",armed);t.putInt("elapsed",elapsedSeconds);t.putInt("idle",idleSeconds);
        t.put("members",ids(members));t.put("withdrawn",ids(withdrawn));t.put("enemies",ids(enemies));return t;}
    static RiftRun load(CompoundTag t){
        if(!t.hasUUID("id")||!t.contains("phase",Tag.TAG_STRING)||!t.contains("armed",Tag.TAG_BYTE)||!t.contains("elapsed",Tag.TAG_INT)||!t.contains("idle",Tag.TAG_INT))throw new IllegalArgumentException("Expedição incompleta.");
        var r=new RiftRun(t.getUUID("id"));r.phase=Phase.valueOf(t.getString("phase"));r.armed=t.getBoolean("armed");r.elapsedSeconds=t.getInt("elapsed");r.idleSeconds=t.getInt("idle");
        readIds(t,"members",r.members,8);readIds(t,"withdrawn",r.withdrawn,8);readIds(t,"enemies",r.enemies,16);
        if(!r.members.containsAll(r.withdrawn)||r.members.isEmpty()||r.elapsedSeconds<0||r.idleSeconds<0||(!r.armed&&!r.enemies.isEmpty())||(!r.active()&&!r.enemies.isEmpty()))throw new IllegalArgumentException("Estado de expedição inválido.");return r;
    }
    static ListTag ids(Collection<UUID> ids){var list=new ListTag();ids.forEach(id->{var t=new CompoundTag();t.putUUID("id",id);list.add(t);});return list;}
    static void readIds(CompoundTag root,String key,Set<UUID> target,int max){
        if(!root.contains(key,Tag.TAG_LIST))throw new IllegalArgumentException("Lista ausente: "+key);
        var raw=(ListTag)root.get(key);if(raw.size()>max||(!raw.isEmpty()&&raw.getElementType()!=Tag.TAG_COMPOUND))throw new IllegalArgumentException("Lista inválida: "+key);
        for(var e:raw){var t=(CompoundTag)e;if(!t.hasUUID("id")||!target.add(t.getUUID("id")))throw new IllegalArgumentException("UUID inválido/duplicado.");}
    }
}
