package br.com.drakomanico.core.client;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.*;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.*;

/** Fixed, opt-in, disposable-world native UI review. No OS inputs, rebinding or rewards. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class GuideReview {
    private static final boolean ENABLED=Boolean.getBoolean("drako.guide.review");
    private static int tick,at;private static String last="",pending="";
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(!ENABLED||e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();var server=mc.getSingleplayerServer();
        if(!mc.gameDirectory.toPath().getFileName().toString().equals("guide-review-client")||server==null||mc.player==null||!server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString().equals("DRAKO-GUIDE-023"))return;
        tick++;if(tick%20!=0)return;
        try{
            var path=mc.gameDirectory.toPath().resolve("guide-scene.txt");if(!Files.isRegularFile(path))return;String cmd=Files.readString(path).trim();
            if(cmd.equals(last)||!cmd.matches("(pet|pet-last|mount|forge|starter|controls|move|empty|clear|preview|keys|return):[23]|quit"))return;
            last=cmd;if(cmd.equals("quit")){mc.stop();return;}
            int gui=Integer.parseInt(cmd.substring(cmd.length()-1));mc.options.guiScale().set(gui);mc.resizeDisplay();String scene=cmd.split(":")[0];
            if(scene.equals("return")){if(mc.screen instanceof ControlsHubScreen)mc.screen.onClose();}
            else if(scene.equals("keys")){press(mc,"TECLAS");}
            else if(scene.equals("clear")){press(mc,"LIMPAR BUSCA E FILTRO");}
            else if(java.util.Set.of("controls","move","empty","preview").contains(scene)){
                mc.setScreen(new ControlsHubScreen(new TutorialsScreen("register_pet",-1)));
                if(scene.equals("move"))press(mc,"Movimentação");
                if(scene.equals("empty"))for(var child:mc.screen.children())if(child instanceof EditBox box)box.setValue("zz_sem_acao_023");
                if(scene.equals("preview"))press(mc,"PERFIL SUGERIDO");
            }else{
                mc.setScreen(new TutorialsScreen(switch(scene){case "mount"->"register_mount";case "forge"->"gear";case "starter"->"starter";default->"register_pet";},-1));
                if(scene.equals("pet-last"))press(mc,"5");if(scene.equals("mount"))press(mc,"4");
            }
            pending=cmd.replace(':','-');at=tick+60;
        }catch(Exception ex){DrakomanicoCore.LOGGER.warn("GUIDE REVIEW failed",ex);}
    }
    private static void press(Minecraft mc,String label){for(var child:mc.screen.children())if(child instanceof Button b&&b.visible&&b.active&&b.getMessage().getString().equals(label)){b.onPress();return;}throw new IllegalStateException("Native button unavailable: "+label);}
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){
        if(!ENABLED||e.phase!=TickEvent.Phase.END||pending.isEmpty()||tick<at)return;var mc=Minecraft.getInstance();String label=pending;pending="";
        String screenName=mc.screen.getClass().getSimpleName();Screenshot.grab(mc.gameDirectory,"guide-"+label+".png",mc.getMainRenderTarget(),m->DrakomanicoCore.LOGGER.info("GUIDE REVIEW screenshot {} screen={}",label,screenName));
        var widgets=new java.util.ArrayList<Object>();for(var child:mc.screen.children())if(child instanceof AbstractWidget b&&b.visible)widgets.add(java.util.Map.of("label",b.getMessage().getString(),"x",b.getX(),"y",b.getY(),"width",b.getWidth(),"height",b.getHeight(),"active",b.active));
        try{Files.writeString(mc.gameDirectory.toPath().resolve("guide-"+label+".json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(java.util.Map.of("screen",mc.screen.getClass().getSimpleName(),"widgets",widgets)));}catch(Exception ex){DrakomanicoCore.LOGGER.warn("Guide evidence write failed",ex);}
    }
    private GuideReview(){}
}
