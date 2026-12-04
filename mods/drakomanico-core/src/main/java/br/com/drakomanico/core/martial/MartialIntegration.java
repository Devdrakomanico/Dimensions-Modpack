package br.com.drakomanico.core.martial;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import br.com.drakomanico.core.DrakomanicoCore;

/** No optional class signatures here: the Core also boots without the martial addons. */
public final class MartialIntegration {
    private MartialIntegration(){}
    public static boolean available(){
        return version("epicfight","20.14.17") && version("zenitharts","0.1.1") && version("ef_weapon_extended","1.0.0");
    }
    private static boolean version(String id,String version){
        return ModList.get().getModContainerById(id).map(c->c.getModInfo().getVersion().toString().equals(version)).orElse(false);
    }
    public static void register(IEventBus bus){
        if(!available())return;
        try{Class.forName("br.com.drakomanico.core.martial.ZenithGloveAdapter").getMethod("register",IEventBus.class).invoke(null,bus);}
        catch(ReflectiveOperationException|LinkageError e){throw new IllegalStateException("Pinned martial adapter could not register",e);}
        DrakomanicoCore.LOGGER.info("DRAKO MARTIAL: learned/equipped Zenith style adapter registered; item mapping requires the companion datapack");
    }
}
