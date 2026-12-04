package br.com.drakomanico.core.companions;

import java.lang.reflect.*;
import java.util.*;
import br.com.drakomanico.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;

/** Main-thread, exact-version public-member adapter. Native archive remains the only entity store. */
public final class PetVaultRecovery {
    private static boolean checked,ready;
    private static Field storage;
    private static Method getPets,setPets,unlocked,setUnlocked,ownerTag,vaultTag,stamp,markSummoned,reviveDelay;
    private static final Map<String,Method> access=new HashMap<>();
    private static final Map<String,TagKey<Item>> FOODS=new HashMap<>();
    private PetVaultRecovery(){}
    private static void resolve(){
        if(checked)return;checked=true;
        var mod=ModList.get().getModContainerById("pet_vault");if(mod.isEmpty()||!mod.get().getModInfo().getVersion().toString().equals("1.8.0"))return;
        try{
            // Initializes the transformed target; the marker is set only by the installed bridge.
            Class.forName("net.creativity0.petvault.logic.PetEventLogic");
            storage=Class.forName("net.creativity0.petvault.PetVaultServices").getField("STORAGE");var s=Class.forName("net.creativity0.petvault.platform.PlatformStorage");
            getPets=s.getMethod("getPets",Player.class);setPets=s.getMethod("setPets",Player.class,List.class);unlocked=s.getMethod("isReviveUnlocked",Player.class);setUnlocked=s.getMethod("setReviveUnlocked",Player.class,boolean.class);
            var interaction=Class.forName("net.creativity0.petvault.logic.PetInteractLogic");ownerTag=interaction.getMethod("ownerTag",Entity.class);vaultTag=interaction.getMethod("vaultIdTag",Entity.class);stamp=interaction.getMethod("syncCrystalTag",Entity.class,boolean.class);markSummoned=interaction.getMethod("markSummonedPetsWithCrystal",ServerPlayer.class);
            reviveDelay=Class.forName("net.creativity0.petvault.platform.PlatformConfig").getMethod("reviveMs");
            var e=Class.forName("net.creativity0.petvault.attachment.PetEntry");for(var name:List.of("vaultId","entityId","summoned","dead","lost","entityType","withRevived"))access.put(name,e.getMethod(name));access.put("withHealth",e.getMethod("withHealth",float.class));
            for(var group:List.of("meat","fish","seeds","herbivore","dragon","generic"))FOODS.put(group,TagKey.create(Registries.ITEM,new ResourceLocation(DrakomanicoCore.MOD_ID,"recovery_"+group)));
            ready=RecoveryPolicy.applied();
        }catch(ReflectiveOperationException|LinkageError error){DrakomanicoCore.LOGGER.error("DRAKO RECOVERY: adapter unavailable; no archive changes: {}",error.toString());}
    }
    public static boolean available(){resolve();return ready&&RecoveryPolicy.enabled();}
    private static void require(ServerPlayer p){if(!p.server.isSameThread())throw new IllegalStateException("Recuperação exige a thread do servidor");if(!available())throw new IllegalStateException("Recuperação por comida indisponível; dados preservados");}
    private static Object value(Object row,String name)throws ReflectiveOperationException{return access.get(name).invoke(row);}
    public static long nativeReviveMs(Object config){resolve();try{return ((Number)reviveDelay.invoke(config)).longValue();}catch(ReflectiveOperationException|RuntimeException ex){throw new IllegalStateException("Native revival settings unavailable",ex);}}
    public static void protectPlayer(ServerPlayer p){
        require(p);try{Object s=storage.get(null);if(!Boolean.TRUE.equals(unlocked.invoke(s,p)))setUnlocked.invoke(s,p,true);markSummoned.invoke(null,p);}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Não foi possível proteger os companheiros; dados preservados",error);}
    }
    public static void protectEntity(Entity entity){
        if(!(entity instanceof LivingEntity)||entity.level().isClientSide||!available())return;
        try{
            var owner=(Optional<?>)ownerTag.invoke(null,entity);var id=(Optional<?>)vaultTag.invoke(null,entity);if(owner.isEmpty()||id.isEmpty())return;
            var p=entity.getServer().getPlayerList().getPlayer((UUID)owner.get());
            if(p!=null){var rows=(List<?>)getPets.invoke(storage.get(null),p);boolean canonical=false;
                for(var row:rows)if(id.get().equals(value(row,"vaultId"))&&Boolean.TRUE.equals(value(row,"summoned"))&&((Optional<?>)value(row,"entityId")).filter(entity.getUUID()::equals).isPresent()){canonical=true;break;}
                if(!canonical)return;protectPlayer(p);
            }
            // Offline ownership is retained in native vault tags; the native mailbox processes death on login.
            stamp.invoke(null,entity,true);
        }catch(ReflectiveOperationException error){DrakomanicoCore.LOGGER.error("DRAKO RECOVERY: entity protection failed: {}",error.toString());}
    }
    public static String feed(ServerPlayer p,UUID id){
        require(p);var view=PetVaultRoster.read(p).entries().stream().filter(e->e.id().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Companheiro não pertence à sua coleção"));
        var journal=CompanionJournal.get(p.server);journal.prepare(p.getUUID(),id);var metadata=journal.find(p.getUUID(),id);
        int cost=RecoveryRules.cost(view,CoreConfig.COMPANION_RECOVERY_COST.get());var food=p.getMainHandItem();
        if(!food.is(FOODS.get(RecoveryRules.group(view.type()))))throw new IllegalArgumentException("Segure um alimento de recuperação compatível na mão principal");
        if(food.getCount()<cost)throw new IllegalArgumentException("São necessárias "+cost+" unidades na mão principal");
        try{
            Object s=storage.get(null);var previous=List.copyOf((List<?>)getPets.invoke(s,p));var next=new ArrayList<Object>(previous);int index=-1;
            for(int i=0;i<previous.size();i++)if(id.equals(value(previous.get(i),"vaultId"))){index=i;break;}
            if(index<0)throw new IllegalArgumentException("Companheiro indisponível");
            Object replacement=previous.get(index);if(view.dead())replacement=access.get("withRevived").invoke(replacement);
            replacement=access.get("withHealth").invoke(replacement,RecoveryRules.healthAfter(view,CoreConfig.COMPANION_REVIVE_PERCENT.get(),CoreConfig.COMPANION_HEAL_PERCENT.get()));next.set(index,replacement);
            int count=food.getCount();food.shrink(cost);
            try{setPets.invoke(s,p,next);p.getInventory().setChanged();p.containerMenu.broadcastChanges();}
            catch(ReflectiveOperationException|RuntimeException failure){food.setCount(count);try{setPets.invoke(s,p,previous);}catch(ReflectiveOperationException rollback){failure.addSuppressed(rollback);}throw failure;}
            if(view.kind()==CompanionRules.Kind.PET)journal.put(p.getUUID(),id,metadata.food());
            return view.dead()?"Companheiro recuperado com comida; vida parcial":"Companheiro alimentado; vida restaurada parcialmente";
        }catch(ReflectiveOperationException|RuntimeException error){throw new IllegalStateException("Não foi possível alimentar; operação revertida",error);}
    }
}
