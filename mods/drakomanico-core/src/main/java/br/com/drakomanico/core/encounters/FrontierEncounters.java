package br.com.drakomanico.core.encounters;

import br.com.drakomanico.core.*;
import br.com.drakomanico.core.gear.*;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Event-only, opt-in. Never scans chunks, changes mob caps or writes native attribute bases. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class FrontierEncounters {
    public static final String KEY="drakomanico_frontier_v1";
    private static final Set<String> COMMON=Set.of("minecraft:zombie","minecraft:husk","minecraft:drowned","minecraft:skeleton","minecraft:stray","minecraft:spider");
    private FrontierEncounters(){}
    public static boolean enroll(Mob mob,MobSpawnType reason){
        if(!CoreConfig.FRONTIER_ENCOUNTERS.get()||mob.level().isClientSide||!mob.level().dimension().equals(Level.OVERWORLD)||!(mob instanceof Enemy)||mob.isNoAi()||mob.hasCustomName()||mob.getPersistentData().contains(KEY)||reason!=MobSpawnType.NATURAL&&reason!=MobSpawnType.CHUNK_GENERATION)return false;
        var id=ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());if(id==null||!COMMON.contains(id.toString())||mob.getTags().contains("drako_rift_enemy")||mob.getTags().stream().anyMatch(t->t.startsWith("drakofort")||t.startsWith("drako_fort")))return false;
        var spawn=mob.level().getSharedSpawnPos();double dx=mob.getX()-spawn.getX(),dz=mob.getZ()-spawn.getZ();int band=FrontierRules.band(Math.hypot(dx,dz));var tag=new CompoundTag();tag.putInt("schema",1);tag.putInt("band",band);tag.putString("origin",reason.name());tag.putBoolean("rewarded",false);mob.getPersistentData().put(KEY,tag);return true;
    }
    private static int band(LivingEntity mob){
        if(!CoreConfig.FRONTIER_ENCOUNTERS.get()||!(mob instanceof Mob m)||m.isNoAi()||mob.hasCustomName()||mob.level().isClientSide||!mob.level().dimension().equals(Level.OVERWORLD)||!mob.getPersistentData().contains(KEY,Tag.TAG_COMPOUND))return -1;
        var id=ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());if(id==null||!COMMON.contains(id.toString())||mob.getTags().contains("drako_rift_enemy"))return -1;
        if(mob.getTags().stream().anyMatch(t->t.startsWith("drakofort")||t.startsWith("drako_fort")))return -1;
        var tag=mob.getPersistentData().getCompound(KEY);if(!tag.contains("schema",Tag.TAG_INT)||tag.getInt("schema")!=1||!tag.contains("band",Tag.TAG_INT)||!tag.contains("rewarded",Tag.TAG_BYTE)||!Set.of("NATURAL","CHUNK_GENERATION").contains(tag.getString("origin")))return -1;int b=tag.getInt("band");return b>=0&&b<=3?b:-1;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void spawned(MobSpawnEvent.FinalizeSpawn event){if(!event.isSpawnCancelled())enroll(event.getEntity(),event.getSpawnType());}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void hurt(LivingHurtEvent event){
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer target)||target.isCreative()||target.isSpectator()||!(event.getSource().getEntity() instanceof Mob attacker))return;
        int band=band(attacker);if(band<0)return;var direct=event.getSource().getDirectEntity();if(direct!=attacker&&!(direct instanceof AbstractArrow))return;
        float amount=event.getAmount();if(Float.isFinite(amount)&&amount>0)event.setAmount((float)(amount*FrontierRules.damage(band)));
    }
    public static boolean supplement(LivingDropsEvent event,int stoneRoll,int gloveRoll){
        if(event.isCanceled()||!event.getEntity().isDeadOrDying()||event.getEntity().getHealth()>0||!(event.getSource().getEntity() instanceof ServerPlayer player)||!player.isAlive()||player.isCreative()||player.isSpectator()||!player.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))return false;
        int b=band(event.getEntity());if(b<0)return false;var data=event.getEntity().getPersistentData().getCompound(KEY);if(data.getBoolean("rewarded"))return false;
        // Validate rolls before claiming; a second handler call cannot reroll this death.
        boolean stone=FrontierRules.stone(b,stoneRoll),glove=FrontierRules.glove(gloveRoll);data.putBoolean("rewarded",true);
        if(stone)add(event,new ItemStack(GearRegistration.STONE.get()));
        if(glove){var it=ForgeRegistries.ITEMS.getValue(new ResourceLocation("ef_weapon_extended:iron_knuckles"));if(it!=null&&it!=Items.AIR){var stack=new ItemStack(it);GearSystem.initialize(stack,0,player.getRandom().nextInt(4));add(event,stack);}}
        return true;
    }
    private static void add(LivingDropsEvent event,ItemStack stack){var mob=event.getEntity();event.getDrops().add(new ItemEntity(mob.level(),mob.getX(),mob.getY(),mob.getZ(),stack));}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent event){if(band(event.getEntity())>=0)supplement(event,event.getEntity().getRandom().nextInt(1000),event.getEntity().getRandom().nextInt(1000));}
}
