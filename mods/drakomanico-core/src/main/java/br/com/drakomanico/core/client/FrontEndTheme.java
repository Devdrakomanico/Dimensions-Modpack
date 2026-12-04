package br.com.drakomanico.core.client;

import br.com.drakomanico.core.ClientConfig;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.List;
import java.util.function.Consumer;

/** Decorative layer only: original widgets, actions, pause rules and loading progress remain native. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class FrontEndTheme {
    private static final ResourceLocation MASCOT=new ResourceLocation("drakomanico_core","textures/gui/frontend/mascot.png");
    private static final java.util.Map<Screen,List<AbstractWidget>> titleControls=new java.util.WeakHashMap<>();
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void titleInit(ScreenEvent.Init.Post e){if(e.getScreen() instanceof TitleScreen)titleControls.remove(e.getScreen());}
    private static List<AbstractWidget> titleButtons(Screen s){var cached=titleControls.get(s);if(cached!=null&&cached.size()==5)return cached;var found=s.children().stream().filter(c->c instanceof Button).map(c->(AbstractWidget)c).filter(b->b.visible&&(b.getWidth()==174||b.getWidth()==84)).sorted(java.util.Comparator.comparingInt(AbstractWidget::getY).thenComparingInt(AbstractWidget::getX)).toList();if(found.size()==5)titleControls.put(s,found);return found;}
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void titleLayout(ScreenEvent.Render.Pre e){
        var s=e.getScreen();if(!(s instanceof TitleScreen)||!ClientConfig.FRONT_END_THEME.get())return;
        var buttons=titleButtons(s);if(buttons.size()!=5)return;
        int x=Math.round(s.width*.165f),w=Math.max(86,Math.round(s.width*.274f)),h=Math.max(10,Math.round(s.height*.058f)),gap=Math.max(2,Math.round(s.height*.015f)),y=Math.round(s.height*.61f);
        for(int i=0;i<5;i++){var b=buttons.get(i);boolean half=i>=3;b.setX(x+(i==4?(w+gap)/2:0));b.setY(y+Math.min(i,3)*(h+gap));b.setWidth(half?(w-gap)/2:w);b.setHeight(h);}
    }
    private static Screen previous;
    private static long entered,changed;
    private static int pose,oldPose;
    private static boolean registered,resourcesReady,loadingWarning;
    private static final java.util.Set<Screen> loadingScreens=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private FrontEndTheme(){}
    /** Optional FancyMenu public event bus; no linked third-party classes or modified JAR. */
    public static void registerLoading(){
        if(registered)return;registered=true;
        try{
            Class<?> bus=Class.forName("de.keksuccino.fancymenu.util.event.acara.EventHandler");
            Class<?> event=Class.forName("de.keksuccino.fancymenu.events.screen.RenderedScreenBackgroundEvent");
            var screen=event.getMethod("getScreen");var renderables=event.getMethod("getRenderables");
            Consumer<Object> listener=e->{try{
                Screen s=(Screen)screen.invoke(e);
                if(s.getClass().getName().equals("de.keksuccino.drippyloadingscreen.customization.DrippyOverlayScreen")&&loadingScreens.add(s)){
                    @SuppressWarnings("unchecked") var list=(List<net.minecraft.client.gui.components.Renderable>)renderables.invoke(e);
                    // Native renderable only, never a widget/hitbox. Fancy draws its backdrop before this list.
                    list.add((g,mx,my,partial)->renderLoading(g,s));
                }
            }catch(ReflectiveOperationException|RuntimeException ex){if(!loadingWarning){loadingWarning=true;DrakomanicoCore.LOGGER.warn("Loading decoration skipped; native progress preserved",ex);}}};
            bus.getMethod("registerListener",Consumer.class,Class.class).invoke(bus.getField("INSTANCE").get(null),listener,event);
        }catch(ReflectiveOperationException|LinkageError ex){DrakomanicoCore.LOGGER.info("Optional loading decoration unavailable; preserving native loading screen");}
    }
    private static void renderLoading(GuiGraphics g,Screen s){
        if(!resourcesReady||!ClientConfig.FRONT_END_THEME.get()||net.minecraft.client.renderer.GameRenderer.getPositionColorShader()==null||net.minecraft.client.renderer.GameRenderer.getRendertypeTextShader()==null)return;
        g.pose().pushPose();g.pose().translate(0,0,500);
        try{loading(g,s);}catch(RuntimeException ex){if(!loadingWarning){loadingWarning=true;DrakomanicoCore.LOGGER.warn("Loading decoration skipped; native progress preserved",ex);}}finally{g.pose().popPose();}
    }
    @SubscribeEvent public static void render(ScreenEvent.Render.Post e){
        Screen s=e.getScreen();if(!ClientConfig.FRONT_END_THEME.get()||(!(s instanceof TitleScreen)&&!(s instanceof PauseScreen)))return;
        e.getGuiGraphics().pose().pushPose();e.getGuiGraphics().pose().translate(0,0,500);
        try{decorate(e);}finally{e.getGuiGraphics().pose().popPose();}
    }
    private static void decorate(ScreenEvent.Render.Post e){
        Screen s=e.getScreen();
        resourcesReady=true;GuiGraphics g=e.getGuiGraphics();long now=Util.getMillis();
        if(previous!=s){previous=s;entered=now;pose=oldPose=0;changed=now;}
        List<AbstractWidget> widgets=s.children().stream().filter(x->x instanceof AbstractWidget).map(x->(AbstractWidget)x).filter(w->w.visible).toList();
        // This candidate's FancyMenu title has five authored native controls at 174/84px.
        // Fancy hides some other native widgets without setting AbstractWidget.visible=false.
        // Never redraw those hidden Realms/branding/editor widgets.
        List<AbstractWidget> buttons=s instanceof TitleScreen?titleButtons(s):widgets.stream().filter(w->w instanceof Button&&w.getWidth()>=60&&w.getHeight()>=16)
            .filter(w->!(s instanceof TitleScreen)||w.getWidth()==174||w.getWidth()==84).toList();
        for(AbstractWidget b:buttons){
            boolean focus=b.active&&(b.isFocused()||b.isMouseOver(e.getMouseX(),e.getMouseY()));
            WorkshopTheme.surface(g,b.getX(),b.getY(),b.getWidth(),b.getHeight());
            if(focus){g.fill(b.getX()+3,b.getY()+3,b.getX()+b.getWidth()-3,b.getY()+b.getHeight()-3,0x775f2749);g.hLine(b.getX()+5,b.getX()+b.getWidth()-6,b.getY()+b.getHeight()-3,0xffd5b67c);}
            if(s instanceof TitleScreen){float fs=b.getHeight()/20f;g.pose().pushPose();g.pose().translate(b.getX()+b.getWidth()/2f,b.getY()+(b.getHeight()-8*fs)/2,0);g.pose().scale(fs,fs,1);g.drawCenteredString(Minecraft.getInstance().font,HubTheme.component(HubTheme.fit(b.getMessage().getString(),(int)(b.getWidth()/fs)-12)),0,0,b.active?0xffeee1cc:0xff817887);g.pose().popPose();}
            else g.drawCenteredString(Minecraft.getInstance().font,HubTheme.component(HubTheme.fit(b.getMessage().getString(),b.getWidth()-12)),b.getX()+b.getWidth()/2,b.getY()+(b.getHeight()-8)/2,b.active?0xffeee1cc:0xff817887);
        }
        if(s instanceof TitleScreen&&!buttons.isEmpty()){
            int x=buttons.stream().mapToInt(AbstractWidget::getX).min().orElse(24);
            int y=Math.max(12,buttons.stream().mapToInt(AbstractWidget::getY).min().orElse(100)-Math.round(s.height*.245f));
            int bw=buttons.get(0).getWidth();float f=bw/174f;g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(f,f,1);brand(g,0,0,174,false);g.pose().popPose();
            if(ClientConfig.ANIMATE_UI.get())for(int i=0;i<12;i++){int px=(int)(s.width*(.52+(i*37%41)/100.0)),py=(int)(s.height*(.15+((now/55+i*23)%310)/1000.0));g.fill(px,py,px+1,py+2,i%3==0?0x99e9b563:0x887c55a5);}
        }
        if(!ClientConfig.MENU_COMPANION.get())return;
        int size=Math.min(180,Math.min(s.height-36,s.width/3));
        int x=s.width-size-12,y=s.height-size-20;
        // Entire sprite cell stays outside every actual widget (including mod-added controls).
        while(size>=80&&intersects(widgets,x,y,size)){size-=8;x=s.width-size-12;y=s.height-size-20;}
        if(size<80)return;
        int target=0;
        for(AbstractWidget b:buttons)if(b.active&&(b.isFocused()||b.isMouseOver(e.getMouseX(),e.getMouseY()))){
            int by=b.getY()+b.getHeight()/2;target=by<y+size/3?3:by>y+size*2/3?5:4;
            if(b.getMessage().getString().equals(net.minecraft.network.chat.Component.translatable("menu.quit").getString())||b.getMessage().getString().equals(net.minecraft.network.chat.Component.translatable("menu.disconnect").getString()))target=6;
            break;
        }
        boolean motion=ClientConfig.ANIMATE_UI.get();
        if(!motion)target=0;
        else if(target==0)target=now-entered<1000?2:(now%4700<130?1:0);
        if(target!=pose){oldPose=pose;pose=target;changed=now;}
        float mix=motion?Math.min(1,(now-changed)/140f):1;
        int breath=motion?(int)Math.round(Math.sin(now/650.0)):0;
        if(mix<1)sprite(g,oldPose,x,y+breath,size,1-mix);
        sprite(g,pose,x,y+breath,size,mix);
    }
    private static boolean intersects(List<AbstractWidget> ws,int x,int y,int size){return ws.stream().anyMatch(w->x<w.getX()+w.getWidth()+8&&x+size>w.getX()-8&&y<w.getY()+w.getHeight()+8&&y+size>w.getY()-8);}
    private static void brand(GuiGraphics g,int x,int y,int width,boolean centered){
        var f=Minecraft.getInstance().font;var title=HubTheme.heading("DIMENSIONAL");float scale=Math.min(2.0f,width/(float)f.width(title));
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(scale,scale,1);g.drawString(f,title,0,0,0xffe7c68b,false);g.pose().popPose();
        HubTheme.text(g,"Crônicas da Ruptura",x,y+25,0xffd2bdde);
        WorkshopTheme.divider(g,x,y+41,width);
        HubTheme.text(g,"por Drakomanico",x,y+49,0xffa69baa);
    }
    private static void loading(GuiGraphics g,Screen s){
        // Never consume a cached percentage or synthesize progress from elapsed time.
        int w=Math.min(210,s.width-36),x=(s.width-w)/2;
        brand(g,x,Math.max(12,s.height/9),w,true);
        // First loading animation is owned by the configured FancyMenu GIF, before Core textures are ready.
        FrontEndReview.loadingFrame(g,s);
    }
    static void sprite(GuiGraphics g,int index,int x,int y,int size,float alpha){
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();g.setColor(1,1,1,alpha);
        g.blit(MASCOT,x,y,size,size,(index%4)*256,(index/4)*256,256,256,1024,512);g.setColor(1,1,1,1);
    }
}
