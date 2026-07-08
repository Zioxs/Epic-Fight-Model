package net.zioxs.efmodel.mixin;

import net.minecraft.world.entity.EntityType;
import net.zioxs.efmodel.config.EFModelConfig;
import net.zioxs.efmodel.model.ArmatureRuntimeUpdater;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.gameasset.Armatures;

import java.util.Map;

@Mixin(Armatures.class)
public class ArmaturesMixin {

    @Shadow
    @Final
    private static Map<EntityType<?>, AssetAccessor<? extends Armature>> ENTITY_TYPE_ARMATURE_MAPPER;

    @Inject(method = "registerEntityTypeArmature", at = @At("HEAD"), remap = false, cancellable = true)
    private static void registerArmature(EntityType<?> entityType,
                                         AssetAccessor<? extends Armature> armatureAccessor,
                                         CallbackInfo ci) {
        if (EntityType.getKey(entityType) == EntityType.getKey(EntityType.PLAYER)) {
            // Store the live map reference + original accessor so runtime updates can restore PLAYER preset
            ArmatureRuntimeUpdater.init(ENTITY_TYPE_ARMATURE_MAPPER, armatureAccessor);

            ModelPreset preset = ModelRegistry.get(EFModelConfig.getSelectedModelId());
            if (preset != null && preset.hasArmatureOverride()) {
                // Override: put our armature and suppress the original call
                ENTITY_TYPE_ARMATURE_MAPPER.put(entityType, preset.getArmature());
                ci.cancel();
            }
            // No override (PLAYER preset or null registry) → let the original call run normally
        }
    }
}
