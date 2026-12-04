package br.com.drakomanico.core.gear;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class GearGameTests {
    @GameTest(template="pet_vault.empty",timeoutTicks=80)
    public void drako_gear_cursor_shift_and_full_bag(GameTestHelper h){
        var p=player(h);var m=new GearMenu(81,p.getInventory());p.containerMenu=m;
        var sword=new ItemStack(Items.IRON_SWORD);sword.setHoverName(Component.literal("Teste preservado"));sword.enchant(Enchantments.UNBREAKING,2);sword.getOrCreateTag().putString("external","keep");GearData.write(sword,new GearData(1600,2,1,"ember"));
        var original=sword.save(new net.minecraft.nbt.CompoundTag());p.getInventory().setItem(9,sword);p.getInventory().setItem(10,new ItemStack(GearRegistration.FROST.get(),3));
        h.assertTrue(!m.quickMoveStack(p,2).isEmpty()&&m.input.getItem(0).save(new net.minecraft.nbt.CompoundTag()).equals(original),"Shift insertion changed gear/NBT");
        m.clicked(0,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
        h.assertTrue(m.input.getItem(0).isEmpty()&&m.getCarried().save(new net.minecraft.nbt.CompoundTag()).equals(original),"Native cursor pickup failed");
        m.clicked(0,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
        h.assertTrue(m.getCarried().isEmpty()&&m.input.getItem(0).save(new net.minecraft.nbt.CompoundTag()).equals(original),"Native cursor return changed item");
        h.assertTrue(!m.quickMoveStack(p,3).isEmpty()&&m.input.getItem(1).getCount()==3,"Shift material insertion failed");
        for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
        h.assertTrue(m.quickMoveStack(p,0).isEmpty()&&m.input.getItem(0).save(new net.minecraft.nbt.CompoundTag()).equals(original),"Full bag accepted return or changed input");
        p.getInventory().setItem(9,ItemStack.EMPTY);p.getInventory().setItem(10,ItemStack.EMPTY);m.removed(p);
        h.assertTrue(m.input.isEmpty()&&p.getInventory().countItem(Items.IRON_SWORD)==1&&p.getInventory().countItem(GearRegistration.FROST.get())==3,"Close lost/duplicated inputs");
        h.assertTrue(p.getInventory().getItem(9).save(new net.minecraft.nbt.CompoundTag()).equals(original),"Closing changed gear tags");h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=80)
    public void drako_gear_foreign_owner_rejected(GameTestHelper h){
        var p=player(h);var stranger=player(h);var m=new GearMenu(82,p.getInventory());p.containerMenu=m;stranger.containerMenu=m;p.giveExperienceLevels(30);stranger.giveExperienceLevels(30);
        var sword=new ItemStack(Items.IRON_SWORD);GearData.write(sword,new GearData(1600,2,1,"ember"));m.input.setItem(0,sword);m.input.setItem(1,new ItemStack(GearRegistration.STONE.get(),5));var original=sword.save(new net.minecraft.nbt.CompoundTag());
        h.assertTrue(!m.clickMenuButton(stranger,1)&&m.input.getItem(1).getCount()==5&&p.experienceLevel==30&&stranger.experienceLevel==30&&m.input.getItem(0).save(new net.minecraft.nbt.CompoundTag()).equals(original),"Foreign player mutated forge/payment");
        h.assertTrue(m.clickMenuButton(p,1)&&p.experienceLevel==24&&stranger.experienceLevel==30,"Foreign rejection blocked owner or charged stranger");h.succeed();
    }
    private static ServerPlayer player(GameTestHelper h){var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"GearProbe"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND){@Override public boolean isConnected(){return true;}@Override public void send(Packet<?> packet){}@Override public void send(Packet<?> packet,net.minecraft.network.PacketSendListener listener){}},p){@Override public void send(Packet<?> packet){}};var pos=h.absolutePos(new net.minecraft.core.BlockPos(2,2,2));p.setPos(pos.getX()+.5,pos.getY(),pos.getZ()+.5);return p;}
    private static Zombie zombie(GameTestHelper h,ServerPlayer p){var z=EntityType.ZOMBIE.create(h.getLevel());z.moveTo(p.getX()+2,p.getY(),p.getZ(),0,0);h.getLevel().addFreshEntity(z);return z;}
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_gear_native_attributes(GameTestHelper h){
        for(var item:List.of(Items.DIAMOND_SWORD,ForgeRegistries.ITEMS.getValue(new ResourceLocation("slu","berserk_greatsword")))){
            h.assertTrue(item!=null,"SLU fixture missing");var s=new ItemStack(item);h.assertTrue(GearRules.eligible(s),"External weapon not recognized");s.setDamageValue(12);s.setHoverName(Component.literal("Relíquia"));s.enchant(Enchantments.SHARPNESS,3);s.getOrCreateTag().putString("native_marker","preserve");
            var original=s.getTag().copy();var nativeAttributes=s.getAttributeModifiers(EquipmentSlot.MAINHAND);var nativeOffhand=s.getAttributeModifiers(EquipmentSlot.OFFHAND);GearSystem.initialize(s,2,1);GearData.write(s,new GearData(400,2,1,"frost"));var after=s.getTag().copy();after.remove(GearData.KEY);
            h.assertTrue(original.equals(after),"Native name/damage/enchant/NBT changed");var enhanced=s.getAttributeModifiers(EquipmentSlot.MAINHAND);h.assertTrue(enhanced.entries().containsAll(nativeAttributes.entries()),"Native attributes replaced");h.assertTrue(enhanced.get(Attributes.ATTACK_DAMAGE).size()>nativeAttributes.get(Attributes.ATTACK_DAMAGE).size(),"Gear damage modifier absent");h.assertTrue(s.getAttributeModifiers(EquipmentSlot.OFFHAND).equals(nativeOffhand),"Weapon bonus leaked to offhand");
        }
        var chest=new ItemStack(Items.DIAMOND_CHESTPLATE);var before=chest.getAttributeModifiers(EquipmentSlot.CHEST);GearSystem.initialize(chest,2,2);GearData.write(chest,new GearData(300,2,2,"guard"));var after=chest.getAttributeModifiers(EquipmentSlot.CHEST);h.assertTrue(after.entries().containsAll(before.entries())&&after.get(Attributes.ARMOR_TOUGHNESS).size()>before.get(Attributes.ARMOR_TOUGHNESS).size(),"Guard/native armor coexistence failed");h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_gear_forge_payment(GameTestHelper h){var p=player(h);var menu=new GearMenu(77,p.getInventory());p.containerMenu=menu;p.giveExperienceLevels(20);
        var sword=new ItemStack(Items.IRON_SWORD);GearSystem.initialize(sword,0,0);GearData.write(sword,new GearData(400,0,0,"none"));menu.input.setItem(0,sword);menu.input.setItem(1,new ItemStack(GearRegistration.STONE.get(),3));
        h.assertTrue(menu.clickMenuButton(p,1),"Valid rarity upgrade rejected");h.assertTrue(menu.input.getItem(1).getCount()==2&&p.experienceLevel==18&&GearData.read(menu.input.getItem(0)).orElseThrow().tier()==1,"Upgrade costs/state incorrect");
        h.assertTrue(!menu.clickMenuButton(p,1)&&menu.input.getItem(1).getCount()==2,"Rapid replay consumed another resource");
        h.runAfterDelay(6,()->{menu.input.setItem(1,new ItemStack(GearRegistration.FROST.get(),2));h.assertTrue(menu.clickMenuButton(p,0),"Valid rune rejected");h.assertTrue(menu.input.getItem(1).getCount()==1&&p.experienceLevel==16&&GearData.read(menu.input.getItem(0)).orElseThrow().rune().equals("frost"),"Rune cost/state incorrect");
            h.runAfterDelay(6,()->{var armor=new ItemStack(Items.IRON_CHESTPLATE);menu.input.setItem(0,armor);menu.input.setItem(1,new ItemStack(GearRegistration.EMBER.get(),3));h.assertTrue(!menu.clickMenuButton(p,0)&&menu.input.getItem(1).getCount()==3&&p.experienceLevel==16,"Incompatible rune charged");menu.removed(p);h.assertTrue(menu.input.isEmpty()&&p.getInventory().countItem(GearRegistration.EMBER.get())==3&&p.getInventory().countItem(Items.IRON_CHESTPLATE)==1,"Closing forge lost or duplicated input");h.succeed();});
        });
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_gear_rejected_forge_preserves_inputs(GameTestHelper h){
        var p=player(h);p.giveExperienceLevels(20);var menu=new GearMenu(78,p.getInventory());p.containerMenu=menu;
        var fresh=new ItemStack(Items.IRON_SWORD);fresh.setHoverName(Component.literal("Sem vínculo"));fresh.getOrCreateTag().putString("external","preserve");menu.input.setItem(0,fresh);menu.input.setItem(1,new ItemStack(GearRegistration.STONE.get(),4));
        var original=fresh.save(new net.minecraft.nbt.CompoundTag());
        h.assertTrue(!menu.clickMenuButton(p,99),"Unknown action accepted");
        h.assertTrue(!menu.clickMenuButton(p,1)&&menu.result()==6,"Expected level requirement failure");
        h.assertTrue(original.equals(menu.input.getItem(0).save(new net.minecraft.nbt.CompoundTag()))&&menu.input.getItem(1).getCount()==4&&p.experienceLevel==20,"Rejected upgrade changed fresh gear/material/XP");
        h.runAfterDelay(6,()->{menu.input.setItem(1,new ItemStack(GearRegistration.EMBER.get(),2));p.experienceLevel=1;
            h.assertTrue(!menu.clickMenuButton(p,0)&&menu.result()==8,"Insufficient XP not rejected");
            h.assertTrue(original.equals(menu.input.getItem(0).save(new net.minecraft.nbt.CompoundTag()))&&menu.input.getItem(1).getCount()==2&&p.experienceLevel==1,"Rejected rune initialized or charged gear");
            h.runAfterDelay(6,()->{p.giveExperienceLevels(2);h.assertTrue(menu.clickMenuButton(p,0),"Fresh gear could not be imbued after rejection");
                var data=GearData.read(menu.input.getItem(0)).orElseThrow();h.assertTrue(data.rune().equals("ember")&&data.tier()==0&&data.xp()==0&&p.experienceLevel==1&&menu.input.getItem(1).getCount()==1,"Accepted fresh rune costs/state incorrect");
                var nativeData=menu.input.getItem(0).getTag().copy();nativeData.remove(GearData.KEY);h.assertTrue(nativeData.equals(fresh.getTag()),"Accepted fresh rune changed external NBT");
                menu.removed(p);h.assertTrue(menu.input.isEmpty()&&p.getInventory().countItem(Items.IRON_SWORD)==1&&p.getInventory().countItem(GearRegistration.EMBER.get())==1,"Closing after rejection/retry lost inputs");h.succeed();
            });
        });
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_gear_combat_growth(GameTestHelper h){var p=player(h);var sword=new ItemStack(Items.IRON_SWORD);GearSystem.initialize(sword,0,0);p.setItemInHand(InteractionHand.MAIN_HAND,sword);var mob=zombie(h,p);var source=p.damageSources().playerAttack(p);mob.hurt(source,1000);
        h.assertTrue(GearSystem.reward(new LivingDeathEvent(mob,source),p),"Confirmed kill granted no gear XP");int xp=GearData.read(sword).orElseThrow().xp();h.assertTrue(xp>0&&!GearSystem.reward(new LivingDeathEvent(mob,source),p)&&GearData.read(sword).orElseThrow().xp()==xp,"Duplicate death repeated gear reward");
        var live=zombie(h,p);var canceled=new LivingDeathEvent(live,source);canceled.setCanceled(true);h.assertTrue(!GearSystem.reward(canceled,p),"Canceled/living target granted XP");h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_gear_rune_effects_and_arrow(GameTestHelper h){var p=player(h);var sword=new ItemStack(Items.IRON_SWORD);GearSystem.initialize(sword,1,0);GearData.write(sword,new GearData(0,1,0,"ember"));p.setItemInHand(InteractionHand.MAIN_HAND,sword);var first=zombie(h,p);first.hurt(p.damageSources().playerAttack(p),2);
        h.runAfterDelay(2,()->{h.assertTrue(first.getRemainingFireTicks()>0,"Ember rune did not ignite after confirmed damage");
            h.runAfterDelay(12,()->{GearData.write(sword,new GearData(0,1,0,"frost"));var second=zombie(h,p);second.hurt(p.damageSources().playerAttack(p),2);
                h.runAfterDelay(2,()->{h.assertTrue(second.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN),"Frost rune did not apply slow");
                    var bow=new ItemStack(Items.BOW);GearSystem.initialize(bow,2,1);GearData.write(bow,new GearData(400,2,1,"frost"));p.setItemInHand(InteractionHand.MAIN_HAND,bow);var arrow=new Arrow(h.getLevel(),p);double base=arrow.getBaseDamage();h.getLevel().addFreshEntity(arrow);h.assertTrue(arrow.getBaseDamage()>base&&arrow.getPersistentData().getString("drako_gear_rune").equals("frost"),"Arrow did not snapshot gear power/rune");h.succeed();
                });
            });
        });
    }
}

