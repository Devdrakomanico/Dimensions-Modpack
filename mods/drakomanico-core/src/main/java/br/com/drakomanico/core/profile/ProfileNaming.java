package br.com.drakomanico.core.profile;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import br.com.drakomanico.core.*;

/** One existing character per owner/save; naming never replaces its identity or progression. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class ProfileNaming {
    private static final Map<UUID,Integer> requests=new HashMap<>();
    public record Result(boolean accepted,String name,String message){}
    public static Result save(ServerPlayer p,String name){
        if(!p.server.isSameThread())throw new IllegalStateException("Nome exige servidor");
        int tick=p.server.getTickCount();var last=requests.get(p.getUUID());
        if(last!=null&&tick-last<20)return new Result(false,"","Aguarde um instante antes de salvar novamente.");
        requests.put(p.getUUID(),tick);
        try{
            // Validate before initializing even a new owner's slot.
            var validated=CharacterProfile.create(p.getUUID(),name);
            var store=ProfileStore.get(p.server);store.getOrCreate(p.getUUID(),validated.name());
            var profile=store.rename(p.getUUID(),validated.name());p.server.overworld().getDataStorage().save();
            br.com.drakomanico.core.starter.IntroService.confirmName(p);RpgSystem.refresh(p,true);return new Result(true,profile.name(),"Personagem salvo neste mundo.");
        }catch(IllegalArgumentException|IllegalStateException error){return new Result(false,"",error.getMessage());}
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){requests.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stop(ServerStoppedEvent e){requests.clear();}
}
