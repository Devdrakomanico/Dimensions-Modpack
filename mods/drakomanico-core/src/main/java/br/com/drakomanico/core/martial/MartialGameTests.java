package br.com.drakomanico.core.martial;

import br.com.drakomanico.core.inventory.CombatEquipment;
import br.com.drakomanico.core.gear.*;
import java.util.*;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;

/** Opt-in research probes. Resolves real registered animation references, not visual acceptance. */
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class MartialGameTests {
    private static final String[] ITEMS={"iron_knuckles","gold_knuckles","diamond_knuckles","netherite_knuckles"};
    private static ServerPlayer player(GameTestHelper h){var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"MartialProbe"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND),p){@Override public void send(Packet<?> packet){}};return p;}
    private static ItemStack item(String id){var v=ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));if(v==null||v==Items.AIR)throw new IllegalStateException("Missing registered item: "+id);return new ItemStack(v);}
    private static Object patch(ServerPlayer p)throws Exception{var key=(net.minecraftforge.common.capabilities.Capability<?>)Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities").getField("CAPABILITY_ENTITY").get(null);return p.getCapability(key).orElseThrow(()->new IllegalStateException("No entity capability"));}
    private static Object weapon(ItemStack s)throws Exception{var key=(net.minecraftforge.common.capabilities.Capability<?>)Class.forName("yesman.epicfight.world.capabilities.EpicFightCapabilities").getField("CAPABILITY_ITEM").get(null);return s.getCapability(key).orElseThrow(()->new IllegalStateException("No weapon capability"));}
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_martial_registered_styles(GameTestHelper h)throws Exception{
        for(String name:List.of("TAEKWONDO","BOXING","MUAYTHAI")){
            var skill=Class.forName("zenitharts.ZenithSkills").getField(name).get(null);h.assertTrue(skill!=null,"Native style absent: "+name);
            var art=Class.forName("zenitharts.MartialArt").getField(name).get(null);var combo=(List<?>)CombatEquipment.invoke(art,"combo");h.assertTrue(combo.size()==6,"Incomplete native style combo: "+name);
            for(var accessor:combo){h.assertTrue(CombatEquipment.invoke(accessor,"registryName").toString().startsWith("zenitharts:"),"Unexpected provider");h.assertTrue(CombatEquipment.invoke(accessor,"get")!=null,"Unresolved animation");}
        }h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_knuckles_native_or_boxing_mapping(GameTestHelper h)throws Exception{
        var p=player(h);var patch=patch(p);boolean mapped=Boolean.getBoolean("drako.martial.mapping");
        for(String name:ITEMS){var stack=item("ef_weapon_extended:"+name);var cap=weapon(stack);var category=CombatEquipment.invoke(cap,"getWeaponCategory").toString();h.assertTrue(category.equalsIgnoreCase("fist"),"Knuckle category changed");
            var combo=(List<?>)CombatEquipment.invoke(cap,"getAutoAttackMotion",patch);h.assertTrue(!combo.isEmpty(),"No attacks for "+name);
            var refs=new ArrayList<String>();for(var accessor:combo)refs.add(CombatEquipment.invoke(accessor,"registryName").toString());
            h.assertTrue(mapped?refs.size()==6&&refs.get(0).equals("zenitharts:biped/combat/zenith_box_auto1")&&refs.get(4).equals("zenitharts:biped/combat/zenith_box_dash")&&refs.get(5).equals("zenitharts:biped/combat/zenith_air"):refs.stream().allMatch(s->s.startsWith("epicfight:")),"Unexpected mapping for "+name+": "+refs);
            br.com.drakomanico.core.DrakomanicoCore.LOGGER.info("MARTIAL mapping {}: {}",name,refs);
        }
        for(String id:List.of("epic_fight_cq:iron_duster","epic_fight_cq:iron_push_dagger"))h.assertTrue(CombatEquipment.invoke(weapon(item(id)),"getWeaponCategory").toString().equalsIgnoreCase("fist"),"CQ native mapping absent");
        h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_knuckles_progression_and_forge(GameTestHelper h){
        var p=player(h);var menu=new GearMenu(77,p.getInventory());p.containerMenu=menu;p.giveExperienceLevels(20);
        var glove=item("ef_weapon_extended:iron_knuckles");h.assertTrue(GearRules.eligible(glove),"Glove excluded from evolution");GearSystem.initialize(glove,0,0);GearData.write(glove,new GearData(400,0,2,"ember"));glove.getOrCreateTag().putString("external_probe","preserve");glove.enchant(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING,2);
        menu.input.setItem(0,glove);menu.input.setItem(1,new ItemStack(GearRegistration.STONE.get(),3));h.assertTrue(menu.clickMenuButton(p,1)&&p.experienceLevel==18&&menu.input.getItem(1).getCount()==2,"Native rarity payment failed");
        h.runAfterDelay(6,()->{menu.input.setItem(1,new ItemStack(GearRegistration.FROST.get(),2));h.assertTrue(menu.clickMenuButton(p,0)&&p.experienceLevel==16&&menu.input.getItem(1).getCount()==1,"Rune payment failed");var end=menu.input.getItem(0);var d=GearData.safe(end).orElseThrow();h.assertTrue(d.xp()==400&&d.tier()==1&&d.affix()==2&&d.rune().equals("frost")&&end.isEnchanted()&&end.getTag().getString("external_probe").equals("preserve"),"Glove data lost in forge");h.succeed();});
    }
}
