package br.com.drakomanico.core.compat;
import br.com.drakomanico.core.companions.CompanionInvocation;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="net.creativity0.petvault.logic.PetToggleLogic",remap=false)
public abstract class PetVaultInvocationMixin {
    @Inject(method="handleDirect(IZZZLnet/minecraft/server/level/ServerPlayer;)V",at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private static void drako$selectedOnly(int index,boolean a,boolean b,boolean c,ServerPlayer p,CallbackInfo ci){if(!CompanionInvocation.allow(index,p))ci.cancel();}
}
