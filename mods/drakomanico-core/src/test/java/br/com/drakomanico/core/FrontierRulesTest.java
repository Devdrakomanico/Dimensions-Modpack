package br.com.drakomanico.core;
import br.com.drakomanico.core.encounters.FrontierRules;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FrontierRulesTest {
 @Test void bordersAreHalfOpen(){assertEquals(0,FrontierRules.band(0));assertEquals(0,FrontierRules.band(511.999));assertEquals(1,FrontierRules.band(512));assertEquals(2,FrontierRules.band(2048));assertEquals(3,FrontierRules.band(6144));}
 @Test void lootMassIsExact(){for(int b=0;b<4;b++){int stones=0,gloves=0;for(int r=0;r<1000;r++){if(FrontierRules.stone(b,r))stones++;if(FrontierRules.glove(r))gloves++;}assertEquals(new int[]{200,250,300,350}[b],stones);assertEquals(25,gloves);}}
 @Test void badInputsRefused(){assertThrows(IllegalArgumentException.class,()->FrontierRules.band(Double.NaN));assertThrows(IllegalArgumentException.class,()->FrontierRules.band(-1));assertThrows(IllegalArgumentException.class,()->FrontierRules.stone(4,0));assertThrows(IllegalArgumentException.class,()->FrontierRules.glove(1000));}
 @Test void damageIsBounded(){assertEquals(.75,FrontierRules.damage(0));assertEquals(1,FrontierRules.damage(1));assertEquals(1.15,FrontierRules.damage(2));assertEquals(1.25,FrontierRules.damage(3));}
}
