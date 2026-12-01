package net.zioxs.efmodel.mixin.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.zioxs.efmodel.client.ClientModelTracker;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

    @Redirect(method = "getRenderType",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getTextureLocation(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/resources/ResourceLocation;"))
    private ResourceLocation efmodel$redirectGetTextureLocation(LivingEntityRenderer instance, Entity entity) {
        // Only override if the entity has an Epic Fight patch (battle mode or just patched)
        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);
            
        // Players outside Epic Fight mode are drawn with the vanilla model, so keep their own skin
        boolean vanillaPlayer = patch instanceof PlayerPatch<?> playerPatch && !playerPatch.isEpicFightMode();

        if (patch != null && !vanillaPlayer) {
            String modelId = ClientModelTracker.getModelFor(entity.getUUID());
            if (modelId != null) {
                ModelPreset preset = ModelRegistry.get(modelId);
                if (preset != null && preset.hasTextureOverride()) {
                    return preset.getTexture();
                }
            }
        }
        
        // Fallback to original
        return instance.getTextureLocation(entity);
    }
}
