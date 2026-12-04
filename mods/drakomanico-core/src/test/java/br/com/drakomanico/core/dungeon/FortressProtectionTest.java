package br.com.drakomanico.core.dungeon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FortressProtectionTest {
    @Test void allowlistContainsOnlySixAuthoringControls(){
        int found=0;
        for(int x=0;x<96;x++)for(int z=0;z<96;z++)if(FortressProtectionPolicy.puzzleLever(x,65,z))found++;
        assertEquals(6,found);
        for(int[] p:new int[][]{{6,42},{6,48},{6,56},{86,42},{86,48},{86,58}}){
            assertTrue(FortressProtectionPolicy.puzzleLever(p[0],65,p[1]));
            assertFalse(FortressProtectionPolicy.puzzleLever(p[0],64,p[1]));
            assertFalse(FortressProtectionPolicy.puzzleLever(p[0],66,p[1]));
        }
    }
}
