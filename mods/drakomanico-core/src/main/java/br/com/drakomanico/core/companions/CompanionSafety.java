package br.com.drakomanico.core.companions;
import br.com.drakomanico.core.CoreConfig;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
public final class CompanionSafety {
    private CompanionSafety(){}
    public static void onAttack(LivingAttackEvent event){
        if(event.getEntity().level().isClientSide||!CoreConfig.COMPANION_OWNER_PROTECTION.get())return;
        if(event.getEntity() instanceof OwnableEntity owned&&owned.getOwnerUUID()!=null&&event.getSource().getEntity()!=null&&owned.getOwnerUUID().equals(event.getSource().getEntity().getUUID()))event.setCanceled(true);
        if(event.getEntity() instanceof OwnableEntity owned&&owned.getOwnerUUID()!=null&&event.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer attacker){
            var owner=attacker.server.getPlayerList().getPlayer(owned.getOwnerUUID());
            if(owner!=null&&attacker.getTeam()!=null&&attacker.isAlliedTo(owner))event.setCanceled(true);
        }
    }
}
