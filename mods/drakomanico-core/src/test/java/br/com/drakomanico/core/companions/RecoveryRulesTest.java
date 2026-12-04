package br.com.drakomanico.core.companions;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RecoveryRulesTest {
    private CompanionEntry e(boolean active,boolean dead,boolean lost,float hp){return new CompanionEntry(UUID.randomUUID(),"minecraft:wolf","Luna",active,dead,lost,hp,20);}
    @Test void defeatCostsMoreAndReturnsPartialHealth(){assertEquals(4,RecoveryRules.cost(e(false,true,false,0),4));assertEquals(5,RecoveryRules.healthAfter(e(false,true,false,0),25,10));}
    @Test void storedFoodHealsOnePortionWithoutFullRestore(){assertEquals(1,RecoveryRules.cost(e(false,false,false,5),4));assertEquals(7,RecoveryRules.healthAfter(e(false,false,false,5),25,10));}
    @Test void activeLostFullAndUnconfirmedDeathCannotConsumeFood(){for(var entry:new CompanionEntry[]{e(true,false,false,5),e(false,false,true,5),e(false,false,false,20),e(false,false,false,0)})assertThrows(IllegalArgumentException.class,()->RecoveryRules.cost(entry,4));}
    @Test void healingClampsToActualMaximum(){assertEquals(20,RecoveryRules.healthAfter(e(false,false,false,19),25,10));var huge=new CompanionEntry(UUID.randomUUID(),"minecraft:wolf","Luna",false,false,false,Float.MAX_VALUE/2,Float.MAX_VALUE);assertTrue(Float.isFinite(RecoveryRules.healthAfter(huge,100,100)));}
    @Test void foodGroupsDoNotPretendToBeUniversalNativeDiets(){assertEquals("fish",RecoveryRules.group("minecraft:cat"));assertEquals("herbivore",RecoveryRules.group("swem:swem_horse"));assertEquals("dragon",RecoveryRules.group("saintsdragons:raevyx"));assertEquals("generic",RecoveryRules.group("other:pet"));}
}
