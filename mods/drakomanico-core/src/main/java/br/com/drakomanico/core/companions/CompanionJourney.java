package br.com.drakomanico.core.companions;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import br.com.drakomanico.core.DrakomanicoCore;
/** Only online active companions advance. Fractional counters persist across recalls. */
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class CompanionJourney {
    private static final Map<UUID,Vec3> positions=new HashMap<>();
    public static void advance(ServerPlayer p,int ticks,boolean moving){
        if(!p.server.isSameThread())throw new IllegalStateException("Progresso exige servidor");
        var all=PetVaultRoster.read(p).entries();var journal=CompanionJournal.get(p.server);
        for(var e:all)if(e.summoned()&&!e.dead()&&!e.lost()&&PetVaultRoster.activeAlive(p,e.id())){
            var meta=journal.find(p.getUUID(),e.id());var next=meta.advance(e.kind()==CompanionRules.Kind.PET,moving&&!p.isCreative()&&!p.isSpectator(),ticks);
            journal.put(p.getUUID(),e.id(),next);
            if(e.kind()==CompanionRules.Kind.PET&&next.hunger()==0)CompanionInvocation.toggle(p,e.id());
        }
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event){
        if(event.phase!=TickEvent.Phase.END||!(event.player instanceof ServerPlayer p)||p.tickCount%20!=0)return;
        if(!net.minecraftforge.fml.ModList.get().isLoaded("pet_vault"))return;
        var last=positions.put(p.getUUID(),p.position());double distance=last==null?0:last.distanceToSqr(p.position());
        try{advance(p,20,distance>=.25&&distance<=4096&&p.isAlive());}catch(RuntimeException error){if(p.tickCount%200==0)DrakomanicoCore.LOGGER.warn("DRAKO companion journey suspended: {}",error.getMessage());}
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){positions.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){positions.remove(e.getEntity().getUUID());}
    @SubscribeEvent public static void stop(ServerStoppedEvent e){positions.clear();}
}
