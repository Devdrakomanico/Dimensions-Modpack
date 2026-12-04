package br.com.drakomanico.core.companions;
/** Eligibility has no random rolls, levels, entity copies or saved attribute totals. */
public final class CompanionBonusRules {
    private CompanionBonusRules(){}
    public static String blocked(CompanionEntry e,CompanionRules.Kind expected,boolean enabled,boolean activeAlive){
        if(!enabled)return "Bônus desativados";
        if(e==null)return "Sem vínculo equipado";
        if(e.kind()!=expected)return "Categoria incompatível";
        if(expected==CompanionRules.Kind.PET&&e.hunger()==0)return "Suspenso: fome zerada";
        if(e.lost())return "Suspenso: localização incerta";
        if(e.dead()||e.health()<=0)return "Suspenso: incapacitado";
        if(e.summoned()&&!activeAlive)return "Suspenso: criatura indisponível";
        return "";
    }
}

