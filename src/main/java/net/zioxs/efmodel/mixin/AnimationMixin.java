package net.zioxs.efmodel.mixin;

import net.minecraft.world.entity.player.Player;
import net.zioxs.efmodel.model.ModelScaleHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.api.animation.JointTransform;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(targets = {
    "yesman.epicfight.api.animation.types.StaticAnimation"
})
public class AnimationMixin {
    // Scales the Root Pose used for Root-Joint Server Hitboxes (like Dash attacks)
    @Inject(method = "modifyPose", at = @At("RETURN"), remap = false)
    private void efmodel$scaleColliderModifiedPose(DynamicAnimation animation, Pose pose, LivingEntityPatch<?> entitypatch, float time, float partialTicks, CallbackInfo ci) {
        if (entitypatch.getOriginal() instanceof Player player) {
            float scale = ModelScaleHelper.getModelScale(player);
            if (scale != 1.0f) {
                if (pose != null && pose != Pose.EMPTY_POSE) {
                    // Only scale Root Joint here because Epic Fight only uses modifyPose for Root joint colliders.
                    JointTransform oldRoot = pose.orElseEmpty("Root");
                    if (oldRoot != null && !oldRoot.equals(JointTransform.empty())) {
                        JointTransform newRoot = oldRoot.copy();
                        newRoot.scale().x *= scale;
                        newRoot.scale().y *= scale;
                        newRoot.scale().z *= scale;
                        
                        Joint rootJoint = entitypatch.getArmature().rootJoint;
                        if (rootJoint != null) {
                            Vec3f bindTranslation = rootJoint.getLocalTransform().toTranslationVector();
                            float offsetMultiplier = scale - 1.0f;
                            newRoot.translation().x += bindTranslation.x * offsetMultiplier;
                            newRoot.translation().y += bindTranslation.y * offsetMultiplier;
                            newRoot.translation().z += bindTranslation.z * offsetMultiplier;
                        }
                        pose.putJointData("Root", newRoot);
                    }
                }
            }
        }
    }
}
