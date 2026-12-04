package br.com.drakomanico.core.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.systems.RenderSystem;

public final class RuneIcons {
    public static final int LIFE=0,MANA=1,VIGOR=2,XP=3,COMBAT=4,MAGIC=5,RELIC=6,LEGACY=7,RIFT=8,HELMET=9,CHEST=10,LEGS=11,BOOTS=12,SHIELD=13,DEX=14,SPIRIT=15,LOCK=16,MOUSE=17,KEY=18,ARMOR=19,STRENGTH=20,MOVE=21,RING=22,BAG=23;
    private static final ResourceLocation ATLAS=new ResourceLocation("drakomanico_core","textures/gui/components/icons.png"),NODE=new ResourceLocation("drakomanico_core","textures/gui/components/node.png"),SKY=new ResourceLocation("drakomanico_core","textures/gui/components/constellation.png");
    public static void draw(GuiGraphics g,int id,int x,int y,int size,int color){g.flush();RenderSystem.enableBlend();RenderSystem.setShaderColor((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,(color>>>24)/255f);g.blit(ATLAS,x,y,size,size,(id%8)*64,(id/8)*64,64,64,512,192);g.flush();RenderSystem.setShaderColor(1,1,1,1);}
    public static void node(GuiGraphics g,int id,int cx,int cy,int size,int color,boolean selected){
        g.flush();RenderSystem.enableBlend();RenderSystem.setShaderColor((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,1);g.blit(NODE,cx-size/2,cy-size/2,size,size,0,0,64,64,64,64);g.flush();RenderSystem.setShaderColor(1,1,1,1);if(id>=0)draw(g,id,cx-size/3,cy-size/3,size*2/3,color);if(selected)HubTheme.diamond(g,cx,cy+size/2+2,2,DrakoTheme.GOLD);
    }
    public static void sky(GuiGraphics g,int x,int y,int size){RenderSystem.enableBlend();g.blit(SKY,x,y,size,size,0,0,256,256,256,256);}
    private RuneIcons(){}
}
