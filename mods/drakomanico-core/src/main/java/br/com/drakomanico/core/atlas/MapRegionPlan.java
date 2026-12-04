package br.com.drakomanico.core.atlas;

import java.util.ArrayList;
import java.util.List;

/** Region-aligned API requests and explicit pixel placement, including negative coordinates. */
public final class MapRegionPlan {
    public record Piece(int regionChunkX,int regionChunkZ,int sourceX,int sourceZ,int targetX,int targetZ,int width,int height){}
    private MapRegionPlan(){}
    public static List<Piece> pieces(int centerChunkX,int centerChunkZ,int chunks){
        if(chunks!=16&&chunks!=32)throw new IllegalArgumentException("Unsupported map span");
        int startX=centerChunkX-chunks/2,startZ=centerChunkZ-chunks/2,endX=startX+chunks,endZ=startZ+chunks;
        var pieces=new ArrayList<Piece>(4);
        for(int rx=Math.floorDiv(startX,32);rx<=Math.floorDiv(endX-1,32);rx++)
            for(int rz=Math.floorDiv(startZ,32);rz<=Math.floorDiv(endZ-1,32);rz++){
                int originX=rx*32,originZ=rz*32,left=Math.max(startX,originX),top=Math.max(startZ,originZ);
                pieces.add(new Piece(originX,originZ,(left-originX)*16,(top-originZ)*16,(left-startX)*16,(top-startZ)*16,
                    (Math.min(endX,originX+32)-left)*16,(Math.min(endZ,originZ+32)-top)*16));
            }
        return List.copyOf(pieces);
    }
}
