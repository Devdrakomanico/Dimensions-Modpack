package br.com.drakomanico.core;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue HUD,REPLACE_HEALTH,ANIMATE_UI,UNIFIED_INVENTORY,REPLACE_STAMINA,INTEGRATE_ARES;
    public static final ForgeConfigSpec.IntValue X,Y,RIBBON_WIDTH,RIBBON_BOTTOM;
    public static final ForgeConfigSpec.BooleanValue LOOT_GLOW,FRONT_END_THEME,MENU_COMPANION;
    public static final ForgeConfigSpec.BooleanValue SMALL_CROSSHAIR,SLU_SOUND_GUARD,SUBTLE_SLU_HITS,SHATTER_CAPTURE;
    static {
        var b=new ForgeConfigSpec.Builder();b.push("interface");
        HUD=b.define("showRpgHud",true);REPLACE_HEALTH=b.define("replaceVanillaHealth",true);
        SMALL_CROSSHAIR=b.define("compactCrosshair",true);
        SUBTLE_SLU_HITS=b.comment("Reduce the oversized SLU bonus-hit flash only; preserve skill and boss warning effects.").define("subtleSluHitParticles",true);
        SHATTER_CAPTURE=b.comment("Allow vanilla undead geometry only during Kill Shatter capture, keeping normal Epic Fight rendering. Exact supported mod versions only; disable if a resource pack changes these models.").define("killShatterEpicCapture",true);
        SLU_SOUND_GUARD=b.comment("Limit distant and repeated SLU impact sounds; does not mute weapons, bosses or other mods wholesale.").define("limitSluImpactSounds",true);
        ANIMATE_UI=b.define("animateLegacyInterface",true);
        FRONT_END_THEME=b.comment("Decorate title/pause and supported resource loading; original button actions and progress remain native.").define("frontEndTheme",true);
        MENU_COMPANION=b.comment("Decorative menu companion; animateLegacyInterface=false keeps a static pose.").define("menuCompanion",true);
        LOOT_GLOW=b.comment("Bounded rarity halos and beams for nearby progressive dropped items; disable to reduce visual effects.").define("gearLootGlow",true);
        UNIFIED_INVENTORY=b.define("unifiedInventory",true);
        INTEGRATE_ARES=b.comment("When Ares HUD has loaded its client configuration, let it own combat resources/hotbar. Core retains identity and separate Legacy XP. Disable only when choosing another HUD provider.").define("integrateAresHud",true);
        REPLACE_STAMINA=b.comment("Replace only Epic Fight stamina when the public adapter is available. Skill/charge overlays stay native.").define("integrateEpicStamina",true);
        RIBBON_WIDTH=b.defineInRange("combatRibbonWidth",202,160,400);
        RIBBON_BOTTOM=b.comment("Distance from screen bottom; equipped spells reserve an extra row automatically.").defineInRange("combatRibbonBottom",72,55,400);
        X=b.defineInRange("hudX",10,0,4000);Y=b.defineInRange("hudY",10,0,4000);
        b.pop();SPEC=b.build();
    }
    private ClientConfig(){}
}

