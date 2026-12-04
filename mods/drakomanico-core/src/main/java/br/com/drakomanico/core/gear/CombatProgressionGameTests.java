package br.com.drakomanico.core.gear;

import br.com.drakomanico.core.inventory.CombatEquipment;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;

/** Integration fixtures with synthetic server players, not a claim of human Epic Fight input/LAN. */
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class CombatProgressionGameTests {
    private static ServerPlayer player(GameTestHelper h){var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"CombatProbe"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,net.minecraft.network.PacketSendListener listener){}},p){@Override public void send(Packet<?> packet){}};var pos=h.absolutePos(new net.minecraft.core.BlockPos(2,2,2));p.setPos(pos.getX()+.5,pos.getY(),pos.getZ()+.5);return p;}
    private static ItemStack item(String id){var item=ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));if(item==null||item==Items.AIR)throw new IllegalStateException("Missing real item "+id);return new ItemStack(item);}
    private static Zombie zombie(GameTestHelper h,ServerPlayer p){var z=EntityType.ZOMBIE.create(h.getLevel());z.moveTo(p.getX()+1,p.getY(),p.getZ(),0,0);h.getLevel().addFreshEntity(z);return z;}
    @GameTest(template="pet_vault.empty",timeoutTicks=120)
    public void drako_starter_weapons_and_armor_gain_on_native_death(GameTestHelper h){
        var owners=new ArrayList<ServerPlayer>();var weapons=new ArrayList<ItemStack>();var targets=new ArrayList<Zombie>();
        for(String id:List.of("wom:hollow_longsword","wom:iron_greataxe","wom:iron_staff")){
            var p=player(h);var weapon=item(id);h.assertTrue(GearRules.eligible(weapon),"Starter weapon not progressive: "+id);weapon.setHoverName(Component.literal("Integração "+id));weapon.enchant(Enchantments.UNBREAKING,2);weapon.getOrCreateTag().putString("external","preserve");GearSystem.initialize(weapon,0,0);p.setItemInHand(InteractionHand.MAIN_HAND,weapon);
            for(var slot:List.of(EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET)){var armor=new ItemStack(switch(slot){case HEAD->Items.IRON_HELMET;case CHEST->Items.IRON_CHESTPLATE;case LEGS->Items.IRON_LEGGINGS;default->Items.IRON_BOOTS;});GearSystem.initialize(armor,0,0);p.setItemSlot(slot,armor);}
            var z=zombie(h,p);z.hurt(p.damageSources().playerAttack(p),1000);owners.add(p);weapons.add(weapon);targets.add(z);
        }
        h.runAfterDelay(3,()->{for(int i=0;i<owners.size();i++){var p=owners.get(i);var s=weapons.get(i);h.assertTrue(GearData.read(s).orElseThrow().xp()>0,"Native death queue did not reward WoM weapon");for(var armor:p.getArmorSlots())h.assertTrue(GearData.read(armor).orElseThrow().xp()>0,"Equipped armor did not gain XP");h.assertTrue(s.getTag().getString("external").equals("preserve")&&s.isEnchanted(),"Kill changed foreign tags");int xp=GearData.read(s).orElseThrow().xp();h.assertTrue(!GearSystem.reward(new net.minecraftforge.event.entity.living.LivingDeathEvent(targets.get(i),p.damageSources().playerAttack(p)),p)&&GearData.read(s).orElseThrow().xp()==xp,"Death replay duplicated reward");}h.succeed();});
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_wom_rune_replacement_and_guard_armor(GameTestHelper h){var p=player(h);p.giveExperienceLevels(12);var m=new GearMenu(91,p.getInventory());p.containerMenu=m;var s=item("wom:hollow_longsword");s.setHoverName(Component.literal("Teste de runas"));s.getOrCreateTag().putString("external","keep");GearData.write(s,new GearData(400,1,2,"ember"));var nativeTag=s.getTag().copy();nativeTag.remove(GearData.KEY);m.input.setItem(0,s);m.input.setItem(1,new ItemStack(GearRegistration.FROST.get(),2));h.assertTrue(m.clickMenuButton(p,0)&&p.experienceLevel==10&&m.input.getItem(1).getCount()==1,"WoM frost payment failed");h.assertTrue(GearData.read(m.input.getItem(0)).orElseThrow().equals(new GearData(400,1,2,"frost")),"Rune replacement changed XP/rarity/affix");var after=m.input.getItem(0).getTag().copy();after.remove(GearData.KEY);h.assertTrue(nativeTag.equals(after),"Rune replacement changed native NBT");h.runAfterDelay(6,()->{m.input.setItem(1,new ItemStack(GearRegistration.GUARD.get(),2));h.assertTrue(!m.clickMenuButton(p,0)&&p.experienceLevel==10&&m.input.getItem(1).getCount()==2,"Guard accepted on weapon or charged rejection");h.runAfterDelay(6,()->{var armor=new ItemStack(Items.IRON_CHESTPLATE);m.input.setItem(0,armor);h.assertTrue(m.clickMenuButton(p,0)&&p.experienceLevel==8&&m.input.getItem(1).getCount()==1,"Armor guard payment failed");var result=m.input.getItem(0);h.assertTrue(GearData.read(result).orElseThrow().rune().equals("guard")&&!result.getAttributeModifiers(EquipmentSlot.CHEST).get(Attributes.ARMOR_TOUGHNESS).isEmpty(),"Armor guard effect absent");h.succeed();});});}
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_projectile_keeps_rune_after_weapon_switch(GameTestHelper h){var p=player(h);var bow=new ItemStack(Items.BOW);GearData.write(bow,new GearData(400,2,1,"frost"));p.setItemInHand(InteractionHand.MAIN_HAND,bow);var arrow=new Arrow(h.getLevel(),p);h.getLevel().addFreshEntity(arrow);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);var z=zombie(h,p);z.hurt(p.damageSources().arrow(arrow,p),2);h.runAfterDelay(3,()->{h.assertTrue(z.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)&&arrow.getPersistentData().getString("drako_gear_rune").equals("frost"),"Projectile rune lost when switching hand");h.succeed();});}
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_future_gear_data_refuses_payment(GameTestHelper h){var p=player(h);p.giveExperienceLevels(30);var m=new GearMenu(92,p.getInventory());p.containerMenu=m;var gear=item("wom:iron_staff");var future=new GearData(4900,6,3,"ember").encode();future.putInt("schema",99);gear.getOrCreateTag().put(GearData.KEY,future);var original=gear.save(new CompoundTag());m.input.setItem(0,gear);m.input.setItem(1,new ItemStack(GearRegistration.FROST.get(),4));h.assertTrue(!m.clickMenuButton(p,0)&&p.experienceLevel==30&&m.input.getItem(1).getCount()==4&&m.input.getItem(0).save(new CompoundTag()).equals(original),"Future data charged/rewritten");h.succeed();}
    @GameTest(template="pet_vault.empty",timeoutTicks=160)
    public void drako_native_technique_equipment_validation(GameTestHelper h)throws Exception{var p=player(h);Object api=Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities");var key=(net.minecraftforge.common.capabilities.Capability<?>)((Class<?>)api).getField("CAPABILITY_ENTITY").get(null);Object patch=p.getCapability(key).orElse(null);Object cap=CombatEquipment.invoke(patch,"getSkillCapability");Object skill=CombatEquipment.invoke(Class.forName("yesman.epicfight.api.data.reloader.SkillManager"),"getSkill","epicfight:step");h.assertTrue(skill!=null,"Native step missing");h.assertTrue(!CombatEquipment.equip(p,"epicfight:step",999).accepted(),"Unlearned technique accepted");CombatEquipment.invoke(cap,"addLearnedSkill",skill);var slots=CombatEquipment.options(p,"epicfight:step");h.assertTrue(!slots.isEmpty(),"Native learned category has no compatible slot");int slot=slots.get(0).slot();h.runAfterDelay(6,()->{var result=CombatEquipment.equip(p,"epicfight:step",slot);h.assertTrue(result.accepted(),"Native equip/sync failed: "+result.message());h.assertTrue(CombatEquipment.options(p,"epicfight:step").stream().anyMatch(s->s.slot()==slot&&s.equipped()),"Server container did not equip native step");h.assertTrue(!CombatEquipment.equip(p,"epicfight:step",slot).accepted(),"Rapid equipment replay accepted");h.runAfterDelay(6,()->{h.assertTrue(!CombatEquipment.equip(p,"epicfight:step",999).accepted(),"Foreign category slot accepted");h.succeed();});});}
}
