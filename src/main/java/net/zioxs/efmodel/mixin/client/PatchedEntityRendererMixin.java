package net.zioxs.efmodel.mixin.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.client.renderer.patched.entity.PatchedEntityRenderer;
import yesman.epicfight.world.capabilities.entitypatch.EntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

@Mixin(PatchedEntityRenderer.class)
public class PatchedEntityRendererMixin<E extends LivingEntity, T extends LivingEntityPatch<E>, R extends EntityRenderer<E>, AM extends SkinnedMesh> {

    @Inject(method = "getMeshProvider", at = @At("HEAD"), remap = false, cancellable = true)
    private void efmodel$meshProvider(T entitypatch, CallbackInfoReturnable<AssetAccessor<AM>> cir) {
        if (entitypatch.getOriginal() != null) {
            String modelId = net.zioxs.efmodel.client.ClientModelTracker.getModelFor(entitypatch.getOriginal().getUUID());
            if (modelId != null) {
                net.zioxs.efmodel.model.ModelPreset preset = net.zioxs.efmodel.model.ModelRegistry.get(modelId);
                if (preset != null && preset.hasMeshOverride()) {
                    cir.setReturnValue((AssetAccessor) preset.getMesh());
                }
            }
        }
    }
}
