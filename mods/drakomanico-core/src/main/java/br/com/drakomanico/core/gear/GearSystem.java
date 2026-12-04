package br.com.drakomanico.core.gear;
import br.com.drakomanico.core.*;
import br.com.drakomanico.core.profile.ProfileStore;
import java.util.*;
import java.nio.charset.StandardCharsets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.*;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Server-owned progression; attribute events append to native modifiers, never replace them. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class GearSystem {
    private record Pending(LivingDeathEvent event,ServerPlayer killer){}
    private record Hit(LivingDamageEvent event,ServerPlayer player,String rune){}
    private static final List<Hit> hits=new ArrayList<>();
    private static final Map<UUID,Pending> pending=new HashMap<>();private static final Map<UUID,Long> runeTicks=new HashMap<>();
    public static boolean initialize(ItemStack s,int tier,int affix){if(!GearRules.eligible(s))return false;if(GearData.read(s).isPresent())return false;GearData.write(s,new GearData(0,tier,affix,"none"));return true;}
    private static boolean touch(ItemStack s,ServerPlayer p,boolean loot){if(!GearRules.eligible(s))return false;try{if(GearData.read(s).isPresent())return false;int level=CoreConfig.rules().levelFor(ProfileStore.get(p.server).getOrCreate(p.getUUID(),p.getGameProfile().getName()).xp());return initialize(s,loot?GearRules.lootTier(p.getRandom().nextInt(10000),level):0,p.getRandom().nextInt(4));}catch(IllegalArgumentException|IllegalStateException error){return false; /* Preserve invalid/future item data. */}}
    @SubscribeEvent public static void equip(LivingEquipmentChangeEvent e){if(e.getEntity() instanceof ServerPlayer p)touch(e.getTo(),p,false);}
    @SubscribeEvent public static void crafted(PlayerEvent.ItemCraftedEvent e){if(e.getEntity() instanceof ServerPlayer p)touch(e.getCrafting(),p,false);}
    @SubscribeEvent public static void pickup(EntityItemPickupEvent e){if(e.getEntity() instanceof ServerPlayer p)touch(e.getItem().getItem(),p,false);}
    private static ServerPlayer killer(LivingEntity mob,net.minecraft.world.damagesource.DamageSource source){return source.getEntity() instanceof ServerPlayer p?p:mob.getKillCredit() instanceof ServerPlayer p?p:null;}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){var p=killer(e.getEntity(),e.getSource());if(p!=null)for(var item:e.getDrops())touch(item.getItem(),p,true);}
    @SubscribeEvent public static void chest(PlayerContainerEvent.Open e){if(e.getEntity() instanceof ServerPlayer p&&(e.getContainer() instanceof net.minecraft.world.inventory.ChestMenu||e.getContainer() instanceof net.minecraft.world.inventory.ShulkerBoxMenu||e.getContainer() instanceof net.minecraft.world.inventory.HopperMenu))for(var slot:e.getContainer().slots)if(slot.container!=p.getInventory()&&touch(slot.getItem(),p,true))slot.setChanged();}
    private static UUID uuid(EquipmentSlot slot,String key){return UUID.nameUUIDFromBytes(("drakomanico_core:gear:"+slot.getName()+":"+key).getBytes(StandardCharsets.UTF_8));}
    private static void add(ItemAttributeModifierEvent e,Attribute attribute,String key,double amount,AttributeModifier.Operation op){if(amount!=0)e.addModifier(attribute,new AttributeModifier(uuid(e.getSlotType(),key),"Drakomanico gear "+key,amount,op));}
    @SubscribeEvent public static void attributes(ItemAttributeModifierEvent e){
        var s=e.getItemStack();var d=GearData.safe(s).orElse(null);if(d==null||!GearRules.eligible(s))return;boolean armor=GearRules.armor(s);
        if(armor?e.getSlotType()!=((ArmorItem)s.getItem()).getEquipmentSlot():e.getSlotType()!=EquipmentSlot.MAINHAND)return;
        if(armor)add(e,Attributes.ARMOR,"power",GearRules.armorBonus(d),AttributeModifier.Operation.ADDITION);else if(!GearRules.ranged(s))add(e,Attributes.ATTACK_DAMAGE,"power",GearRules.power(d),AttributeModifier.Operation.ADDITION);
        switch(d.affix()){
            case 0->add(e,armor?Attributes.MAX_HEALTH:Attributes.ATTACK_SPEED,"affix",d.tier()*(armor?.5:.01),armor?AttributeModifier.Operation.ADDITION:AttributeModifier.Operation.MULTIPLY_BASE);
            case 1->add(e,Attributes.LUCK,"affix",d.tier()*.25,AttributeModifier.Operation.ADDITION);
            case 2->add(e,armor?Attributes.MOVEMENT_SPEED:Attributes.KNOCKBACK_RESISTANCE,"affix",d.tier()*(armor?.002:.005),armor?AttributeModifier.Operation.MULTIPLY_BASE:AttributeModifier.Operation.ADDITION);
            default->add(e,armor?Attributes.ARMOR_TOUGHNESS:Attributes.ARMOR,"affix",d.tier()*.1,AttributeModifier.Operation.ADDITION);
        }
        if(armor&&d.rune().equals("guard")){add(e,Attributes.ARMOR_TOUGHNESS,"rune",.5,AttributeModifier.Operation.ADDITION);add(e,Attributes.KNOCKBACK_RESISTANCE,"rune",.03,AttributeModifier.Operation.ADDITION);}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){
        var p=killer(e.getEntity(),e.getSource());
        if(!(e.getEntity() instanceof Enemy)||!(e.getEntity() instanceof Mob mob)||mob.isNoAi()||p==null||p.isCreative()||p.isSpectator()||e.getEntity().getPersistentData().getBoolean("drako_gear_rewarded"))return;
        if(pending.size()<4096)pending.putIfAbsent(e.getEntity().getUUID(),new Pending(e,p));
    }
    public static boolean reward(LivingDeathEvent event,ServerPlayer p){
        var mob=event.getEntity();if(!p.server.isSameThread()||event.isCanceled()||!mob.isDeadOrDying()||mob.getHealth()>0||!(mob instanceof Enemy)||!(mob instanceof Mob m)||m.isNoAi()||p.isCreative()||p.isSpectator()||mob.getPersistentData().getBoolean("drako_gear_rewarded"))return false;
        int xp=Math.max(1,Math.min(25,(int)(mob.getMaxHealth()/2)));boolean changed=gain(p.getMainHandItem(),xp);
        for(var s:p.getArmorSlots())changed=gain(s,Math.max(1,xp/4))||changed;
        mob.getPersistentData().putBoolean("drako_gear_rewarded",true);if(changed){p.getInventory().setChanged();p.containerMenu.broadcastChanges();}return changed;
    }
    private static boolean gain(ItemStack s,int xp){if(!GearRules.eligible(s))return false;var d=GearData.safe(s).orElse(null);if(d==null)return false;var next=d.gain(xp);if(next.equals(d))return false;GearData.write(s,next);return true;}
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){if(e.phase!=TickEvent.Phase.END)return;var work=new ArrayList<>(pending.values());pending.clear();for(var row:work)if(!row.killer().hasDisconnected())reward(row.event(),row.killer());
        var effects=new ArrayList<>(hits);hits.clear();for(var hit:effects){var event=hit.event();var p=hit.player();if(event.isCanceled()||event.getAmount()<=0||!event.getEntity().isAlive()||p.hasDisconnected())continue;long tick=p.serverLevel().getGameTime();var previous=runeTicks.get(p.getUUID());if(previous!=null&&tick-previous<10)continue;runeTicks.put(p.getUUID(),tick);if(hit.rune().equals("ember"))event.getEntity().setSecondsOnFire(3);else event.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0,false,true),p);}
    }
    @SubscribeEvent public static void arrow(EntityJoinLevelEvent e){
        if(e.getLevel().isClientSide||!(e.getEntity() instanceof AbstractArrow a)||a.tickCount!=0||a.getPersistentData().getBoolean("drako_gear_arrow")||!(a.getOwner() instanceof ServerPlayer p))return;
        var held=GearRules.ranged(p.getMainHandItem())?p.getMainHandItem():p.getOffhandItem();if(!GearRules.ranged(held))return;var data=GearData.safe(held).orElse(null);if(data==null)return;
        a.setBaseDamage(a.getBaseDamage()+GearRules.power(data));a.getPersistentData().putBoolean("drako_gear_arrow",true);a.getPersistentData().putString("drako_gear_rune",data.rune());
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void hit(LivingDamageEvent e){
        if(e.getEntity().level().isClientSide||e.getAmount()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p)||p.isSpectator())return;
        String rune="none";var direct=e.getSource().getDirectEntity();
        if(direct==p&&GearRules.weapon(p.getMainHandItem())&&!GearRules.ranged(p.getMainHandItem()))rune=GearData.safe(p.getMainHandItem()).map(GearData::rune).orElse("none");
        else if(direct instanceof AbstractArrow a)rune=a.getPersistentData().getString("drako_gear_rune");
        if((rune.equals("ember")||rune.equals("frost"))&&hits.size()<1024)hits.add(new Hit(e,p,rune));
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){runeTicks.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stop(net.minecraftforge.event.server.ServerStoppedEvent e){pending.clear();hits.clear();runeTicks.clear();}
}



