package net.zioxs.efmodel.model;

import net.minecraft.world.entity.EntityType;
import net.zioxs.efmodel.config.EFModelConfig;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.model.Armature;

import java.util.Map;

/**
 * Holds a reference to EpicFight's ENTITY_TYPE_ARMATURE_MAPPER (captured from the mixin)
 * so we can update the player's armature at runtime when the user switches models.
 */
public class ArmatureRuntimeUpdater {

    private static Map<EntityType<?>, AssetAccessor<? extends Armature>> armatureMap;
    private static AssetAccessor<? extends Armature> defaultPlayerArmature;

    /**
     * Called once during startup (from ArmaturesMixin) to store the live map reference
     * and the original player armature that EpicFight would have registered.
     */
    public static void init(Map<EntityType<?>, AssetAccessor<? extends Armature>> map,
                            AssetAccessor<? extends Armature> originalPlayerArmature) {
        armatureMap = map;
        defaultPlayerArmature = originalPlayerArmature;
    }

    /**
     * Re-applies the currently selected model's armature to the map.
     * Called whenever the user picks a new model in the UI.
     * Note: Existing entity patches cache the armature; the new armature takes full effect
     * for the player on next world load, but the mesh/texture change is immediate.
     */
    public static void updateForCurrentConfig() {
        if (armatureMap == null) return;

        ModelPreset preset = ModelRegistry.get(EFModelConfig.getSelectedModelId());
        if (preset.hasArmatureOverride()) {
            armatureMap.put(EntityType.PLAYER, preset.getArmature());
        } else {
            // Restore original player armature (for PLAYER preset)
            if (defaultPlayerArmature != null) {
                armatureMap.put(EntityType.PLAYER, defaultPlayerArmature);
            }
        }
    }
}
