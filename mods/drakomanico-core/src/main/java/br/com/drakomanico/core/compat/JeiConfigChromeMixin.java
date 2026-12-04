package br.com.drakomanico.core.compat;
import br.com.drakomanico.core.client.JeiUiPolicy;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Pseudo @Mixin(targets="mezz.jei.gui.elements.GuiIconToggleButton",remap=false)
public abstract class JeiConfigChromeMixin {
    @Unique private boolean drako$hidden(){return getClass().getName().equals("mezz.jei.gui.overlay.ConfigButton")&&JeiUiPolicy.restricted();}
    @Inject(method={"draw","drawTooltips"},at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private void drako$hide(CallbackInfo ci){if(drako$hidden())ci.cancel();}
    @Inject(method="isMouseOver",at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private void drako$noHitbox(CallbackInfoReturnable<Boolean> cir){if(drako$hidden())cir.setReturnValue(false);}
}
