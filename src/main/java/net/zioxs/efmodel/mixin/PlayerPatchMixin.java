package net.zioxs.efmodel.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@Mixin(PlayerPatch.class)
public class PlayerPatchMixin {
    @Inject(method = "isEpicFightMode", at = @At("HEAD"), cancellable = true, remap = false)
    private void isEF(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }

    @Inject(method = "isVanillaMode", at = @At("HEAD"), cancellable = true, remap = false)
    private void isVV(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
