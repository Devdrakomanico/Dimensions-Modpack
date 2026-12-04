package br.com.drakomanico.core.compat;
import br.com.drakomanico.core.client.JeiUiPolicy;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Pseudo @Mixin(targets="mezz.jei.common.config.ClientToggleState",remap=false)
public abstract class JeiToggleAccessMixin {
    @Inject(method={"isCheatItemsEnabled","isEditModeEnabled"},at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private void drako$viewOnly(CallbackInfoReturnable<Boolean> cir){if(JeiUiPolicy.restricted())cir.setReturnValue(false);}
    @Inject(method="setCheatItemsEnabled",at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private void drako$blockEnable(boolean enabled,CallbackInfo ci){if(enabled&&JeiUiPolicy.restricted())ci.cancel();}
    @Inject(method="toggleEditModeEnabled",at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private void drako$blockEdit(CallbackInfo ci){if(JeiUiPolicy.restricted())ci.cancel();}
}
