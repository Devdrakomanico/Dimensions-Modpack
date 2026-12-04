package br.com.drakomanico.core.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
/** Quiet reusable surfaces. No runtime image decoding, hit boxes or gameplay state. */
public final class WorkshopTheme {
    public static final int MUTED=0xffb5aabd;
    private static final ResourceLocation FRAME=new ResourceLocation("drakomanico_core","textures/gui/workshop/frame.png"),EMBLEM=new ResourceLocation("drakomanico_core","textures/gui/workshop/emblem.png");
    private WorkshopTheme(){}
    public static void frame(GuiGraphics g,int x,int y,int w,int h,int border){
        if(w<2||h<2)return;
        int b=Math.min(border,Math.min(w,h)/2),cut=40,size=256;
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        for(int row=0;row<3;row++)for(int col=0;col<3;col++){
            if(row==1&&col==1)continue;
            int sx=col==0?0:col==1?cut:size-cut,sy=row==0?0:row==1?cut:size-cut;
            int sw=col==1?size-2*cut:cut,sh=row==1?size-2*cut:cut;
            int dx=x+(col==0?0:col==1?b:w-b),dy=y+(row==0?0:row==1?b:h-b),dw=col==1?w-2*b:b,dh=row==1?h-2*b:b;
            if(dw>0&&dh>0)g.blit(FRAME,dx,dy,dw,dh,sx,sy,sw,sh,size,size);
        }
    }
    public static void surface(GuiGraphics g,int x,int y,int w,int h){g.fill(x+1,y+2,x+w+1,y+h+2,0x88000000);g.fillGradient(x+2,y+2,x+w-2,y+h-2,0xff211b24,0xff100e14);frame(g,x,y,w,h,7);}
    public static void panel(GuiGraphics g,int x,int y,int w,int h,String title){surface(g,x,y,w,h);HubTheme.title(g,HubTheme.fit(title,w-30),x+14,y+7,DrakoTheme.GOLD);divider(g,x+14,y+19,w-28);}
    public static void divider(GuiGraphics g,int x,int y,int w){g.hLine(x,x+w-1,y,0xff4a3640);g.hLine(x,x+Math.min(24,w-1),y,0xff796047);}
    public static void caption(GuiGraphics g,String text,int x,int y){HubTheme.text(g,text,x,y,MUTED);}
    public static void note(GuiGraphics g,int x,int y,int w,String first,String second){g.fill(x,y,x+w,y+37,0xff20151c);g.fill(x,y,x+2,y+37,0xffa8505c);HubTheme.text(g,HubTheme.fit(first,w-14),x+7,y+6,0xffeed6bd);HubTheme.text(g,HubTheme.fit(second,w-14),x+7,y+21,MUTED);}
    public static void emblem(GuiGraphics g,int x,int y,int size){com.mojang.blaze3d.systems.RenderSystem.enableBlend();g.blit(EMBLEM,x,y,size,size,0,0,128,128,128,128);}
}
