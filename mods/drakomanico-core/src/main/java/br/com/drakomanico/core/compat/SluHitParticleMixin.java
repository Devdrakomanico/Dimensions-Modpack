package br.com.drakomanico.core.compat;
import br.com.drakomanico.core.ClientConfig;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Only the ordinary bonus-hit flash, never boss/ability wave telegraphs. */
@Pseudo @Mixin(targets="net.mcreator.slu.client.particle.HitParticle",remap=false)
public abstract class SluHitParticleMixin {
    @Inject(method="<init>",at=@At("TAIL"),remap=false,require=1)
    private void drako$compactHit(CallbackInfo ci){if(ClientConfig.SUBTLE_SLU_HITS.get())((Particle)(Object)this).scale(0.22f);}
}
