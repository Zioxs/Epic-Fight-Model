package net.zioxs.efmodel.mixin;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.zioxs.efmodel.model.ModelScaleHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerDimensionsMixin {

    @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
    private void efmodel$scaleDimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        float scale = ModelScaleHelper.getHitboxScale((Player) (Object) this);
        if (scale != 1.0f) {
            EntityDimensions original = cir.getReturnValue();
            cir.setReturnValue(original.scale(scale));
        }
    }

    @Inject(method = "getStandingEyeHeight", at = @At("RETURN"), cancellable = true)
    private void efmodel$scaleEyeHeight(Pose pose, EntityDimensions dimensions, CallbackInfoReturnable<Float> cir) {
        float scale = ModelScaleHelper.getHitboxScale((Player) (Object) this);
        if (scale != 1.0f) {
            float original = cir.getReturnValue();
            cir.setReturnValue(original * scale);
        }
    }
}
