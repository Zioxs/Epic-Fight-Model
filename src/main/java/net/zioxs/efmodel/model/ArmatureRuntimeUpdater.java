package net.zioxs.efmodel.model;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.zioxs.efmodel.mixin.LivingEntityPatchAccessor;
import net.zioxs.efmodel.mixin.LivingEntityPatchInvoker;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.main.EpicFightSharedConstants;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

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
    public static void init(Map<EntityType<?>, AssetAccessor<? extends Armature>> map, AssetAccessor<? extends Armature> originalPlayerArmature) {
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
     * Applies the armature for a specific model ID to the given entity instantly using reflection.
     * This works safely on BOTH Client and Dedicated Server because it uses the passed entity instance.
     */
    public static void applyArmatureForModel(LivingEntity entity, String modelId) {
//        if (true) return;
        ModelPreset preset = ModelRegistry.get(modelId);
        if (preset != null && preset.hasArmatureOverride()) {
            forceUpdatePlayerArmature(entity, preset.getArmature().get());
        } else {
            // For players, we can restore the default player armature
            if (entity instanceof Player && defaultPlayerArmature != null) {
                forceUpdatePlayerArmature(entity, defaultPlayerArmature.get());
            } else {
                // For other entities, restore from the armature map if present
                AssetAccessor<? extends Armature> defaultArmature = armatureMap.get(entity.getType());
                if (defaultArmature != null) {
                    forceUpdatePlayerArmature(entity, defaultArmature.get());
                }
            }
        }
    }

    public static void forceUpdatePlayerArmature(LivingEntity entity, Armature newArmature) {
        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);

        if (patch == null || newArmature == null) {
            return;
        }

        LivingEntityPatchAccessor accessor = (LivingEntityPatchAccessor) patch;
        LivingEntityPatchInvoker invoker = (LivingEntityPatchInvoker) patch;

        accessor.setArmature(newArmature);

        Animator animator = EpicFightSharedConstants.getAnimator(patch);
        accessor.setAnimator(animator);

        invoker.invokeInitAnimator(animator);

        animator.postInit();
    }
    
    public static void forceUpdatePlayerArmaturee(LivingEntity entity, Armature newArmature) {
        try {
            LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);
                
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
