package br.com.drakomanico.core.martial;

import br.com.drakomanico.core.inventory.CombatEquipment;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.*;
import net.minecraft.network.protocol.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import zenitharts.*;

/** Runs only through the explicit disposable-world probe flag. No skill grants in production. */
@GameTestHolder("pet_vault") @PrefixGameTestTemplate(false)
public final class MartialDynamicGameTests {
    private static final List<String> ITEMS=List.of("iron_knuckles","gold_knuckles","diamond_knuckles","netherite_knuckles");
    private static ServerPlayer player(GameTestHelper h){var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),"MartialDynamic"));p.connection=new ServerGamePacketListenerImpl(p.server,new Connection(PacketFlow.SERVERBOUND),p){@Override public void send(Packet<?> packet){}};return p;}
    private static PlayerPatch<?> patch(ServerPlayer p){return (PlayerPatch<?>)p.getCapability(EpicFightCapabilities.CAPABILITY_ENTITY).orElseThrow(()->new IllegalStateException("Missing native capability"));}
    private static ItemStack glove(String name){return new ItemStack(Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(new ResourceLocation("ef_weapon_extended",name))));}
    private static List<String> attacks(ItemStack s,PlayerPatch<?> p){return s.getCapability(EpicFightCapabilities.CAPABILITY_ITEM).orElseThrow(()->new IllegalStateException("Missing native capability")).getAutoAttackMotion(p).stream().map(a->a.registryName().toString()).toList();}
    private static void nativeFist(GameTestHelper h,ItemStack s,PlayerPatch<?> p){h.assertTrue(attacks(s,p).stream().allMatch(a->a.startsWith("epicfight:")),"Fallback must use native FIST: "+attacks(s,p));}
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_learned_equipped_all_gloves(GameTestHelper h){
        var player=player(h);var p=patch(player);var slot=p.getSkill(ZenithSkillSlots.FIGHTING_STYLE);
        for(var name:ITEMS){var s=glove(name);player.setItemInHand(InteractionHand.MAIN_HAND,s);nativeFist(h,s,p);
            var skills=List.of(ZenithSkills.BOXING,ZenithSkills.TAEKWONDO,ZenithSkills.MUAYTHAI);
            for(var skill:skills){p.getSkillCapability().addLearnedSkill(skill);h.assertTrue(slot.setSkill(skill),"Native equip refused");var expected=skill.art.combo().stream().map(a->a.registryName().toString()).toList();var cap=s.getCapability(EpicFightCapabilities.CAPABILITY_ITEM).orElseThrow(()->new IllegalStateException());br.com.drakomanico.core.DrakomanicoCore.LOGGER.info("MARTIAL033 {} skill={} learned={} selected={} capability={} actual={}",name,skill.getRegistryName(),p.getSkillCapability().hasLearned(skill),ZenithGloveAdapter.selectedStyle(p),cap.getClass().getName(),attacks(s,p));h.assertTrue(attacks(s,p).equals(expected),"Style does not match learned/equipped art: "+attacks(s,p));}
            slot.setSkill(null);nativeFist(h,s,p);
        }h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_unlearned_rejected_and_player_isolation(GameTestHelper h){
        var a=player(h);var b=player(h);var pa=patch(a);var pb=patch(b);var s=glove("iron_knuckles");a.setItemInHand(InteractionHand.MAIN_HAND,s);b.setItemInHand(InteractionHand.MAIN_HAND,s.copy());
        var skill=ZenithSkills.BOXING;var slot=pa.getSkill(ZenithSkillSlots.FIGHTING_STYLE);
        String id=skill.getRegistryName().toString();
        h.assertTrue(!CombatEquipment.equip(a,id,slot.getSlotId()).accepted(),"RPC must not teach an art");
        slot.setSkill(skill);nativeFist(h,s,pa); // forged equipped slot, still not learned
        pa.getSkillCapability().addLearnedSkill(skill);
        h.assertTrue(attacks(s,pa).get(0).startsWith("zenitharts:"),"Learned art absent");nativeFist(h,s,pb);
        a.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_SWORD));nativeFist(h,s,pa);
        a.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);nativeFist(h,s,pa);
        h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_existing_equip_rpc_and_cooldown(GameTestHelper h){
        var a=player(h);var p=patch(a);var s=glove("diamond_knuckles");a.setItemInHand(InteractionHand.MAIN_HAND,s);
        var skill=ZenithSkills.TAEKWONDO;p.getSkillCapability().addLearnedSkill(skill);String id=skill.getRegistryName().toString();
        var options=CombatEquipment.options(a,id);h.assertTrue(options.size()==1,"Expected one native fighting-style slot");
        h.assertTrue(CombatEquipment.equip(a,id,options.get(0).slot()).accepted(),"Validated equip rejected");
        h.assertTrue(attacks(s,p).equals(skill.art.combo().stream().map(v->v.registryName().toString()).toList()),"RPC did not change combo");
        h.assertTrue(!CombatEquipment.equip(a,ZenithSkills.MUAYTHAI.getRegistryName().toString(),options.get(0).slot()).accepted(),"Immediate unlearned switch accepted");h.succeed();
    }
    @GameTest(template="pet_vault.empty",timeoutTicks=100)
    public void drako_glove_forge_preserves_progression(GameTestHelper h){new MartialGameTests().drako_knuckles_progression_and_forge(h);}
}

