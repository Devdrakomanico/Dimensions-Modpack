package br.com.drakomanico.core.client;

import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.*;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.*;

/** Opt-in workspace lab only. Fixed scenes, native widgets/framebuffer; never OS key/mouse input. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class FrontEndReview {
    private static final boolean ENABLED=Boolean.getBoolean("drako.frontend.review");
    private static String last="",pending="";private static int tick,at,loads,burst,burstAt;private static long loadAt;private static boolean loading;
    private static boolean allowed(){return ENABLED&&Minecraft.getInstance().gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().equals("front-end-review-client");}
    private static boolean destinationsAllowed(){
        var mc=Minecraft.getInstance();
        return Boolean.getBoolean("drako.destinations.review") && mc.level==null
            && mc.gameDirectory.toPath().toAbsolutePath().normalize().getFileName().toString().equals("destinations-050-review-client");
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if((!allowed()&&!destinationsAllowed())||e.phase!=TickEvent.Phase.END)return;tick++;
        var mc=Minecraft.getInstance();if(tick%20!=0||mc.getOverlay()!=null)return;
        try{
            Path file=mc.gameDirectory.toPath().resolve("front-end-scene.txt");if(!Files.isRegularFile(file))return;
            String cmd=Files.readString(file).trim();
            if(destinationsAllowed()){
                if(cmd.equals(last))return;
                if(cmd.equals("quit")){last=cmd;mc.stop();return;}
                if(!cmd.matches("nether:[23]")||(!(mc.screen instanceof TitleScreen)&&!(mc.screen instanceof WorldsGuideScreen)))return;
                last=cmd;mc.options.guiScale().set(Integer.parseInt(cmd.substring(cmd.length()-1)));mc.resizeDisplay();
                var guide=new WorldsGuideScreen(new TitleScreen(false));mc.setScreen(guide);
                var card=guide.children().stream().filter(w->w instanceof net.minecraft.client.gui.components.Button b
                    && b.getMessage().getString().equals("NETHER")).findFirst().orElseThrow();
                ((net.minecraft.client.gui.components.Button)card).onPress();
                pending="destinations-"+cmd.replace(':','-');at=tick+12;return;
            }
            if(cmd.equals(last)||!cmd.matches("(title|focus|static|hidden|pause|motion):[23]|reload|quit"))return;
            if(cmd.equals("quit")){last=cmd;mc.stop();return;}
            if(cmd.equals("reload")){last=cmd;loading=true;loads=0;loadAt=Util.getMillis();mc.reloadResourcePacks();return;}
            boolean pause=cmd.startsWith("pause");
            if(pause){var server=mc.getSingleplayerServer();if(server==null||mc.player==null||!server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("DRAKO-FRONT-END-022"))return;}
            else if(mc.level!=null)return;
            last=cmd;int scale=Integer.parseInt(cmd.substring(cmd.length()-1));mc.options.guiScale().set(scale);mc.resizeDisplay();
            br.com.drakomanico.core.ClientConfig.ANIMATE_UI.set(!cmd.startsWith("static"));
            br.com.drakomanico.core.ClientConfig.MENU_COMPANION.set(!cmd.startsWith("hidden"));
            mc.setScreen(pause?new PauseScreen(true):new TitleScreen(false));
            if(cmd.startsWith("motion")){burst=24;burstAt=tick+60;}
            if(cmd.startsWith("focus"))for(var child:mc.screen.children())if(child instanceof net.minecraft.client.gui.components.Button b&&b.visible&&b.active&&b.getWidth()>100){mc.screen.setFocused(b);break;}
            pending=cmd.replace(':','-');at=tick+60;
        }catch(Exception ex){DrakomanicoCore.LOGGER.warn("FRONT END REVIEW {}",ex.toString());}
    }
    static void loadingFrame(GuiGraphics g,Screen screen){
        if(allowed()&&loading&&loads<3&&Util.getMillis()-loadAt>350){pending="resource-reload-"+loads++;at=tick;loadAt=Util.getMillis();}
    }
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){
        if((!allowed()&&!destinationsAllowed())||e.phase!=TickEvent.Phase.END)return;
        var current=Minecraft.getInstance();
        if(burst>0&&tick>=burstAt&&current.screen instanceof TitleScreen){
            var buttons=current.screen.children().stream().filter(x->x instanceof net.minecraft.client.gui.components.Button).map(x->(net.minecraft.client.gui.components.Button)x).filter(x->x.visible&&x.active&&x.getWidth()>=60).toList();
            if(!buttons.isEmpty())current.screen.setFocused(buttons.get(((24-burst)/6)%buttons.size()));
            pending=String.format("motion-%02d",24-burst);at=tick;burst--;burstAt=tick+4;
        }
        if(pending.isEmpty()||tick<at)return;
        var mc=Minecraft.getInstance();String label=pending;pending="";
        Screenshot.grab(mc.gameDirectory,"front-end-"+label+".png",mc.getMainRenderTarget(),m->DrakomanicoCore.LOGGER.info("FRONT END REVIEW screenshot {}",label));
        if(mc.screen!=null){var widgets=new java.util.ArrayList<Object>();for(var child:mc.screen.children())if(child instanceof AbstractWidget b&&b.visible)widgets.add(java.util.Map.of("text",b.getMessage().getString(),"x",b.getX(),"y",b.getY(),"width",b.getWidth(),"height",b.getHeight(),"active",b.active,"focused",b.isFocused()));
            try{Files.writeString(mc.gameDirectory.toPath().resolve("front-end-"+label+".json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(java.util.Map.of("screen",mc.screen.getClass().getSimpleName(),"width",mc.screen.width,"height",mc.screen.height,"widgets",widgets)));}catch(Exception ex){DrakomanicoCore.LOGGER.warn("Review evidence failed",ex);}
        }
    }
    private FrontEndReview(){}
}
