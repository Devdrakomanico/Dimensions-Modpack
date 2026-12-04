package br.com.drakomanico.core.client;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.fml.ModList;

/** Optional read-only public config adapter. No mixins, asset copies or mutation of Ares internals. */
public final class AresHudBridge {
    private static boolean checked,failed,ready;
    private static int ticks;
    private static Method loaded;
    private static Constructor<?> editor;
    private AresHudBridge(){}
    public static void tick(){
        if(ticks++%10!=0)return;
        if(!br.com.drakomanico.core.ClientConfig.INTEGRATE_ARES.get()){ready=false;return;}
        if(!checked){checked=true;if(!ModList.get().isLoaded("ares_hud"))return;
            try{loaded=Class.forName("com.super_awesome_baby.ares_hud.client.config.HudConfig").getMethod("isConfigLoaded");
                editor=Class.forName("com.super_awesome_baby.ares_hud.client.gui.screen.config.AresUISetupScreen").getConstructor(Screen.class);
            }catch(ReflectiveOperationException|LinkageError e){disable(e);}
        }
        if(loaded==null||failed){ready=false;return;}
        try{boolean wasReady=ready;ready=Boolean.TRUE.equals(loaded.invoke(null));if(ready&&!wasReady)br.com.drakomanico.core.DrakomanicoCore.LOGGER.info("DRAKO ARES: combat HUD delegated; Core identity and Legacy XP retained");}catch(ReflectiveOperationException|LinkageError|RuntimeException e){disable(e);}
    }
    private static void disable(Throwable error){failed=true;ready=false;br.com.drakomanico.core.DrakomanicoCore.LOGGER.warn("DRAKO ARES: adapter unavailable; original Core HUD retained: {}",error.toString());}
    public static boolean active(){return ready;}
    public static void clear(){ready=false;ticks=0;}
    public static boolean openEditor(Screen parent){
        if(!ready||editor==null)return false;
        try{Minecraft.getInstance().setScreen((Screen)editor.newInstance(parent));return true;}
        catch(ReflectiveOperationException|LinkageError|RuntimeException e){editor=null;br.com.drakomanico.core.DrakomanicoCore.LOGGER.warn("DRAKO ARES: editor could not be opened; combat delegation unchanged: {}",e.toString());return false;}
    }
}
