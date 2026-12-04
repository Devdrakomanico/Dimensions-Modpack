package br.com.drakomanico.core.compat;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Pinned JEI bridge: op/give permissions do not enable JEI cheats in survival. */
@Pseudo @Mixin(targets="mezz.jei.common.util.ServerCommandUtil",remap=false)
public abstract class JeiServerAccessMixin {
    @Unique private static boolean drako$checked;
    @Inject(method="hasPermissionForCheatMode",at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private static void drako$creativeOnly(ServerPlayer player,@Coerce Object config,CallbackInfoReturnable<Boolean> cir){
        drako$checked=true;
        if(!player.isCreative())cir.setReturnValue(false);
    }
}
