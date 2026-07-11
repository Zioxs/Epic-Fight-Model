package net.zioxs.efmodel.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.zioxs.efmodel.client.ClientModelTracker;
import net.zioxs.efmodel.config.EFModelConfig;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.client.mesh.HumanoidMesh;
import yesman.epicfight.client.renderer.patched.entity.PPlayerRenderer;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;

@Mixin(PPlayerRenderer.class)
public class PPlayerRendererMixin {

    /** Called per-frame — returns the configured mesh or lets the original run if no override. */
    @Inject(method = "getDefaultMesh", at = @At("HEAD"), remap = false, cancellable = true)
    private void defaultMesh(CallbackInfoReturnable<AssetAccessor<HumanoidMesh>> cir) {
        // Can't easily get the player here, but this is a fallback method usually not called in the main render loop.
        // The main render loop uses getMeshProvider(EntityPatch).
        ModelPreset preset = ModelRegistry.get(EFModelConfig.getSelectedModelId());
        if (preset != null && preset.hasMeshOverride()) {
            cir.setReturnValue(preset.getMesh());
        }
    }

    /** Called per-frame — returns the configured mesh or lets the original run if no override. */
    @Inject(method = "getMeshProvider(Lyesman/epicfight/client/world/capabilites/entitypatch/player/AbstractClientPlayerPatch;)Lyesman/epicfight/api/asset/AssetAccessor;",
            at = @At("HEAD"), remap = false, cancellable = true)
    private void meshProvider(AbstractClientPlayerPatch<AbstractClientPlayer> entitypatch,
                              CallbackInfoReturnable<AssetAccessor<HumanoidMesh>> cir) {
        String modelId = ClientModelTracker.getModelFor(entitypatch.getOriginal().getUUID());
        ModelPreset preset = ModelRegistry.get(modelId);
        if (preset != null && preset.hasMeshOverride()) {
            cir.setReturnValue(preset.getMesh());
        }
    }

    /**
     * Redirects setHidden calls during model preparation.
     * For non-player presets (e.g. Skeleton) we suppress hiding so all mesh parts stay visible.
     * For the PLAYER preset we let the original setHidden run.
     */
    @Redirect(method = "prepareModel(Lyesman/epicfight/client/mesh/HumanoidMesh;Lnet/minecraft/client/player/AbstractClientPlayer;Lyesman/epicfight/client/world/capabilites/entitypatch/player/AbstractClientPlayerPatch;Lnet/minecraft/client/renderer/entity/player/PlayerRenderer;)V",
              at = @At(value = "INVOKE", target = "Lyesman/epicfight/api/client/model/SkinnedMesh$SkinnedMeshPart;setHidden(Z)V"),
              remap = false)
    private void prepareModel(SkinnedMesh.SkinnedMeshPart instance, boolean hidden, HumanoidMesh mesh, AbstractClientPlayer player, AbstractClientPlayerPatch<?> playerpatch, net.minecraft.client.renderer.entity.player.PlayerRenderer renderer) {
        String modelId = ClientModelTracker.getModelFor(player.getUUID());
        ModelPreset preset = ModelRegistry.get(modelId);
        if (preset == null || !preset.hasMeshOverride()) {
            // PLAYER preset (or empty registry): respect original hide flags
            instance.setHidden(hidden);
        }
        // Override presets (Skeleton etc.): no-op — keep all parts visible
    }
}
