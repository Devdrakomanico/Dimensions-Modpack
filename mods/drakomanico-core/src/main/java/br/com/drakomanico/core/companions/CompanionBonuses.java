package br.com.drakomanico.core.companions;
import br.com.drakomanico.core.*;
import br.com.drakomanico.core.profile.ProfileStore;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Transient stable-UUID modifiers. Server-only; polling reconciles native changes with no public event. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class CompanionBonuses {
    public record Status(String pet,String mount){}
    public static final UUID PET_ID=UUID.fromString("5196864d-dfa0-4685-8d02-bc7ec7001971"),MOUNT_ID=UUID.fromString("9a5e040a-1b37-44a1-b4b6-2e06d66947ba");
    private CompanionBonuses(){}
    private static void modifier(ServerPlayer p,Attribute attribute,UUID id,double value,AttributeModifier.Operation op){
        var a=p.getAttribute(attribute);if(a==null)return;var old=a.getModifier(id);
        if(old!=null&&old.getAmount()==value&&old.getOperation()==op)return;
        if(old!=null)a.removeModifier(id);
        if(value!=0)a.addTransientModifier(new AttributeModifier(id,"Drakomanico companion",value,op));
    }
    public static void clear(ServerPlayer p){for(var a:List.of(Attributes.ATTACK_DAMAGE,Attributes.LUCK,Attributes.ATTACK_SPEED))modifier(p,a,PET_ID,0,AttributeModifier.Operation.ADDITION);modifier(p,Attributes.MOVEMENT_SPEED,MOUNT_ID,0,AttributeModifier.Operation.MULTIPLY_BASE);}
    public static Status apply(ServerPlayer p,CompanionLoadout loadout,PetVaultRoster.Roster roster){
        if(!p.server.isSameThread())throw new IllegalStateException("Bônus exigem a thread do servidor");
        var pet=roster.entries().stream().filter(e->e.id().equals(loadout.pet())).findFirst().orElse(null);
        var mount=roster.entries().stream().filter(e->e.id().equals(loadout.mount())).findFirst().orElse(null);
        boolean enabled=CoreConfig.COMPANION_BONUSES.get()&&p.isAlive()&&!p.isSpectator();
        String a=reason(p,pet,CompanionRules.Kind.PET,enabled),b=reason(p,mount,CompanionRules.Kind.MOUNT,enabled);
        boolean luck=pet!=null&&(pet.type().equals("minecraft:cat")||pet.type().equals("minecraft:allay")),haste=pet!=null&&pet.type().equals("minecraft:parrot");
        var target=luck?Attributes.LUCK:haste?Attributes.ATTACK_SPEED:Attributes.ATTACK_DAMAGE;
        var operation=haste?AttributeModifier.Operation.MULTIPLY_BASE:AttributeModifier.Operation.ADDITION;
        double damage=a.isEmpty()?(luck?1:haste?.02:CoreConfig.COMPANION_PET_DAMAGE.get())*(1+pet.rank()*.1):0,speed=b.isEmpty()?CoreConfig.COMPANION_MOUNT_SPEED.get()*(1+mount.rank()*.1):0;
        for(var attribute:List.of(Attributes.ATTACK_DAMAGE,Attributes.LUCK,Attributes.ATTACK_SPEED))modifier(p,attribute,PET_ID,attribute==target?damage:0,attribute==target?operation:AttributeModifier.Operation.ADDITION);
        modifier(p,Attributes.MOVEMENT_SPEED,MOUNT_ID,speed,AttributeModifier.Operation.MULTIPLY_BASE);
        return new Status(a.isEmpty()?(damage==0?"Bônus configurado em zero":String.format(Locale.ROOT,haste?"Ativo: +%.1f%% vel. ataque":luck?"Ativo: +%.2f sorte":"Ativo: +%.2f dano base",haste?damage*100:damage)):a,b.isEmpty()?(speed==0?"Bônus configurado em zero":String.format(Locale.ROOT,"Ativo: +%.1f%% movimento",speed*100)):b);
    }
    private static String reason(ServerPlayer p,CompanionEntry e,CompanionRules.Kind kind,boolean enabled){
        String initial=CompanionBonusRules.blocked(e,kind,enabled,true);
        if(!initial.isEmpty())return initial;
        return CompanionBonusRules.blocked(e,kind,enabled,!e.summoned()||PetVaultRoster.activeAlive(p,e.id()));
    }
    public static void refresh(ServerPlayer p){
        try{
            var profile=ProfileStore.get(p.server).getOrCreate(p.getUUID(),p.getGameProfile().getName());
            var row=CompanionSelectionStore.get(p.server).find(p.getUUID(),profile.id());
            if(row.pet()==null&&row.mount()==null){clear(p);return;}
            CompanionService.operate(p,0,null);
        }catch(RuntimeException error){clear(p);if(p.tickCount%200==0)DrakomanicoCore.LOGGER.warn("DRAKO companion bonuses suspended: {}",error.getMessage());}
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase==TickEvent.Phase.END&&e.player instanceof ServerPlayer p&&p.tickCount%20==0)refresh(p);}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)refresh(p);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)refresh(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)refresh(p);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void death(LivingDeathEvent e){
        if(e.getEntity().level().isClientSide)return;
        if(e.getEntity() instanceof ServerPlayer p)clear(p);
        else if(e.getEntity() instanceof net.minecraft.world.entity.OwnableEntity owned&&owned.getOwnerUUID()!=null){
            var p=e.getEntity().getServer().getPlayerList().getPlayer(owned.getOwnerUUID());
            if(p!=null)try{
                var profile=ProfileStore.get(p.server).getOrCreate(p.getUUID(),p.getGameProfile().getName());
                var row=CompanionSelectionStore.get(p.server).find(p.getUUID(),profile.id());
                if(PetVaultRoster.activeMatches(p,row.pet(),e.getEntity().getUUID()))for(var a:List.of(Attributes.ATTACK_DAMAGE,Attributes.LUCK,Attributes.ATTACK_SPEED))modifier(p,a,PET_ID,0,AttributeModifier.Operation.ADDITION);
                if(PetVaultRoster.activeMatches(p,row.mount(),e.getEntity().getUUID()))modifier(p,Attributes.MOVEMENT_SPEED,MOUNT_ID,0,AttributeModifier.Operation.MULTIPLY_BASE);
            }catch(RuntimeException error){clear(p);}
        }
    }
}
