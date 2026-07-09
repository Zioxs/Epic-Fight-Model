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
        AssetAccessor<? extends Armature> newArmatureAcc = null;
        
        if (preset.hasArmatureOverride()) {
            newArmatureAcc = preset.getArmature();
            armatureMap.put(EntityType.PLAYER, newArmatureAcc);
        } else {
            // Restore original player armature (for PLAYER preset)
            if (defaultPlayerArmature != null) {
                newArmatureAcc = defaultPlayerArmature;
                armatureMap.put(EntityType.PLAYER, defaultPlayerArmature);
            }
        }
        
        // Force the local player's patch to update its armature immediately
        if (newArmatureAcc != null) {
            forceUpdatePlayerArmature(newArmatureAcc.get());
        }
    }
    
    /**
     * Applies the armature for a specific model ID to the local player instantly using reflection.
     * Useful for UI previews where we don't want to permanently change the global mapping.
     */
    public static void applyArmatureForModel(String modelId) {
        ModelPreset preset = ModelRegistry.get(modelId);
        if (preset != null && preset.hasArmatureOverride()) {
            forceUpdatePlayerArmature(preset.getArmature().get());
        } else if (defaultPlayerArmature != null) {
            forceUpdatePlayerArmature(defaultPlayerArmature.get());
        }
    }
    
    public static void forceUpdatePlayerArmature(Armature newArmature) {
        try {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.player == null) return;
            
            yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch<?> patch =
                yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(mc.player, yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);
                
            if (patch == null) return;
            
            // 1. Replace Armature field in LivingEntityPatch
            Class<?> clazz = patch.getClass();
            while (clazz != null) {
                for (java.lang.reflect.Field f : clazz.getDeclaredFields()) {
                    if (yesman.epicfight.api.model.Armature.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        f.set(patch, newArmature);
                    }
                }
                clazz = clazz.getSuperclass();
            }
            
            // 2. Create a new Animator using Epic Fight's native factory
            yesman.epicfight.api.animation.Animator newAnimator = yesman.epicfight.main.EpicFightSharedConstants.getAnimator(patch);
            
            // 3. Replace Animator field in LivingEntityPatch
            clazz = patch.getClass();
            while (clazz != null) {
                for (java.lang.reflect.Field f : clazz.getDeclaredFields()) {
                    if (yesman.epicfight.api.animation.Animator.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        f.set(patch, newAnimator);
                    }
                }
                clazz = clazz.getSuperclass();
            }
            
            // 4. Invoke initAnimator(Animator) to refresh the tool joints (parentJointOfHands)
            clazz = patch.getClass();
            boolean invoked = false;
            while (clazz != null && !invoked) {
                for (java.lang.reflect.Method m : clazz.getDeclaredMethods()) {
                    if (m.getParameterCount() == 1 && yesman.epicfight.api.animation.Animator.class.isAssignableFrom(m.getParameterTypes()[0])) {
                        m.setAccessible(true);
                        m.invoke(patch, newAnimator);
                        invoked = true;
                        break;
                    }
                }
                clazz = clazz.getSuperclass();
            }
            
            // 5. Build internal pose arrays for the new armature
            if (newAnimator != null) {
                newAnimator.postInit();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
