package br.com.drakomanico.core.companions;
/** Food groups are authored recovery rules, not a claim about every mod's native taming diet. */
public final class RecoveryRules {
    private RecoveryRules(){}
    public static String group(String type){
        if(type.equals("minecraft:wolf"))return "meat";
        if(type.equals("minecraft:cat"))return "fish";
        if(type.equals("minecraft:parrot"))return "seeds";
        if(type.startsWith("saintsdragons:"))return "dragon";
        if(CompanionRules.kind(type)==CompanionRules.Kind.MOUNT)return "herbivore";
        return "generic";
    }
    public static int cost(CompanionEntry entry,int defeatCost){
        if(entry.summoned()||entry.lost())throw new IllegalArgumentException("Recolha o companheiro antes de alimentar; localização incerta exige diagnóstico");
        if(!entry.dead()&&entry.health()<=0)throw new IllegalArgumentException("Estado de derrota não confirmado; dados preservados");
        if(!entry.dead()&&entry.health()>=entry.maximum()&&!(entry.kind()==CompanionRules.Kind.PET&&entry.hunger()<100))throw new IllegalArgumentException("O companheiro já está com a vida completa");
        return entry.dead()?defeatCost:1;
    }
    public static float healthAfter(CompanionEntry entry,int revivePercent,int healPercent){
        double value=entry.dead()?entry.maximum()*(revivePercent/100d):entry.health()+entry.maximum()*(healPercent/100d);
        return (float)Math.min(entry.maximum(),Math.max(Math.min(.001,entry.maximum()),value));
    }
}

