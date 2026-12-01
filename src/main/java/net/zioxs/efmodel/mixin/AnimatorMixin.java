package net.zioxs.efmodel.mixin;

import net.zioxs.efmodel.client.ClientModelTracker;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;
import net.zioxs.efmodel.server.ServerModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.animation.LivingMotion;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(Animator.class)
public abstract class AnimatorMixin {

    @Shadow public abstract LivingEntityPatch<?> getEntityPatch();

    @Inject(method = "getLivingAnimation", at = @At("HEAD"), remap = false, cancellable = true)
    private void efmodel$getAnimation(LivingMotion livingMotion, AssetAccessor<? extends StaticAnimation> defaultGetter, CallbackInfoReturnable<AssetAccessor<? extends StaticAnimation>> cir) {
        LivingEntityPatch<?> patch = this.getEntityPatch();
        if (patch != null && patch.getOriginal() != null) {
            String modelId;
            // The animator could be running on client or server.
            // On the client, it's ClientAnimator, on the server it's ServerAnimator.
            if (patch.getOriginal().level().isClientSide()) {
                modelId = ClientModelTracker.getModelFor(patch.getOriginal().getUUID());
            } else {
                modelId = ServerModelData.getModel(patch.getOriginal());
            }

            if (modelId != null) {
                ModelPreset preset = ModelRegistry.get(modelId);
                if (preset != null && preset.hasLivingMotions()) {
                    AnimationManager.AnimationAccessor<? extends StaticAnimation> override = preset.getLivingMotionOverride(livingMotion);
                    if (override != null) {
                        cir.setReturnValue(override);
                    }
                }
            }
        }
    }
}
