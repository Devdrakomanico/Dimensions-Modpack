package br.com.drakomanico.core.atlas;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class MapRegionPlanTest {
    @Test void coversEveryPixelExactlyOnceAcrossPositiveAndNegativeRegionEdges(){
        for(int span:new int[]{16,32})for(int cx:new int[]{-33,-16,-1,0,1,16,31,32})for(int cz:new int[]{-32,-1,0,31,32}){
            int size=span*16;var cover=new boolean[size*size];var plan=MapRegionPlan.pieces(cx,cz,span);assertTrue(plan.size()<=4);
            for(var p:plan){assertEquals(0,Math.floorMod(p.regionChunkX(),32));assertEquals(0,Math.floorMod(p.regionChunkZ(),32));
                assertTrue(p.sourceX()>=0&&p.sourceZ()>=0&&p.sourceX()+p.width()<=512&&p.sourceZ()+p.height()<=512);
                assertEquals((cx-span/2)*16+p.targetX(),p.regionChunkX()*16+p.sourceX());
                assertEquals((cz-span/2)*16+p.targetZ(),p.regionChunkZ()*16+p.sourceZ());
                for(int z=0;z<p.height();z++)for(int x=0;x<p.width();x++){int i=(p.targetZ()+z)*size+p.targetX()+x;assertFalse(cover[i]);cover[i]=true;}
            }
            for(boolean pixel:cover)assertTrue(pixel);
        }
    }
    @Test void rejectsUnboundedRequests(){assertThrows(IllegalArgumentException.class,()->MapRegionPlan.pieces(0,0,1024));}
}
