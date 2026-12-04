package br.com.drakomanico.core.client;

import java.util.*;
import br.com.drakomanico.core.atlas.AtlasPoint;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.Level;

/** Bounded JourneyMap image requests; no chunk/world queries from a worker. */
public final class AtlasScreen extends AtlasPageScreen {
    private static final int MAP_X=179,MAP_Y=103,MAP_SIZE=240;
    private static final ResourceLocation PLAYER_POINTER=new ResourceLocation("drakomanico_core","textures/gui/map/player.png");
    private ResourceLocation texture;private ResourceKey<Level> dimension;private int centerX,centerZ,chunks=32,revision=-1,page,filter;
    private int requestGeneration,textureWidth=512,textureHeight=512;private double dragX,dragZ;private boolean centered,closed,inFlight,dirty,dragging;private long requestAt;
    private String tileStatus="Preparando cartografia…",dimensionLabel="";private EditBox markerName;
    private List<AtlasPoint> visible=List.of();private AtlasPoint selected;
    private HubTheme.RuneButton remove,nucleusButton,personalButton,zoomOut,zoomIn,previous,next;private int nucleusFilter;
    public AtlasScreen(){super("Atlas da Ruptura",6);}
    @Override protected void init(){super.init();closed=false;dimension=minecraft.level.dimension();if(!centered){centerX=minecraft.player.chunkPosition().x;centerZ=minecraft.player.chunkPosition().z;centered=true;}dimensionLabel=dimension.location().toString();
        nucleusButton=addRenderableWidget(new HubTheme.RuneButton(x+25,y+104,132,19,"TODOS OS NÚCLEOS",b->{nucleusFilter=(nucleusFilter+1)%(AtlasClient.rules.nuclei().size()+1);page=0;rebuild();}));
        personalButton=addRenderableWidget(new HubTheme.RuneButton(x+25,y+129,132,19,"TODOS OS PONTOS",b->{filter=1-filter;page=0;rebuild();}));
        previous=addRenderableWidget(new HubTheme.RuneButton(x+25,y+320,28,19,"<",b->{page=Math.max(0,page-1);}));next=addRenderableWidget(new HubTheme.RuneButton(x+129,y+320,28,19,">",b->{page=Math.min(Math.max(0,(visible.size()-1)/7),page+1);}));
        markerName=addRenderableWidget(new EditBox(font,x+453,y+215,145,18,HubTheme.component("Nome do marcador")));markerName.setMaxLength(48);markerName.setHint(HubTheme.component("Nome do marco…"));
        addRenderableWidget(new HubTheme.RuneButton(x+453,y+242,145,22,"MARCAR ONDE ESTOU",b->{String name=markerName.getValue().strip();if(name.isBlank())name="Marco "+(AtlasClient.points.stream().filter(p->p.kind()==0).count()+1);AtlasClient.request(1,name);}));
        remove=addRenderableWidget(new HubTheme.RuneButton(x+453,y+270,145,22,"REMOVER MARCO",b->{if(selected!=null&&selected.kind()==0){UUID id=selected.id();minecraft.setScreen(new RuneConfirmScreen(this,"REMOVER MARCO","Remover este marcador pessoal? O mundo e suas construções serão preservados.",()->AtlasClient.request(2,id.toString())));}}));
        addRenderableWidget(new HubTheme.RuneButton(x+453,y+300,69,20,"VOCÊ",b->{dimension=minecraft.level.dimension();dimensionLabel=dimension.location().toString();centerX=minecraft.player.chunkPosition().x;centerZ=minecraft.player.chunkPosition().z;queue();rebuild();}));
        addRenderableWidget(new HubTheme.RuneButton(x+529,y+300,69,20,"ATUALIZAR",b->{AtlasClient.request(0,"");queue();}));
        zoomOut=addRenderableWidget(new HubTheme.RuneButton(x+453,y+329,69,20,"AMPLIAR ÁREA",b->{chunks=32;queue();}));zoomIn=addRenderableWidget(new HubTheme.RuneButton(x+529,y+329,69,20,"APROXIMAR",b->{chunks=16;queue();}));AtlasClient.request(0,"");rebuild();queue();
    }
    private void rebuild(){revision=AtlasClient.revision;nucleusFilter=Math.min(nucleusFilter,AtlasClient.rules.nuclei().size());visible=AtlasClient.points.stream().filter(p->filter==0||p.kind()==0).filter(p->nucleusFilter==0||AtlasClient.nucleus(p).map(n->n.order()==nucleusFilter).orElse(false)).sorted(Comparator.comparingInt((AtlasPoint p)->AtlasClient.nucleus(p).map(n->n.order()).orElse(0)).thenComparing(AtlasPoint::name)).toList();page=Math.min(page,Math.max(0,(visible.size()-1)/7));if(selected!=null){UUID id=selected.id();selected=visible.stream().filter(p->p.id().equals(id)).findFirst().orElse(null);}if(nucleusButton!=null)nucleusButton.setMessage(HubTheme.component(nucleusFilter==0?"TODOS OS NÚCLEOS":nucleusLabel(AtlasClient.rules.nuclei().get(nucleusFilter-1))));}
    private String nucleusLabel(br.com.drakomanico.core.atlas.NucleusRules.Nucleus n){return new String[]{"I","II","III","IV","V","VI","VII","VIII","IX","X"}[n.order()-1]+" · Nv. "+n.min()+"–"+n.max();}
    private int icon(AtlasPoint point){return point.kind()==1?RuneIcons.LEGACY:point.kind()==2?RuneIcons.RIFT:point.kind()==3?RuneIcons.COMBAT:RuneIcons.RELIC;}
    private void queue(){dirty=true;requestAt=net.minecraft.Util.getMillis()+300;releaseTexture();}
    private void releaseTexture(){if(texture!=null){minecraft.getTextureManager().release(texture);texture=null;}}
    @Override public void tick(){if(revision!=AtlasClient.revision)rebuild();remove.active=selected!=null&&selected.kind()==0;
        personalButton.setMessage(HubTheme.component(filter==0?"TODOS OS PONTOS":"SÓ MEUS MARCOS"));personalButton.selected(filter==1);nucleusButton.selected(nucleusFilter>0);
        previous.active=page>0;next.active=(page+1)*7<visible.size();zoomIn.active=chunks!=16;zoomOut.active=chunks!=32;
        if(dirty&&!inFlight&&net.minecraft.Util.getMillis()>=requestAt){dirty=false;if(!OptionalLibraries.maps()){tileStatus="JourneyMap indisponível";return;}tileStatus="Lendo regiões cartografadas…";inFlight=true;int generation=++requestGeneration;var requestedDimension=dimension;int requestedX=centerX,requestedZ=centerZ,requestedChunks=chunks;
            try{OptionalLibraries.tile(dimension,centerX,centerZ,chunks,image->minecraft.execute(()->receive(image,generation,requestedDimension,requestedX,requestedZ,requestedChunks)));}catch(RuntimeException ex){inFlight=false;tileStatus="Cartografia indisponível";br.com.drakomanico.core.DrakomanicoCore.LOGGER.warn("Atlas request failed: {}",ex.toString());}
        }
    }
    private void receive(NativeImage image,int generation,ResourceKey<Level> requestedDimension,int requestedX,int requestedZ,int requestedChunks){
        if(closed||generation!=requestGeneration||minecraft.screen!=this||minecraft.level==null){if(image!=null)image.close();return;}inFlight=false;
        if(!requestedDimension.equals(dimension)||requestedX!=centerX||requestedZ!=centerZ||requestedChunks!=chunks){if(image!=null)image.close();return;}
        releaseTexture();if(image==null){tileStatus="Região ainda sem cartografia";return;}textureWidth=image.getWidth();textureHeight=image.getHeight();texture=minecraft.getTextureManager().register("drako_atlas",new DynamicTexture(image));tileStatus="Terreno registrado pelo JourneyMap";
    }
    @Override public void removed(){closed=true;inFlight=false;requestGeneration++;releaseTexture();super.removed();}
    private int px(int worldX){return x+MAP_X+(int)Math.round((worldX-(centerX-chunks/2)*16)/(chunks*16.0)*MAP_SIZE);}
    private int pz(int worldZ){return y+MAP_Y+(int)Math.round((worldZ-(centerZ-chunks/2)*16)/(chunks*16.0)*MAP_SIZE);}
    @Override protected void drawPage(GuiGraphics g,int mx,int my,float partial){HubTheme.panel(g,x+14,y+78,155,279,"PONTOS DE INTERESSE");HubTheme.panel(g,x+173,y+78,252,279,"ATLAS DA RUPTURA");HubTheme.panel(g,x+435,y+78,171,279,"DESTINO");
        g.fill(x+MAP_X,y+MAP_Y,x+MAP_X+MAP_SIZE,y+MAP_Y+MAP_SIZE,0xff121115);
        for(int line=0;line<MAP_SIZE;line+=24){g.hLine(x+MAP_X,x+MAP_X+MAP_SIZE-1,y+MAP_Y+line,0x183c3032);g.vLine(x+MAP_X+line,y+MAP_Y,y+MAP_Y+MAP_SIZE-1,0x183c3032);}
        if(texture!=null){com.mojang.blaze3d.systems.RenderSystem.enableBlend();g.blit(texture,x+MAP_X,y+MAP_Y,MAP_SIZE,MAP_SIZE,0,0,textureWidth,textureHeight,textureWidth,textureHeight);}else {RuneIcons.sky(g,x+MAP_X+8,y+MAP_Y+8,224);HubTheme.text(g,"Sem imagem cartográfica",x+MAP_X+33,y+MAP_Y+112,DrakoTheme.MUTED);}
        g.enableScissor(Math.round((x+MAP_X)*layout.scale()),Math.round((y+MAP_Y)*layout.scale()),Math.round((x+MAP_X+MAP_SIZE)*layout.scale()),Math.round((y+MAP_Y+MAP_SIZE)*layout.scale()));
        if(selected!=null&&selected.dimension().equals(minecraft.level.dimension().location().toString())&&dimension.equals(minecraft.level.dimension()))HubTheme.line(g,px(minecraft.player.getBlockX()),pz(minecraft.player.getBlockZ()),px(selected.x()),pz(selected.z()),0xffbc735e);
        for(var p:visible)if(p.dimension().equals(dimension.location().toString())){int sx=px(p.x()),sz=pz(p.z());RuneIcons.node(g,icon(p),sx,sz,13,p==selected?DrakoTheme.GOLD:DrakoTheme.RED,p==selected);}
        if(dimension.equals(minecraft.level.dimension())){int sx=px(minecraft.player.getBlockX()),sz=pz(minecraft.player.getBlockZ());drawPlayer(g,sx,sz,minecraft.player.getYRot());}
        g.disableScissor();HubTheme.text(g,"N",x+MAP_X+MAP_SIZE-10,y+MAP_Y+5,DrakoTheme.GOLD);
        for(int i=page*7;i<Math.min(visible.size(),page*7+7);i++){var p=visible.get(i);int py=y+158+i%7*22;g.fill(x+24,py-2,x+158,py+18,p==selected?0xff512031:0xff1a121b);RuneIcons.draw(g,icon(p),x+27,py+1,12,DrakoTheme.GOLD);String prefix=AtlasClient.nucleus(p).map(n->n.order()+" · ").orElse("");HubTheme.text(g,HubTheme.fit(prefix+p.name(),106),x+43,py+3,DrakoTheme.TEXT);}
        HubTheme.text(g,(page+1)+" / "+Math.max(1,(visible.size()+6)/7),x+70,y+326,DrakoTheme.MUTED);
        if(visible.isEmpty()){
            RuneIcons.draw(g,RuneIcons.RELIC,x+77,y+176,26,DrakoTheme.GOLD);
            HubTheme.text(g,HubTheme.fit("Nenhum ponto neste filtro",125),x+27,y+216,DrakoTheme.TEXT);
            int ty=y+239;for(var line:font.split(HubTheme.component("Explore para descobrir locais ou crie um marco pessoal à direita."),125)){g.drawString(font,line,x+28,ty,WorkshopTheme.MUTED,false);ty+=12;}
        }
        HubTheme.text(g,HubTheme.fit(visible.size()+" locais · área "+(chunks*16)+" × "+(chunks*16)+" m",235),x+MAP_X+3,y+347,WorkshopTheme.MUTED);
        if(selected!=null){int ty=y+108;for(var line:font.split(HubTheme.component(selected.name()),142)){g.drawString(font,line,x+452,ty,DrakoTheme.GOLD,false);ty+=12;if(ty>y+132)break;}HubTheme.text(g,selected.x()+", "+selected.y()+", "+selected.z(),x+452,y+150,DrakoTheme.TEXT);HubTheme.text(g,HubTheme.fit(selected.dimension(),141),x+452,y+166,DrakoTheme.MUTED);if(selected.dimension().equals(minecraft.level.dimension().location().toString())){double distance=Math.hypot(selected.x()-minecraft.player.getX(),selected.z()-minecraft.player.getZ());HubTheme.text(g,String.format(Locale.ROOT,"%.0f m · distância horizontal",distance),x+452,y+184,DrakoTheme.MUTED);}}
        else {RuneIcons.draw(g,RuneIcons.MOVE,x+510,y+108,24,DrakoTheme.GOLD);HubTheme.text(g,HubTheme.fit("Escolha seu destino",145),x+452,y+146,DrakoTheme.TEXT);HubTheme.text(g,HubTheme.fit("Selecione na lista ou mapa.",145),x+452,y+165,WorkshopTheme.MUTED);HubTheme.text(g,HubTheme.fit("Arraste o mapa para explorar.",145),x+452,y+184,WorkshopTheme.MUTED);}
        if(selected!=null&&!selected.dimension().equals(minecraft.level.dimension().location().toString()))HubTheme.text(g,HubTheme.fit("Destino em outra dimensão",145),x+452,y+184,DrakoTheme.GOLD);
        if(selected!=null)AtlasClient.nucleus(selected).ifPresent(n->HubTheme.text(g,nucleusLabel(n)+" · recomendado",x+452,y+199,DrakoTheme.GOLD));
        String hint=selected!=null?"Trajeto em linha reta · Sem teletransporte · Adapte o caminho ao terreno":nucleusFilter>0?AtlasClient.rules.nuclei().get(nucleusFilter-1).name()+" · Locais descobertos":dimensionLabel+" · "+tileStatus;
        HubTheme.hint(g,AtlasClient.notice.isBlank()?hint:AtlasClient.notice,x+20,y+358,578);
        if(dimension.equals(minecraft.level.dimension())&&overPlayer(mx,my))HubTheme.text(g,"Você · clique para centralizar",x+MAP_X+8,y+MAP_Y+MAP_SIZE-12,DrakoTheme.GOLD);
    }
    private void drawPlayer(GuiGraphics g,int sx,int sy,float yaw){
        g.pose().pushPose();g.pose().translate(sx,sy,0);g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(yaw+180));
        // Arrow nose follows Minecraft yaw: 0 south, 90 west, 180 north, -90 east.
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(PLAYER_POINTER,-9,-9,18,18,0,0,64,64,64,64);
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        g.pose().popPose();
    }
    private boolean overPlayer(double mx,double my){int sx=px(minecraft.player.getBlockX()),sz=pz(minecraft.player.getBlockZ());return mx>=x+MAP_X&&mx<x+MAP_X+MAP_SIZE&&my>=y+MAP_Y&&my<y+MAP_Y+MAP_SIZE&&Math.abs(mx-sx)<=9&&Math.abs(my-sz)<=9;}
    private void selectPoint(AtlasPoint point){selected=point;dimension=ResourceKey.create(Registries.DIMENSION,new ResourceLocation(point.dimension()));dimensionLabel=point.dimension();centerX=Math.floorDiv(point.x(),16);centerZ=Math.floorDiv(point.z(),16);queue();}
    @Override public boolean keyPressed(int key,int scan,int modifiers){if(ClientEvents.ATLAS.matches(key,scan)&&!markerName.isFocused()){onClose();return true;}return super.keyPressed(key,scan,modifiers);}
    @Override public boolean mouseClicked(double mx,double my,int b){dragging=false;if(super.mouseClicked(mx,my,b))return true;if(b!=0)return false;double logicalX=mx/layout.scale(),logicalY=my/layout.scale(),vx=logicalX-x,vy=logicalY-y;if(vx>=24&&vx<158&&vy>=156&&vy<310){int index=page*7+(int)(vy-156)/22;if(index<visible.size()){selectPoint(visible.get(index));return true;}}if(vx>=MAP_X&&vx<MAP_X+MAP_SIZE&&vy>=MAP_Y&&vy<MAP_Y+MAP_SIZE){
        if(dimension.equals(minecraft.level.dimension())&&overPlayer(logicalX,logicalY)){centerX=minecraft.player.chunkPosition().x;centerZ=minecraft.player.chunkPosition().z;queue();return true;}
        for(var point:visible)if(point.dimension().equals(dimension.location().toString())&&Math.abs(logicalX-px(point.x()))<=8&&Math.abs(logicalY-pz(point.z()))<=8){selectPoint(point);return true;}
        dragging=true;dragX=dragZ=0;return true;}return false;}
    @Override public boolean mouseReleased(double mx,double my,int b){dragging=false;return super.mouseReleased(mx,my,b);}
    @Override public boolean mouseDragged(double mx,double my,int b,double dx,double dy){if(b==0&&dragging){dragX+=dx/layout.scale()*chunks/MAP_SIZE;dragZ+=dy/layout.scale()*chunks/MAP_SIZE;int sx=(int)dragX,sz=(int)dragZ;if(sx!=0||sz!=0){centerX=Math.max(-1874980,Math.min(1874980,centerX-sx));centerZ=Math.max(-1874980,Math.min(1874980,centerZ-sz));dragX-=sx;dragZ-=sz;queue();}return true;}return super.mouseDragged(mx,my,b,dx,dy);}
}
