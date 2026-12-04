package br.com.drakomanico.core.compat;
import br.com.drakomanico.core.client.JeiUiPolicy;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Pseudo @Mixin(targets="mezz.jei.gui.overlay.ConfigButton",remap=false)
public abstract class JeiConfigAccessMixin {
    @Inject(method="onMouseClicked",at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private void drako$blockConfig(CallbackInfoReturnable<Boolean> cir){if(JeiUiPolicy.restricted())cir.setReturnValue(false);}
    @Inject(method="openSettings",at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private static void drako$blockSettings(CallbackInfo ci){if(JeiUiPolicy.restricted())ci.cancel();}
}
