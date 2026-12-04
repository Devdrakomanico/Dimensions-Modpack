package br.com.drakomanico.core.client.integration;
import journeymap.api.v2.client.*;
import journeymap.api.v2.common.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;
@JourneyMapPlugin(apiVersion="1.20.1-2.0.0")
public final class DrakoJourneyPlugin implements IClientPlugin {
    private static IClientAPI api;
    private static final java.util.List<journeymap.api.v2.client.display.MarkerOverlay> markers=new java.util.ArrayList<>();
    private static int markerRevision=-1;private static ResourceKey<Level> markerDimension;
    public static void clearMarkers(){if(api!=null)for(var marker:markers)api.remove(marker);markers.clear();markerRevision=-1;markerDimension=null;}
    public static void markers(){
        var mc=net.minecraft.client.Minecraft.getInstance();if(api==null||mc.level==null)return;
        if(markerRevision==br.com.drakomanico.core.client.AtlasClient.revision&&mc.level.dimension().equals(markerDimension))return;
        clearMarkers();markerRevision=br.com.drakomanico.core.client.AtlasClient.revision;markerDimension=mc.level.dimension();
        try{for(var point:br.com.drakomanico.core.client.AtlasClient.points){
            if(!point.dimension().equals(markerDimension.location().toString())||markers.size()>=322)continue;
            String icon=point.kind()==1?"home":point.kind()==2?"rift":point.kind()==3?"structure":"marker";
            var image=new journeymap.api.v2.client.model.MapImage(new net.minecraft.resources.ResourceLocation("drakomanico_core","textures/gui/map/"+icon+".png"),32,32).setDisplayWidth(14).setDisplayHeight(14).centerAnchors();
            var marker=new journeymap.api.v2.client.display.MarkerOverlay("drakomanico_core",new net.minecraft.core.BlockPos(point.x(),point.y(),point.z()),image);
            marker.setDimension(markerDimension);marker.setActiveUIs(Context.UI.Minimap);marker.setTitle(point.name());marker.setLabel("");marker.setOverlayGroupName("Locais descobertos");
            api.show(marker);markers.add(marker);
        }}catch(Exception error){br.com.drakomanico.core.DrakomanicoCore.LOGGER.warn("DRAKO minimap markers unavailable: {}",error.toString());}
    }
    @Override public String getModId(){return "drakomanico_core";}
    @Override public void initialize(IClientAPI value){api=value;br.com.drakomanico.core.DrakomanicoCore.LOGGER.info("DRAKO ATLAS: public JourneyMap API 1.20.1-2.0.0 ready");}
    public static boolean ready(){return api!=null;}
    public static void tile(ResourceKey<Level> dimension,int cx,int cz,int chunks,Consumer<NativeImage> callback){
        if(api==null){callback.accept(null);return;}
        var pieces=br.com.drakomanico.core.atlas.MapRegionPlan.pieces(cx,cz,chunks);
        var output=new NativeImage(chunks*16,chunks*16,true);
        new TileAssembly(dimension,pieces,output,callback).next();
    }
    /** The 6.0.8 merge implementation ignores crop offsets. Aligned full-region calls avoid it. */
    private static final class TileAssembly {
        final ResourceKey<Level> dimension;
        final java.util.List<br.com.drakomanico.core.atlas.MapRegionPlan.Piece> pieces;
        final NativeImage output;final Consumer<NativeImage> callback;int index;boolean found;
        TileAssembly(ResourceKey<Level> dimension,java.util.List<br.com.drakomanico.core.atlas.MapRegionPlan.Piece> pieces,NativeImage output,Consumer<NativeImage> callback){this.dimension=dimension;this.pieces=pieces;this.output=output;this.callback=callback;}
        void next(){
            if(index==pieces.size()){if(found)callback.accept(output);else{output.close();callback.accept(null);}return;}
            var piece=pieces.get(index++);
            try{api.requestMapTile("drakomanico_core",dimension,Context.MapType.Day,
                new ChunkPos(piece.regionChunkX(),piece.regionChunkZ()),new ChunkPos(piece.regionChunkX()+31,piece.regionChunkZ()+31),null,0,false,image->{
                    if(image!=null){try{
                        if(image.getWidth()==512&&image.getHeight()==512){
                            for(int z=0;z<piece.height();z++)for(int x=0;x<piece.width();x++)
                                output.setPixelRGBA(piece.targetX()+x,piece.targetZ()+z,image.getPixelRGBA(piece.sourceX()+x,piece.sourceZ()+z));
                            found=true;
                        }
                    }finally{image.close();}}
                    next();
                });
            }catch(RuntimeException ex){output.close();callback.accept(null);br.com.drakomanico.core.DrakomanicoCore.LOGGER.warn("Atlas region request failed: {}",ex.toString());}
        }
    }
}
