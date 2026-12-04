package br.com.drakomanico.core.companions;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CompanionBonusRulesTest {
    private CompanionEntry e(boolean active,boolean dead,boolean lost,float hp){return new CompanionEntry(UUID.randomUUID(),"minecraft:wolf","Luna",active,dead,lost,hp,20);}
    @Test void storedAndLiveActiveAreEligible(){assertEquals("",CompanionBonusRules.blocked(e(false,false,false,1),CompanionRules.Kind.PET,true,false));assertEquals("",CompanionBonusRules.blocked(e(true,false,false,20),CompanionRules.Kind.PET,true,true));}
    @Test void disabledOrUnequippedHaveReasons(){assertFalse(CompanionBonusRules.blocked(null,CompanionRules.Kind.PET,true,true).isBlank());assertFalse(CompanionBonusRules.blocked(e(false,false,false,20),CompanionRules.Kind.PET,false,true).isBlank());}
    @Test void incapacitatedLostAndZeroHealthNeverGrantBonus(){for(var row:new CompanionEntry[]{e(false,true,false,10),e(false,false,true,10),e(false,false,false,0)})assertFalse(CompanionBonusRules.blocked(row,CompanionRules.Kind.PET,true,true).isBlank());}
    @Test void missingActiveEntityAndWrongCategoryCannotGrant(){assertFalse(CompanionBonusRules.blocked(e(true,false,false,20),CompanionRules.Kind.PET,true,false).isBlank());assertFalse(CompanionBonusRules.blocked(e(false,false,false,20),CompanionRules.Kind.MOUNT,true,true).isBlank());}
}
