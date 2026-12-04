package br.com.drakomanico.core;

import br.com.drakomanico.core.profile.*;
import br.com.drakomanico.core.rpg.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class RpgSystem {
    private RpgSystem(){}
    private record Pending(LivingEntity victim,ServerPlayer killer,LivingDeathEvent deathEvent){}
    private static final Map<UUID,Pending> pending=new HashMap<>();
    private static final Map<UUID,RpgNetwork.Snapshot> sent=new HashMap<>();
    private static final Map<UUID,Long> actions=new HashMap<>();
    private static final String REWARDED="drakomanico_core_rewarded";
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void death(LivingDeathEvent e){
        if(e.getEntity().level().isClientSide || !CoreConfig.AUTO_XP.get() || !(e.getEntity() instanceof Enemy)
            || !(e.getEntity() instanceof Mob mob) || mob.isNoAi() || !(e.getSource().getEntity() instanceof ServerPlayer killer)
            || killer.isCreative() || killer.isSpectator() || e.getEntity().getPersistentData().getBoolean(REWARDED))return;
        if(pending.size()<4096)pending.putIfAbsent(e.getEntity().getUUID(),new Pending(e.getEntity(),killer,e));
    }
    @SubscribeEvent public static void serverTick(TickEvent.ServerTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        var rewards=new ArrayList<>(pending.values());pending.clear();
        for(var entry:rewards){var target=entry.victim();var player=entry.killer();
            // Death may be cancelled by a later mod handler: only confirm after the event finished.
            if(entry.deathEvent().isCanceled()||!target.isDeadOrDying()||target.getHealth()>0||target.getPersistentData().getBoolean(REWARDED)||player.hasDisconnected())continue;
            try{
                var store=ProfileStore.get(player.server);var profile=store.getOrCreate(player.getUUID(),player.getGameProfile().getName());
                long amount=RewardRules.reward(target.getMaxHealth(),CoreConfig.XP_PER_HEALTH.get(),CoreConfig.MAX_KILL_XP.get(),profile.xp());
                if(amount<1)continue;
                target.getPersistentData().putBoolean(REWARDED,true);
                int old=CoreConfig.rules().levelFor(profile.xp());var updated=store.grant(player.getUUID(),amount);
                int level=CoreConfig.rules().levelFor(updated.xp());
                player.displayClientMessage(Component.literal("+"+amount+" XP"+(level>old?"  •  NÍVEL "+level:"")),true);
                refresh(player,true);
            }catch(RuntimeException ex){DrakomanicoCore.LOGGER.warn("DRAKO RPG reward refused: {}",ex.getMessage());}
        }
    }
    @SubscribeEvent public static void playerTick(TickEvent.PlayerTickEvent e){if(e.phase==TickEvent.Phase.END && e.player instanceof ServerPlayer p && p.tickCount%10==0)refresh(p,false);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){sent.remove(e.getEntity().getUUID());actions.remove(e.getEntity().getUUID());br.com.drakomanico.core.inventory.CombatEquipment.forget(e.getEntity().getUUID());}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)refresh(p,true);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)refresh(p,true);}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){pending.clear();sent.clear();actions.clear();br.com.drakomanico.core.inventory.CombatEquipment.clear();}
    public static void action(ServerPlayer player,RpgNetwork.Action action){
        long now=player.serverLevel().getGameTime();Long previous=actions.get(player.getUUID());
        if(previous!=null && now-previous<3)return;actions.put(player.getUUID(),now);
        if(action.kind()==2&&action.choice()==1){br.com.drakomanico.core.gear.GearRegistration.open(player);return;}
        if(action.kind()==2&&action.choice()==0){br.com.drakomanico.core.inventory.InventoryRegistration.open(player);return;}
        try{
            var store=ProfileStore.get(player.server);var profile=store.getOrCreate(player.getUUID(),player.getGameProfile().getName());
            if(action.kind()==0)store.allocate(player.getUUID(),action.choice(),CoreConfig.rules().levelFor(profile.xp()),CoreConfig.POINTS.get());
            else if(action.kind()==1 && action.choice()>0 && action.choice()<Specialization.values().length)store.specialize(player.getUUID(),Specialization.values()[action.choice()]);
            else return;
            refresh(player,true);
        }catch(IllegalArgumentException|IllegalStateException ex){player.displayClientMessage(Component.literal(ex.getMessage()),true);}
    }
    public static void refresh(ServerPlayer player,boolean force){
        try{
            var profile=ProfileStore.get(player.server).getOrCreate(player.getUUID(),player.getGameProfile().getName());
            var snapshot=RpgNetwork.Snapshot.of(profile);
            if(force||!snapshot.equals(sent.get(player.getUUID()))||player.tickCount%100==0){
                apply(player,profile);RpgNetwork.send(player,snapshot);sent.put(player.getUUID(),snapshot);
            }
        }catch(RuntimeException ex){if(player.tickCount%200==0)DrakomanicoCore.LOGGER.warn("DRAKO RPG sync blocked: {}",ex.getMessage());}
    }
    private static void bonus(ServerPlayer player,Attribute attribute,String key,double amount,AttributeModifier.Operation operation){
        if(attribute==null)return;var instance=player.getAttribute(attribute);if(instance==null)return;
        UUID id=UUID.nameUUIDFromBytes((DrakomanicoCore.MOD_ID+":"+key).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        var existing=instance.getModifier(id);
        if(existing!=null && existing.getAmount()==amount && existing.getOperation()==operation)return;
        if(existing!=null)instance.removeModifier(id);
        if(amount!=0)instance.addTransientModifier(new AttributeModifier(id,"Drakomanico "+key,amount,operation));
    }
    private static void apply(ServerPlayer player,CharacterProfile profile){
        bonus(player,Attributes.MAX_HEALTH,"vitality",profile.vitality()*2+(profile.specialization()==Specialization.VANGUARD?4:0),AttributeModifier.Operation.ADDITION);
        bonus(player,Attributes.ATTACK_DAMAGE,"strength",profile.strength()*0.25,AttributeModifier.Operation.ADDITION);
        bonus(player,Attributes.ATTACK_SPEED,"dexterity_attack",profile.dexterity()*0.01,AttributeModifier.Operation.MULTIPLY_BASE);
        bonus(player,Attributes.MOVEMENT_SPEED,"dexterity_move",profile.dexterity()*0.002+(profile.specialization()==Specialization.WANDERER?0.03:0),AttributeModifier.Operation.MULTIPLY_BASE);
        bonus(player,ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("irons_spellbooks","max_mana")),"spirit",profile.spirit()*5+(profile.specialization()==Specialization.ARCANIST?20:0),AttributeModifier.Operation.ADDITION);
        if(player.getHealth()>player.getMaxHealth())player.setHealth(player.getMaxHealth());
    }
}

