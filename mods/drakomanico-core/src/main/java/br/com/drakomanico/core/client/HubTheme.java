package br.com.drakomanico.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Shared authored chrome. Text/slots stay native; frame animation only while visible. */
public final class HubTheme {
    public static final int W=620,H=390;
    public static final ResourceLocation DISPLAY=new ResourceLocation("drakomanico_core","display"),BODY=new ResourceLocation("drakomanico_core","body");
    private static final ResourceLocation BG=new ResourceLocation("drakomanico_core","textures/gui/hub/background.png"),HEART=new ResourceLocation("drakomanico_core","textures/gui/hub/heart.png");
    private static final ResourceLocation METAL=new ResourceLocation("drakomanico_core","textures/gui/components/frame.png"),STONE=new ResourceLocation("drakomanico_core","textures/gui/refinement/slate.png"),SEAL=new ResourceLocation("drakomanico_core","textures/gui/refinement/seal.png");
    private HubTheme(){}
    public static void background(GuiGraphics g,int x,int y){
        g.blit(BG,x,y,W,H,0,0,1672,940,1672,940);
        var f=Minecraft.getInstance().font;
        g.pose().pushPose();g.pose().translate(x+W/2f,y+11,0);g.pose().scale(1.45f,1.45f,1);
        g.drawCenteredString(f,Component.literal("Drakomanico").withStyle(s->s.withFont(DISPLAY)),0,-2,DrakoTheme.GOLD);g.pose().popPose();
        g.drawCenteredString(f,component("C R Ô N I C A S   D A   R U P T U R A"),x+W/2,y+31,DrakoTheme.MUTED);
        if(br.com.drakomanico.core.ClientConfig.ANIMATE_UI.get()){
            long t=net.minecraft.Util.getMillis()/75;
            for(int i=0;i<10;i++){int px=x+12+(i*67)%595,py=y+H-12-(int)((t+i*17)%85);g.fill(px,py,px+1,py+2,0x887e2636);}
        }
    }
    public static void panel(GuiGraphics g,int x,int y,int w,int h,String title){
        WorkshopTheme.panel(g,x,y,w,h,title);
    }
    public static void material(GuiGraphics g,int x,int y,int w,int h){
        // Repeat bounded material samples; wide panels no longer stretch the grain.
        for(int ty=0;ty<h;ty+=64)for(int tx=0;tx<w;tx+=64){int tw=Math.min(64,w-tx),th=Math.min(64,h-ty);g.blit(STONE,x+tx,y+ty,tw,th,0,0,tw*2,th*2,128,128);}
    }
    /** Explicit nine-slice: source corners never stretch, transparent center never covers data. */
    public static void metal(GuiGraphics g,int x,int y,int w,int h,int border){
        int size=256,cut=50,b=Math.min(border,Math.min(w,h)/2);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        for(int row=0;row<3;row++)for(int col=0;col<3;col++){
            if(row==1&&col==1)continue;
            int sx=col==0?0:col==1?cut:size-cut,sy=row==0?0:row==1?cut:size-cut;
            int sw=col==1?size-2*cut:cut,sh=row==1?size-2*cut:cut;
            int dx=x+(col==0?0:col==1?b:w-b),dy=y+(row==0?0:row==1?b:h-b);
            int dw=col==1?w-2*b:b,dh=row==1?h-2*b:b;
            g.blit(METAL,dx,dy,dw,dh,sx,sy,sw,sh,size,size);
        }
    }
    public static Component component(String s){return Component.literal(s).withStyle(style->style.withFont(BODY));}
    public static Component heading(String s){return Component.literal(s).withStyle(style->style.withFont(DISPLAY));}
    public static void title(GuiGraphics g,String s,int x,int y,int color){g.drawString(Minecraft.getInstance().font,heading(s),x,y,color,false);}
    public static String fit(String s,int width){var font=Minecraft.getInstance().font;if(font.width(component(s))<=width)return s;if(font.width(component("…"))>width)return "";String out=s;while(!out.isEmpty()&&font.width(component(out+"…"))>width)out=out.substring(0,out.offsetByCodePoints(out.length(),-1));return out+"…";}
    public static void keycap(GuiGraphics g,String label,int x,int y,int w){g.fill(x,y+1,x+w,y+16,0xff06050a);g.fillGradient(x,y,x+w,y+14,0xff3b3038,0xff16121a);g.hLine(x+2,x+w-3,y,0xffb2946a);g.hLine(x+2,x+w-3,y+14,0xff584351);g.drawCenteredString(Minecraft.getInstance().font,component(fit(label,w-8)),x+w/2,y+3,DrakoTheme.TEXT);}
    public static void resource(GuiGraphics g,int x,int y,int w,int h,float value,float max,int color){g.fill(x-2,y-2,x+w+2,y+h+2,0xff09070c);g.hLine(x-1,x+w,y-1,0xff97764f);g.hLine(x-1,x+w,y+h,0xff33232d);g.fill(x,y,x+w,y+h,0xff18101b);int fill=max>0?Math.round(w*Math.max(0,Math.min(1,value/max))):0;if(fill>0){g.fillGradient(x,y,x+fill,y+h,color,(color&0xff000000)|((color&0x00fefefe)>>1));g.hLine(x,x+fill-1,y,0x70ffffff);}}
    public static String slotLabel(String id){String key="curios.identifier."+id,value=Component.translatable(key).getString();if(!value.equals(key))return value;return switch(id){case "back"->"Costas";case "hands"->"Mãos";case "trinkets"->"Relíquias";case "spellbook"->"Grimório";default->id.substring(0,1).toUpperCase(java.util.Locale.ROOT)+id.substring(1).replace('_',' ');};}
    public static void text(GuiGraphics g,String s,int x,int y,int color){g.drawString(Minecraft.getInstance().font,component(s),x,y,color,false);}
    /** Quiet information lane: ornamental background must not cross small help text. */
    public static void hint(GuiGraphics g,String value,int x,int y,int width){
        g.fill(x-2,y,x+width+2,y+16,0xf2100d14);g.hLine(x,x+width-1,y,0xff3c2934);text(g,fit(value,width-8),x+4,y+4,DrakoTheme.TEXT);
    }
    public static void slot(GuiGraphics g,int x,int y,boolean accessory){compactSlot(g,x,y,false);if(accessory)g.hLine(x-1,x+16,y-1,0xffad88b4);}
    /** Vanilla containers have an 18px pitch; their frames must not exceed that pitch. */
    public static void compactSlot(GuiGraphics g,int x,int y,boolean result){
        g.fill(x-1,y-1,x+17,y+17,0xff09070b);g.fillGradient(x,y,x+16,y+16,0xff100b12,0xff241a21);
        g.hLine(x-1,x+16,y-1,result?DrakoTheme.GOLD:0xff84684e);g.vLine(x-1,y-1,y+16,0xff605348);
        g.hLine(x,x+16,y+16,0xff392935);g.vLine(x+16,y,y+16,0xff392935);
        if(result)g.renderOutline(x-2,y-2,20,20,0xffb28b58);
    }
    public static void slotHover(GuiGraphics g,int x,int y){g.fill(x,y,x+16,y+16,0x25ddb36f);g.renderOutline(x,y,16,16,0xffd6b27b);}
    public static void diamond(GuiGraphics g,int x,int y,int r,int color){for(int i=-r;i<=r;i++)g.hLine(x-r+Math.abs(i),x+r-Math.abs(i),y+i,color);}
    public static void line(GuiGraphics g,int x1,int y1,int x2,int y2,int color){int dx=x2-x1,dy=y2-y1;g.pose().pushPose();g.pose().translate(x1,y1,0);g.pose().mulPose(com.mojang.math.Axis.ZP.rotation((float)Math.atan2(dy,dx)));g.fill(0,0,(int)Math.ceil(Math.hypot(dx,dy)),1,color);g.pose().popPose();}
    public static void heart(GuiGraphics g,int x,int y,int size){
        int t=br.com.drakomanico.core.ClientConfig.ANIMATE_UI.get()?(int)(net.minecraft.Util.getMillis()/150%16):4,frame=t<9?t:16-t;
        g.flush();com.mojang.blaze3d.systems.RenderSystem.enableBlend();com.mojang.blaze3d.systems.RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA,com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
        g.blit(HEART,x,y,size,size,0,frame*128,128,128,128,1152);
        g.flush();com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
    }
    /** Reusable image_gen crest. PNG atlas is cached by the resource manager, never decoded per frame. */
    public static void seal(GuiGraphics g,int x,int y,int size,boolean animate){
        int frame=animate&&br.com.drakomanico.core.ClientConfig.ANIMATE_UI.get()?(int)(net.minecraft.Util.getMillis()/200%8):2;
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();g.blit(SEAL,x,y,size,size,0,frame*128,128,128,128,1024);
    }
    public static final class RuneButton extends Button {
        private boolean selected;
        private float glow;private long lastFrame,pressedUntil;private int emblem=-1;
        public RuneButton(int x,int y,int w,int h,String label,OnPress action){super(x,y,w,h,component(label),action,DEFAULT_NARRATION);}
        @Override public void setMessage(Component value){if(!getMessage().getString().equals(value.getString()))super.setMessage(component(value.getString()));}
        public RuneButton selected(boolean value){selected=value;return this;}
        public RuneButton emblem(int value){emblem=value;return this;}
        @Override public void onClick(double x,double y){pressedUntil=net.minecraft.Util.getMillis()+100;super.onClick(x,y);}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
            boolean hover=isHovered(),focus=isFocused(),hot=(hover||focus)&&active;int color=active?(selected?0xffb39464:hot?0xffb75d68:0xff65434e):0xff38313a;
            long now=net.minecraft.Util.getMillis();float step=Math.min(1,(now-lastFrame)/130f);lastFrame=now;
            glow=br.com.drakomanico.core.ClientConfig.ANIMATE_UI.get()?glow+((hot&&active?1:0)-glow)*step:(hot&&active?1:0);
            g.fill(getX()+1,getY()+2,getX()+width+1,getY()+height+2,0x99000000);
            g.fill(getX(),getY(),getX()+width,getY()+height,color);g.fillGradient(getX()+1,getY()+1,getX()+width-1,getY()+height-1,selected?0xff491b29:hot?0xff33202b:0xff20171e,0xff100d13);
            if(glow>0.01f)g.fillGradient(getX()+2,getY()+2,getX()+width-2,getY()+height-2,((int)(glow*65)<<24)|0x00c92b42,0x00000000);
            WorkshopTheme.frame(g,getX()-1,getY()-1,width+2,height+2,Math.min(5,height/3));
            if(emblem>=0)RuneIcons.draw(g,emblem,getX()+5,getY()+(height-14)/2,14,active?DrakoTheme.GOLD:DrakoTheme.MUTED);
            g.drawCenteredString(Minecraft.getInstance().font,getMessage(),getX()+width/2+(emblem>=0?5:0),getY()+(height-8)/2+(now<pressedUntil?1:0),active?(hot?0xffffdfac:DrakoTheme.TEXT):DrakoTheme.MUTED);
            if(selected){g.hLine(getX()+7,getX()+width-8,getY()+height-3,DrakoTheme.GOLD);diamond(g,getX()+5,getY()+height/2,2,DrakoTheme.GOLD);}
            if(focus&&active){g.renderOutline(getX()+3,getY()+3,width-6,height-6,0xffefd7a1);}
            else if(hover&&active)g.hLine(getX()+7,getX()+width-8,getY()+2,0xffdd9599);
            if(!active){g.hLine(getX()+width/2-4,getX()+width/2+4,getY()+height-3,DrakoTheme.MUTED);}
        }
    }
}
