package net.zioxs.efmodel.client;

import net.minecraft.world.entity.EntityType;
import net.zioxs.efmodel.config.EFModelConfig;
import net.zioxs.efmodel.model.ArmatureRuntimeUpdater;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.model.Armature;

import java.util.Map;

public class ClientArmatureUpdater {
    
    /**
     * Re-applies the currently selected model's armature to the map.
     * Called whenever the user picks a new model in the UI.
     */
    public static void updateForCurrentConfig() {
        Map<EntityType<?>, AssetAccessor<? extends Armature>> armatureMap = ArmatureRuntimeUpdater.getArmatureMap();
        if (armatureMap == null) return;

        ModelPreset preset = ModelRegistry.get(EFModelConfig.getSelectedModelId());
        AssetAccessor<? extends Armature> newArmatureAcc = null;
        
        if (preset.hasArmatureOverride()) {
            newArmatureAcc = preset.getArmature();
            armatureMap.put(EntityType.PLAYER, newArmatureAcc);
        } else {
            // Restore original player armature (for PLAYER preset)
            AssetAccessor<? extends Armature> defaultPlayerArmature = ArmatureRuntimeUpdater.getDefaultPlayerArmature();
            if (defaultPlayerArmature != null) {
                newArmatureAcc = defaultPlayerArmature;
                armatureMap.put(EntityType.PLAYER, defaultPlayerArmature);
            }
        }
        
        // Force the local player's patch to update its armature immediately
        if (newArmatureAcc != null && net.minecraft.client.Minecraft.getInstance().player != null) {
            ArmatureRuntimeUpdater.forceUpdatePlayerArmature(net.minecraft.client.Minecraft.getInstance().player, newArmatureAcc.get());
        }
    }

}
