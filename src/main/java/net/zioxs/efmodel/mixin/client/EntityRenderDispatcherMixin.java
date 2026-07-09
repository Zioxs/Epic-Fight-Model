package net.zioxs.efmodel.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.zioxs.efmodel.model.ModelScaleHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void efmodel$scaleShadowRadiusPre(Entity entity, double x, double y, double z, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (entity instanceof Player player) {
            float scale = ModelScaleHelper.getHitboxScale(player);
            if (scale != 1.0f) {
                EntityRenderDispatcher dispatcher = (EntityRenderDispatcher) (Object) this;
                EntityRenderer<?> renderer = dispatcher.getRenderer(entity);
                EntityRendererAccessor accessor = (EntityRendererAccessor) renderer;
                accessor.setShadowRadius(accessor.getShadowRadius() * scale);
            }
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void efmodel$scaleShadowRadiusPost(Entity entity, double x, double y, double z, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (entity instanceof Player player) {
            float scale = ModelScaleHelper.getHitboxScale(player);
            if (scale != 1.0f) {
                EntityRenderDispatcher dispatcher = (EntityRenderDispatcher) (Object) this;
                EntityRenderer<?> renderer = dispatcher.getRenderer(entity);
                EntityRendererAccessor accessor = (EntityRendererAccessor) renderer;
                accessor.setShadowRadius(accessor.getShadowRadius() / scale);
            }
        }
    }
}
