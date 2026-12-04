package br.com.drakomanico.core.client;

import br.com.drakomanico.core.ClientConfig;
import br.com.drakomanico.core.DrakomanicoCore;
import java.lang.invoke.*;
import net.minecraft.world.entity.*;

/** Optional capture-only adapter, not a replacement renderer or a synthetic death effect. */
public final class EpicShatterBridge {
    private static MethodHandle capturing;private static boolean unavailable;private static long captures;
    private EpicShatterBridge(){}
    public static long captures(){return captures;}
    public static boolean useVanillaCapture(LivingEntity entity){
        if(!ClientConfig.SHATTER_CAPTURE.get()||unavailable)return false;
        var t=entity.getType();if(t!=EntityType.ZOMBIE&&t!=EntityType.HUSK&&t!=EntityType.DROWNED&&t!=EntityType.SKELETON&&t!=EntityType.STRAY&&t!=EntityType.WITHER_SKELETON)return false;
        try{if(capturing==null)capturing=MethodHandles.publicLookup().findStatic(Class.forName("dev.vitral.shatter.Fx"),"capturing",MethodType.methodType(boolean.class));if((boolean)capturing.invokeExact()){captures++;return true;}}
        catch(Throwable error){unavailable=true;DrakomanicoCore.LOGGER.warn("DRAKO capture-only shatter adapter disabled: {}",error.toString());}
        return false;
    }
}
