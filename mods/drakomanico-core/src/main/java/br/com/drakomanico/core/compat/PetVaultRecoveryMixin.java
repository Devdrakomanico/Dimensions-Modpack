package br.com.drakomanico.core.compat;
import br.com.drakomanico.core.companions.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pet Vault exposes no supported switch to turn off its automatic revival timer.
 * Exactly three guarded injection points; archive/death/drop/cooldown logic stays native. */
@Pseudo
@Mixin(targets="net.creativity0.petvault.logic.PetEventLogic",remap=false)
public abstract class PetVaultRecoveryMixin {
    @Inject(method="<clinit>",at=@At("TAIL"),remap=false,require=1)
    private static void drako$ready(CallbackInfo ci){RecoveryPolicy.markApplied();}
    @Redirect(method="onPlayerTick",at=@At(value="INVOKE",target="Lnet/creativity0/petvault/platform/PlatformConfig;reviveMs()J",remap=false),remap=false,require=1)
    private static long drako$foodInsteadOfTimer(@Coerce Object config){return RecoveryPolicy.enabled()?Long.MAX_VALUE:PetVaultRecovery.nativeReviveMs(config);}
    @Inject(method="applyOneHealingTick",at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private static void drako$foodInsteadOfPassiveHeal(Player player,CallbackInfo ci){if(!player.level().isClientSide&&RecoveryPolicy.enabled())ci.cancel();}
}
