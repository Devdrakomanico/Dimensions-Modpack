package br.com.drakomanico.core.martial;

import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import yesman.epicfight.api.forgeevent.WeaponCapabilityPresetRegistryEvent;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.*;
import zenitharts.*;

/** References registered attacks only. Does not replace EMPTY, renderers or native skills. */
public final class ZenithGloveAdapter {
    private static final Set<String> GLOVES=Set.of("iron_knuckles","gold_knuckles","diamond_knuckles","netherite_knuckles");
    public enum GloveStyle implements Style {
        DRAKO_BOXING,DRAKO_TAEKWONDO,DRAKO_MUAYTHAI;
        private final int ordinal=Style.ENUM_MANAGER.assign(this);
        public int universalOrdinal(){return ordinal;}
        public boolean canUseOffhand(){return CapabilityItem.Styles.ONE_HAND.canUseOffhand();}
    }
    private ZenithGloveAdapter(){}
    public static void register(IEventBus bus){
        Style.ENUM_MANAGER.registerEnumCls("drakomanico_core",GloveStyle.class);
        bus.addListener(ZenithGloveAdapter::presets);
    }
    private static void presets(WeaponCapabilityPresetRegistryEvent event){
        event.getTypeEntry().put(new ResourceLocation("drakomanico_core","martial_glove"),item->{
            var builder=(WeaponCapability.Builder)WeaponCapabilityPresets.FIST.apply(item);
            for(var art:MartialArt.values()){
                // Copy the list of references, never the animation assets. Native FIST keeps ONE_HAND.
                builder.newStyleCombo(style(art),art.combo().toArray(yesman.epicfight.api.animation.AnimationManager.AnimationAccessor[]::new));
            }
            // Keep native FIST living motions in this slice. Zenith refreshes during onRemoved,
            // before the slot is cleared; custom idle poses would otherwise remain after unequip.
            return builder.styleProvider(ZenithGloveAdapter::selectedStyle);
        });
    }
    private static Style style(MartialArt art){return switch(art){
        case BOXING->GloveStyle.DRAKO_BOXING;
        case TAEKWONDO->GloveStyle.DRAKO_TAEKWONDO;
        case MUAYTHAI->GloveStyle.DRAKO_MUAYTHAI;
    };}
    public static Style selectedStyle(LivingEntityPatch<?> patch){
        if(!(patch instanceof PlayerPatch<?> player))return CapabilityItem.Styles.ONE_HAND;
        var entity=player.getOriginal();
        var id=ForgeRegistries.ITEMS.getKey(entity.getMainHandItem().getItem());
        if(!entity.isAlive()||entity.isSpectator()||entity.isPassenger()||id==null||!id.getNamespace().equals("ef_weapon_extended")||!GLOVES.contains(id.getPath()))return CapabilityItem.Styles.ONE_HAND;
        var container=player.getSkill(ZenithSkillSlots.FIGHTING_STYLE);
        var selected=container==null?null:container.getSkill();
        if(selected==null)return CapabilityItem.Styles.ONE_HAND;
        // Server owns learning and equipment. Remote clients use Epic Fight's synced slot.
        if(!player.isLogicalClient()&&!player.getSkillCapability().hasLearned(selected))return CapabilityItem.Styles.ONE_HAND;
        if(selected==ZenithSkills.BOXING)return GloveStyle.DRAKO_BOXING;
        if(selected==ZenithSkills.TAEKWONDO)return GloveStyle.DRAKO_TAEKWONDO;
        if(selected==ZenithSkills.MUAYTHAI)return GloveStyle.DRAKO_MUAYTHAI;
        return CapabilityItem.Styles.ONE_HAND;
    }
}

