package net.zioxs.efmodel.mixin.client;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.zioxs.efmodel.client.ClientModelTracker;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {

    /** Called per-frame — returns the configured texture or lets the original run (player skin). */
    @Inject(method = "getTextureLocation(Lnet/minecraft/client/player/AbstractClientPlayer;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void getTextureLocation(AbstractClientPlayer entity, CallbackInfoReturnable<ResourceLocation> cir) {
        // Only override if the player is in Epic Fight battle mode
        PlayerPatch<?> patch = EpicFightCapabilities.getEntityPatch(entity, PlayerPatch.class);
            
        if (patch != null && patch.isEpicFightMode()) {
            String modelId = ClientModelTracker.getModelFor(entity.getUUID());
            ModelPreset preset = ModelRegistry.get(modelId);
            if (preset != null && preset.hasTextureOverride()) {
                cir.setReturnValue(preset.getTexture());
            }
        }
        // No override (PLAYER preset or null registry) → original runs, returning player's own skin
    }
}
