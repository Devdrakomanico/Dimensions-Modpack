package br.com.drakomanico.core.companions;
import br.com.drakomanico.core.DrakomanicoCore;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID)
public final class RecoveryEvents {
    private static void protect(ServerPlayer p){if(PetVaultRecovery.available())PetVaultRecovery.protectPlayer(p);}
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void login(PlayerEvent.PlayerLoggedInEvent event){if(event.getEntity() instanceof ServerPlayer p)protect(p);}
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
    public static void registered(PlayerInteractEvent.EntityInteract event){if(event.getEntity() instanceof ServerPlayer p&&RecoveryPolicy.enabled()&&PetVaultRecovery.available()){protect(p);PetVaultRecovery.protectEntity(event.getTarget());}}
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void death(LivingDeathEvent event){if(!event.getEntity().level().isClientSide)PetVaultRecovery.protectEntity(event.getEntity());}
    @SubscribeEvent public static void loaded(EntityJoinLevelEvent event){if(!event.getLevel().isClientSide)PetVaultRecovery.protectEntity(event.getEntity());}
}
