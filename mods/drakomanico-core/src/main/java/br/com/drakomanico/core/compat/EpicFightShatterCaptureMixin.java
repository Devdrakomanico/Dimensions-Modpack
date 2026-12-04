package br.com.drakomanico.core.compat;

import br.com.drakomanico.core.client.EpicShatterBridge;
import net.minecraftforge.client.event.RenderLivingEvent;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Exact-version optional bridge. Skip only Epic Fight's nested geometry replacement during capture. */
@Pseudo @Mixin(targets="yesman.epicfight.client.events.engine.RenderEngine$Events",remap=false)
public abstract class EpicFightShatterCaptureMixin {
    @Inject(method="renderLivingEvent",at=@At("HEAD"),cancellable=true,remap=false)
    private static void drakoCaptureGeometry(RenderLivingEvent.Pre<?,?> event,CallbackInfo ci){if(EpicShatterBridge.useVanillaCapture(event.getEntity()))ci.cancel();}
}
