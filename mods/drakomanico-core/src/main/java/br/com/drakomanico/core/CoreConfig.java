package br.com.drakomanico.core;

import br.com.drakomanico.core.rpg.ProgressionRules;
import net.minecraftforge.common.ForgeConfigSpec;

public final class CoreConfig {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.IntValue BASE, STEP, MAX_LEVEL;
    public static final ForgeConfigSpec.IntValue POINTS, MAX_KILL_XP;
    public static final ForgeConfigSpec.BooleanValue AUTO_XP;
    public static final ForgeConfigSpec.BooleanValue COMPANION_OWNER_PROTECTION;
    public static final ForgeConfigSpec.BooleanValue COMPANION_FOOD_RECOVERY;
    public static final ForgeConfigSpec.BooleanValue COMPANION_BONUSES;
    public static final ForgeConfigSpec.DoubleValue COMPANION_PET_DAMAGE,COMPANION_MOUNT_SPEED;
    public static final ForgeConfigSpec.IntValue COMPANION_RECOVERY_COST,COMPANION_REVIVE_PERCENT,COMPANION_HEAL_PERCENT;
    public static final ForgeConfigSpec.DoubleValue XP_PER_HEALTH;
    public static final ForgeConfigSpec.BooleanValue FRONTIER_ENCOUNTERS;
    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Curva provisória para teste; não altera atributos ou combate dos addons.").push("progression");
        BASE = builder.defineInRange("baseXp", 100, 1, 1_000_000);
        STEP = builder.defineInRange("stepXp", 50, 0, 1_000_000);
        MAX_LEVEL = builder.defineInRange("maxLevel", 100, 2, 500);
        POINTS = builder.defineInRange("pointsPerLevel",2,1,10);
        AUTO_XP=builder.define("automaticKillXp",true);
        XP_PER_HEALTH=builder.defineInRange("killXpPerMaxHealth",0.5,0.01,100.0);
        MAX_KILL_XP=builder.defineInRange("maxKillXp",1000,1,1000000);
        builder.pop();
        builder.push("encounters");
        FRONTIER_ENCOUNTERS=builder.comment("Opt-in Alpha: natural vanilla common enemies in Overworld only. Damage bands at spawn distance and supplemental Forge materials. Does not migrate existing unmarked mobs, bosses, SLU, dungeons or XP rules. Restart after changing. Defaults false for existing worlds.").define("frontierProfile",false);
        builder.pop();
        builder.push("companions");
        COMPANION_OWNER_PROTECTION=builder.comment("Cancel damage attributed to the owner of a tame animal or owned mount. Party/indirect unattributed sources need separate integration.").define("ownerDamageProtection",true);
        COMPANION_FOOD_RECOVERY=builder.comment("Pet Vault1.8.0 bridge: retain registered companions on defeat; recovery uses real held food instead of automatic healing/revival.").define("foodRecovery",true);
        COMPANION_RECOVERY_COST=builder.defineInRange("defeatRecoveryFoodCost",4,1,64);
        COMPANION_REVIVE_PERCENT=builder.defineInRange("defeatRecoveryHealthPercent",25,1,100);
        COMPANION_HEAL_PERCENT=builder.defineInRange("storedFoodHealthPercent",10,1,100);
        COMPANION_BONUSES=builder.comment("Selected living companions grant player attributes, even when stored. Does not alter the mount entity or grant skills.").define("equippedBonuses",true);
        COMPANION_PET_DAMAGE=builder.defineInRange("petAttackDamage",0.5,0,10);
        COMPANION_MOUNT_SPEED=builder.defineInRange("mountMovementBaseMultiplier",0.02,0,0.25);
        builder.pop();
        SPEC = builder.build();
    }
    public static ProgressionRules rules() { return new ProgressionRules(BASE.get(), STEP.get(), MAX_LEVEL.get()); }
    private CoreConfig() {}
}
