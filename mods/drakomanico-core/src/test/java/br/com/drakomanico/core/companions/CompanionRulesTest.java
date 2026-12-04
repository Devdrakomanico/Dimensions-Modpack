package br.com.drakomanico.core.companions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CompanionRulesTest {
    @Test void unknownSpeciesAreNotInventedMounts(){assertEquals(CompanionRules.Kind.OTHER,CompanionRules.kind("other:dragon_sword"));assertEquals(CompanionRules.Kind.OTHER,CompanionRules.kind(null));assertEquals(CompanionRules.Kind.OTHER,CompanionRules.kind("bad"));}
    @Test void pinnedSpeciesHaveExplicitCategories(){assertEquals(CompanionRules.Kind.MOUNT,CompanionRules.kind("saintsdragons:raevyx"));assertEquals(CompanionRules.Kind.MOUNT,CompanionRules.kind("swem:swem_horse"));assertEquals(CompanionRules.Kind.PET,CompanionRules.kind("minecraft:wolf"));}
    @Test void uncertainStateNeverClaimsStored(){assertEquals("Localização incerta",CompanionRules.state(true,false,false));assertEquals("Incapacitado",CompanionRules.state(false,true,true));assertEquals("Guardado",CompanionRules.state(false,false,false));}
    @Test void namesCannotInjectFormattingOrBreakUnicode(){assertEquals("Luna🐉",CompanionRules.clean("§cLuna\n🐉",5));assertEquals("",CompanionRules.clean(null,4));}
}
