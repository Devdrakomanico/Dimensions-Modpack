package br.com.drakomanico.core.inventory;

import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Optional public API adapter. Equip requests cannot teach or grant a skill. */
public final class CombatEquipment {
    public record Option(int slot,String label,boolean equipped,boolean cooling){}
    public record Result(boolean accepted,String message,int cooldown){}
    private static final Map<String,Method> METHODS=new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<UUID,Long> REQUESTS=new HashMap<>();
    private CombatEquipment(){}
    public static Object invoke(Object target,String name,Object...args)throws ReflectiveOperationException{
        Class<?> c=target instanceof Class<?> cl?cl:target.getClass();String key=c.getName()+name+Arrays.toString(Arrays.stream(args).map(a->a==null?Object.class:a.getClass()).toArray());
        Method m=METHODS.get(key);if(m==null){outer:for(Method candidate:c.getMethods())if(candidate.getName().equals(name)&&candidate.getParameterCount()==args.length){
            Class<?>[] p=candidate.getParameterTypes();for(int i=0;i<p.length;i++){Class<?> t=p[i]==int.class?Integer.class:p[i]==boolean.class?Boolean.class:p[i];if(args[i]!=null&&!t.isInstance(args[i]))continue outer;}m=candidate;break;
        }if(m==null)throw new NoSuchMethodException(key);METHODS.put(key,m);}return m.invoke(target instanceof Class<?>?null:target,args);
    }
    private static Object patch(Player p)throws ReflectiveOperationException{
        // Enumerating all EpicFightCapabilities methods resolves LocalPlayer on a dedicated server.
        // The public Forge capability gives the same attached patch without loading client signatures.
        var key=(net.minecraftforge.common.capabilities.Capability<?>)Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities").getField("CAPABILITY_ENTITY").get(null);
        return p.getCapability(key).orElse(null);
    }
    private static Object capability(Player p)throws ReflectiveOperationException{Object patch=patch(p);return patch==null?null:invoke(patch,"getSkillCapability");}
    private static Object skill(String id)throws ReflectiveOperationException{return invoke(Class.forName("yesman.epicfight.api.data.reloader.SkillManager"),"getSkill",id);}
    public static List<Object> learned(Player p){try{Object c=capability(p);if(c==null)return List.of();return ((Stream<?>)invoke(c,"listAcquiredSkills")).filter(Objects::nonNull).map(s->(Object)s).toList();}catch(ReflectiveOperationException|LinkageError|RuntimeException e){return List.of();}}
    public static List<Option> options(Player p,String id){
        try{Object c=capability(p),s=skill(id);if(c==null||s==null||!(boolean)invoke(c,"hasLearned",s))return List.of();
            var result=new ArrayList<Option>();for(Object container:(Set<?>)invoke(c,"getSkillContainersFor",invoke(s,"getCategory"))){
                int slot=((Number)invoke(container,"getSlotId")).intValue();Object equipped=invoke(container,"getSkill");
                String name=equipped==null?"vazio":Component.translatable((String)invoke(equipped,"getTranslationKey")).getString();
                result.add(new Option(slot,"Espaço "+(slot+1)+" · "+name,s==equipped,(boolean)invoke(container,"onReplaceCooldown")));
            }result.sort(Comparator.comparingInt(Option::slot));return List.copyOf(result);
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){return List.of();}
    }
    public static Result equip(ServerPlayer p,String id,int slot){
        long tick=p.serverLevel().getGameTime();Long previous=REQUESTS.put(p.getUUID(),tick);
        if(previous!=null&&tick-previous<5)return new Result(false,"Aguarde antes de trocar a técnica",0);
        if(!p.isAlive()||p.isSpectator()||net.minecraft.resources.ResourceLocation.tryParse(id)==null)return new Result(false,"Troca indisponível",0);
        try{
            Object c=capability(p),s=skill(id);if(c==null||s==null||!(boolean)invoke(c,"hasLearned",s))return new Result(false,"Esta técnica ainda não foi aprendida",0);
            Object container=null;for(Object candidate:(Set<?>)invoke(c,"getSkillContainersFor",invoke(s,"getCategory")))if(((Number)invoke(candidate,"getSlotId")).intValue()==slot){container=candidate;break;}
            if(container==null)return new Result(false,"A técnica não pertence a este espaço",0);
            if((boolean)invoke(container,"onReplaceCooldown"))return new Result(false,"A troca de técnica está em recarga",0);
            if(!(boolean)invoke(container,"setSkill",s))return new Result(false,"O Epic Fight recusou esta troca",0);
            Object rule=Class.forName("yesman.epicfight.world.gamerule.EpicFightGameRules").getField("SKILL_REPLACE_COOLDOWN").get(null);
            int cooldown=((Number)invoke(rule,"getRuleValue",p.level())).intValue();invoke(container,"setReplaceCooldown",cooldown);
            Object packet=invoke(container,"createSyncPacketToRemotePlayer");invoke(Class.forName("yesman.epicfight.network.EpicFightNetworkManager"),"sendToAllPlayerTrackingThisEntity",packet,p,new Object[0]);
            return new Result(true,"Técnica equipada",cooldown);
        }catch(ReflectiveOperationException|LinkageError|RuntimeException e){DrakomanicoCore.LOGGER.warn("DRAKO Hub equip refused: {}",e.toString());return new Result(false,"Não foi possível sincronizar a técnica",0);}
    }
    public static void applyAcknowledged(Player p,String id,int slot,int cooldown){
        try{Object c=capability(p),s=skill(id);if(c==null||s==null)return;Object container=invoke(c,"getSkillContainerFor",slot);if(container!=null){invoke(container,"setSkill",s);invoke(container,"setReplaceCooldown",cooldown);}}
        catch(ReflectiveOperationException|LinkageError|RuntimeException e){DrakomanicoCore.LOGGER.warn("DRAKO Hub equip client sync unavailable: {}",e.toString());}
    }
    public static void forget(UUID id){REQUESTS.remove(id);}
    public static void clear(){REQUESTS.clear();}
}
