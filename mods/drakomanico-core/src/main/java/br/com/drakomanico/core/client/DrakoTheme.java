package br.com.drakomanico.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Native GUI geometry remains sharp at any UI scale; no text baked into textures. */
public final class DrakoTheme {
    private static final net.minecraft.resources.ResourceLocation FRAME=new net.minecraft.resources.ResourceLocation("drakomanico_core","textures/gui/frame.png");
    public static final int RED=0xffd9364d,GOLD=0xffe5c28d,TEXT=0xfff0e6dc,MUTED=0xffa99ba9;
    private DrakoTheme(){}
    public static void frame(GuiGraphics g,int x,int y,int w,int h){g.blit(FRAME,x,y,0,0,w,h,w,h);}
    public static void panel(GuiGraphics g,int x,int y,int w,int h){
        g.fill(x+4,y,x+w-4,y+h,0xed0d0a10);g.fill(x,y+4,x+w,y+h-4,0xed0d0a10);
        g.fillGradient(x+2,y+4,x+w-2,y+h-4,0xd827101d,0xf00b0c13);
        g.hLine(x+5,x+w-6,y,0xff71303d);g.hLine(x+5,x+w-6,y+h-1,0xff4d2834);
        g.vLine(x,y+5,y+h-6,0xff71303d);g.vLine(x+w-1,y+5,y+h-6,0xff4d2834);
        g.fill(x+3,y+2,x+25,y+3,RED);g.fill(x+w-25,y+2,x+w-3,y+3,RED);
        g.fill(x+1,y+3,x+3,y+15,RED);g.fill(x+w-3,y+h-15,x+w-1,y+h-3,RED);
    }
    public static void eye(GuiGraphics g,int x,int y){
        g.fill(x+2,y,x+7,y+1,RED);g.fill(x,y+1,x+9,y+4,RED);g.fill(x+2,y+4,x+7,y+5,RED);
        g.fill(x+4,y,x+5,y+5,0xff0a0710);g.fill(x+6,y+1,x+7,y+2,0xffffc2bb);
    }
    /** Thin crimson corners, no scaled illustration or baked text in the gameplay HUD. */
    public static void compactFrame(GuiGraphics g,int x,int y,int w,int h){
        g.fill(x+2,y+1,x+w-2,y+h-1,0xc90c0910);
        g.hLine(x+4,x+w-5,y,0xff71303d);g.hLine(x+4,x+w-5,y+h-1,0xff4d2834);
        g.vLine(x,y+4,y+h-5,0xff71303d);g.vLine(x+w-1,y+4,y+h-5,0xff4d2834);
        g.fill(x+1,y+1,x+4,y+3,RED);g.fill(x+w-4,y+h-3,x+w-1,y+h-1,RED);
        g.hLine(x+5,x+19,y+1,0xffb44a51);
    }
    public static void statusBar(GuiGraphics g,int x,int y,int w,int h,float value,float max,int color,String label,int textColor){
        bar(g,x,y,w,h,value,max,color);
        g.fill(x-2,y+2,x,y+h-2,RED);g.fill(x+w,y+2,x+w+2,y+h-2,RED);
        var font=Minecraft.getInstance().font;
        // Fit only long numeric labels; normal combat values retain full-size type.
        float scale=Math.min(1f,(float)(w-8)/Math.max(1,font.width(label)));
        g.pose().pushPose();g.pose().translate(x+w/2f,y+Math.round((h-font.lineHeight*scale)/2f),0);g.pose().scale(scale,scale,1);
        g.drawString(font,label,-font.width(label)/2,0,textColor,true);g.pose().popPose();
    }
    public static void bar(GuiGraphics g,int x,int y,int w,int h,float value,float max,int color){
        g.fill(x-1,y-1,x+w+1,y+h+1,0xff68323e);g.fill(x,y,x+w,y+h,0xff17101a);
        int filled=max>0?Math.round(w*Math.max(0,Math.min(1,value/max))):0;
        if(filled>0){g.fillGradient(x,y,x+filled,y+h,color,(color&0xff000000)|((color&0x00fefefe)>>1));g.hLine(x,x+filled-1,y,0x66ffffff);}
    }
    public static void text(GuiGraphics g,String s,int x,int y,int color){g.drawString(Minecraft.getInstance().font,s,x,y,color,false);}
}
