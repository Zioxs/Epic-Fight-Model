package net.zioxs.efmodel.mixin;

import net.minecraft.world.entity.player.Player;
import net.zioxs.efmodel.model.ModelScaleHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.animation.JointTransform;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.animation.types.DynamicAnimation;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(DynamicAnimation.class)
public class DynamicAnimationMixin {
    // Scales the raw Pose used for Server Hitboxes and Debug Render!
    @Inject(method = "getPoseByTime", at = @At("RETURN"), remap = false)
    private void efmodel$scaleColliderPose(LivingEntityPatch<?> entitypatch, float time, float partialTicks, CallbackInfoReturnable<Pose> cir) {
        if (entitypatch.getOriginal() instanceof Player player) {
            float scale = ModelScaleHelper.getModelScale(player);
            if (scale != 1.0f) {
                Pose pose = cir.getReturnValue();
                if (pose != null && pose != Pose.EMPTY_POSE) {

                    // 1. Scale Root Joint (Extends attack reach natively)
                    JointTransform oldRoot = pose.orElseEmpty("Root");
                    if (oldRoot != null && !oldRoot.equals(JointTransform.empty())) {
                        JointTransform newRoot = oldRoot.copy();
                        newRoot.scale().x *= scale;
                        newRoot.scale().y *= scale;
                        newRoot.scale().z *= scale;

                        yesman.epicfight.api.animation.Joint rootJoint = entitypatch.getArmature().rootJoint;
                        if (rootJoint != null) {
                            yesman.epicfight.api.utils.math.Vec3f bindTranslation = rootJoint.getLocalTransform().toTranslationVector();
                            float offsetMultiplier = scale - 1.0f;
                            newRoot.translation().x += bindTranslation.x * offsetMultiplier;
                            newRoot.translation().y += bindTranslation.y * offsetMultiplier;
                            newRoot.translation().z += bindTranslation.z * offsetMultiplier;
                        }
                        pose.putJointData("Root", newRoot);
                    }

                    // 2. Scale Tool Joints (Extends actual weapon hitbox thickness/size!)
                    String[] tools = {"Tool_R", "Tool_L"};
                    for (String tool : tools) {
                        JointTransform oldTool = pose.orElseEmpty(tool);
                        if (oldTool != null && !oldTool.equals(JointTransform.empty())) {
                            JointTransform newTool = oldTool.copy();
                            newTool.scale().x *= scale;
                            newTool.scale().y *= scale;
                            newTool.scale().z *= scale;
                            pose.putJointData(tool, newTool);
                        }
                    }
                }
            }
        }
    }
}
