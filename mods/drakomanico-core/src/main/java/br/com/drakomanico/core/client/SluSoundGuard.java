package br.com.drakomanico.core.client;
import br.com.drakomanico.core.*;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class SluSoundGuard {
    private static final ImpactSoundPolicy policy=new ImpactSoundPolicy();private static int traced;
    @SubscribeEvent public static void sound(PlaySoundEvent event){
        var mc=Minecraft.getInstance();var sound=event.getSound();if(sound==null||mc.player==null||!ClientConfig.SLU_SOUND_GUARD.get())return;
        String id=sound.getLocation().toString();boolean targeted=ImpactSoundPolicy.targeted(id);if(!targeted&&!id.equals("minecraft:entity.generic.explode"))return;
        double distance=mc.player.distanceToSqr(sound.getX(),sound.getY(),sound.getZ());
        boolean allowed=!targeted||sound.isRelative()||sound.isLooping()||policy.allow(id,sound.getX(),sound.getY(),sound.getZ(),distance,net.minecraft.Util.getMillis());
        if(traced<16){traced++;DrakomanicoCore.LOGGER.info("DRAKO SOUND: id={} source={} distance={} relative={} looping={} allowed={}",id,sound.getSource(),Math.round(Math.sqrt(distance)),sound.isRelative(),sound.isLooping(),allowed);}
        if(!allowed)event.setSound(null);
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){policy.clear();traced=0;}
}
