package br.com.drakomanico.core;

import br.com.drakomanico.core.client.RecipeSupply;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecipeSupplyTest {
    @Test void oneUnitCannotFillSeveralRecipeCells(){
        int[] a=RecipeSupply.assign(new int[]{1},new boolean[][]{{true},{true},{true}});
        assertEquals(1,java.util.Arrays.stream(a).filter(i->i>=0).count());
    }
    @Test void alternativesAreReassignedForARestrictedIngredient(){
        // Any plank + oak plank: use birch for the flexible cell, oak for the restricted one.
        assertArrayEquals(new int[]{1,0},RecipeSupply.assign(new int[]{1,1},new boolean[][]{{true,true},{true,false}}));
    }
    @Test void quantitiesAndUnavailableAlternativesAreRespected(){
        int[] a=RecipeSupply.assign(new int[]{2,0},new boolean[][]{{true,false},{true,false},{false,true}});
        assertArrayEquals(new int[]{0,0,-1},a);
        assertArrayEquals(new int[0],RecipeSupply.assign(new int[]{2},new boolean[0][]));
    }
}
