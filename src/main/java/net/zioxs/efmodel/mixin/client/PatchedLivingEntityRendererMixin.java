package net.zioxs.efmodel.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.zioxs.efmodel.model.ModelScaleHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.Mesh;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(PatchedLivingEntityRenderer.class)
public class PatchedLivingEntityRendererMixin {

    @Redirect(method = "renderLayer",
              at = @At(value = "INVOKE", target = "Lyesman/epicfight/client/renderer/patched/layer/PatchedLayer;renderLayer(Lnet/minecraft/world/entity/LivingEntity;Lyesman/epicfight/world/capabilities/entitypatch/LivingEntityPatch;Lnet/minecraft/client/renderer/entity/layers/RenderLayer;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I[Lyesman/epicfight/api/utils/math/OpenMatrix4f;FFFF)V"),
              remap = false)
    private void efmodel$conditionallyRenderPatchedLayer(PatchedLayer instance, LivingEntity entity, LivingEntityPatch patch, RenderLayer layer, PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses, float bob, float f2, float f7, float partialTicks) {
        if (entity instanceof Player player) {
            if (layer instanceof HumanoidArmorLayer && ModelScaleHelper.shouldHideArmor(player)) {
                return;
            }
            if (layer instanceof ElytraLayer && ModelScaleHelper.shouldHideElytra(player)) {
                return;
            }
        }
        
        // Otherwise, render normally
        instance.renderLayer(entity, patch, layer, poseStack, buffer, packedLight, poses, bob, f2, f7, partialTicks);
    }
}
