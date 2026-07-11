package net.zioxs.efmodel.model;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.main.EpicFightSharedConstants;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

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
    
    public static Map<EntityType<?>, AssetAccessor<? extends Armature>> getArmatureMap() {
        return armatureMap;
    }


    public static AssetAccessor<? extends Armature> getDefaultPlayerArmature() {
        return defaultPlayerArmature;
    }

    /**
     * Applies the armature for a specific model ID to the given player instantly using reflection.
     * This works safely on BOTH Client and Dedicated Server because it uses the passed Player instance.
     */
    public static void applyArmatureForModel(Player player, String modelId) {
        ModelPreset preset = ModelRegistry.get(modelId);
        if (preset != null && preset.hasArmatureOverride()) {
            forceUpdatePlayerArmature(player, preset.getArmature().get());
        } else if (defaultPlayerArmature != null) {
            forceUpdatePlayerArmature(player, defaultPlayerArmature.get());
        }
    }
    
    public static void forceUpdatePlayerArmature(Player player, Armature newArmature) {
        try {
            PlayerPatch<?> patch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
                
            if (patch == null) return;
            
            // 1. Replace Armature field in LivingEntityPatch
            Class<?> clazz = patch.getClass();
            while (clazz != null) {
                for (java.lang.reflect.Field f : clazz.getDeclaredFields()) {
                    if (Armature.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        f.set(patch, newArmature);
                    }
                }
                clazz = clazz.getSuperclass();
            }
            
            // 2. Create a new Animator using Epic Fight's native factory
            Animator newAnimator = EpicFightSharedConstants.getAnimator(patch);
            
            // 3. Replace Animator field in LivingEntityPatch
            clazz = patch.getClass();
            while (clazz != null) {
                for (java.lang.reflect.Field f : clazz.getDeclaredFields()) {
                    if (Animator.class.isAssignableFrom(f.getType())) {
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
                    if (m.getParameterCount() == 1 && Animator.class.isAssignableFrom(m.getParameterTypes()[0])) {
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
