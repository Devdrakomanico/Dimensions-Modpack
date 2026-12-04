package br.com.drakomanico.core.companions;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import br.com.drakomanico.core.DrakomanicoCore;

/** Version-pinned read adapter. No setter, entity NBT read or capture/revival operation. */
public final class PetVaultRoster {
    public record Roster(List<CompanionEntry> entries,int capacity,boolean reviveUnlocked){}
    private static boolean checked,ready;private static String problem="Pet Vault ausente";
    private static Field storage,config;
    private static Method getPets,maxPets,revive,reviveEnabled,nativeOwner;
    private static final Map<String,Method> access=new HashMap<>();
    private static void resolve(){
        if(checked)return;checked=true;
        var mod=ModList.get().getModContainerById("pet_vault");if(mod.isEmpty())return;
        if(!mod.get().getModInfo().getVersion().toString().equals("1.8.0")){problem="Pet Vault requer revisão do adaptador";return;}
        try{
            var services=Class.forName("net.creativity0.petvault.PetVaultServices");storage=services.getField("STORAGE");config=services.getField("CONFIG");
            var platform=Class.forName("net.creativity0.petvault.platform.PlatformStorage");getPets=platform.getMethod("getPets",Player.class);revive=platform.getMethod("isReviveUnlocked",Player.class);
            nativeOwner=Class.forName("net.creativity0.petvault.logic.PetInteractLogic").getMethod("ownerTag",net.minecraft.world.entity.Entity.class);
            var settings=Class.forName("net.creativity0.petvault.platform.PlatformConfig");maxPets=settings.getMethod("maxPets");reviveEnabled=settings.getMethod("enableSoulCrystal");
            var entry=Class.forName("net.creativity0.petvault.attachment.PetEntry");for(var name:List.of("vaultId","entityId","entityType","displayName","summoned","dead","lost","storedHealth","maxHealth"))access.put(name,entry.getMethod(name));
            ready=true;
        }catch(ReflectiveOperationException|LinkageError error){disable(error);}
    }
    private static void disable(Throwable error){ready=false;problem="Coleção indisponível; dados preservados";DrakomanicoCore.LOGGER.warn("DRAKO COMPANIONS: roster adapter disabled: {}",error.toString());}
    private static Object value(Object row,String name)throws ReflectiveOperationException{return access.get(name).invoke(row);}
    public static boolean activeMatches(ServerPlayer p,UUID logical,UUID entity){
        if(logical==null)return false;
        if(!p.server.isSameThread())throw new IllegalStateException("Consulte na thread do servidor");
        resolve();if(!ready)return false;
        try{for(var row:(List<?>)getPets.invoke(storage.get(null),p))if(logical.equals(value(row,"vaultId")))return ((Optional<?>)value(row,"entityId")).filter(entity::equals).isPresent();return false;}
        catch(ReflectiveOperationException|RuntimeException error){throw new IllegalStateException("Criatura ativa indisponível",error);}
    }
    public static boolean activeAlive(ServerPlayer p,UUID id){
        if(!p.server.isSameThread())throw new IllegalStateException("Consulte na thread do servidor");
        resolve();if(!ready)return false;
        try{
            for(var row:(List<?>)getPets.invoke(storage.get(null),p))if(id.equals(value(row,"vaultId"))){
                var entityId=(Optional<?>)value(row,"entityId");if(entityId.isEmpty())return false;
                for(var level:p.server.getAllLevels()){
                    var entity=level.getEntity((UUID)entityId.get());
                    if(entity instanceof net.minecraft.world.entity.LivingEntity living){
                        boolean owned=entity instanceof net.minecraft.world.entity.OwnableEntity own?p.getUUID().equals(own.getOwnerUUID()):((Optional<?>)nativeOwner.invoke(null,entity)).filter(p.getUUID()::equals).isPresent();
                        return owned&&living.isAlive()&&living.getHealth()>0;
                    }
                }return false;
            }return false;
        }catch(ReflectiveOperationException|RuntimeException error){throw new IllegalStateException("Criatura ativa indisponível",error);}
    }
    public static Roster read(ServerPlayer player){
        if(!player.server.isSameThread())throw new IllegalStateException("Consulte companheiros na thread do servidor");
        resolve();if(!ready)throw new IllegalStateException(problem);
        try{
            var source=(List<?>)getPets.invoke(storage.get(null),player);
            if(source==null||source.size()>1024)throw new IllegalStateException("Limite de coleção excedido; dados preservados");
            var entries=new ArrayList<CompanionEntry>();var unique=new HashSet<UUID>();
            for(var row:source){var meta=CompanionJournal.get(player.server).find(player.getUUID(),(UUID)value(row,"vaultId"));var e=new CompanionEntry((UUID)value(row,"vaultId"),value(row,"entityType").toString(),(String)value(row,"displayName"),(boolean)value(row,"summoned"),(boolean)value(row,"dead"),(boolean)value(row,"lost"),((Number)value(row,"storedHealth")).floatValue(),((Number)value(row,"maxHealth")).floatValue(),meta.hunger(),meta.xp(),meta.rank(),meta.favorite(),(UUID)((Optional<?>)value(row,"entityId")).orElse(null));
                if(!unique.add(e.id()))throw new IllegalStateException("Identidade duplicada; coleção protegida");entries.add(e);}
            int capacity=((Number)maxPets.invoke(config.get(null))).intValue();if(capacity<1||capacity>1024)throw new IllegalStateException("Capacidade inválida");
            boolean unlocked=Boolean.TRUE.equals(reviveEnabled.invoke(config.get(null)))&&Boolean.TRUE.equals(revive.invoke(storage.get(null),player));
            return new Roster(List.copyOf(entries),capacity,unlocked);
        }catch(ReflectiveOperationException|LinkageError|RuntimeException error){disable(error);throw new IllegalStateException(problem,error);}
    }
}

