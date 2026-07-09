package net.zioxs.efmodel.model;

import net.minecraft.world.entity.player.Player;
import net.zioxs.efmodel.client.ClientModelTracker;
import net.zioxs.efmodel.server.ServerModelData;

public class ModelScaleHelper {

    public static final ThreadLocal<Float> CURRENT_SCALE = ThreadLocal.withInitial(() -> 1.0f);

    /**
     * Gets the hitbox/eye-height scale for the given player based on their currently selected model.
     * Safely queries the client cache if on the client side, or the persistent data if on the server side.
     */
    private static ModelPreset getPreset(Player player) {
        // Only apply custom scale and hidden wearables in Combat Mode
        yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch<?> playerPatch = 
            yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(player, yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);
            
        if (playerPatch == null || !playerPatch.isEpicFightMode()) {
            return null;
        }

        String modelId;
        if (player.level().isClientSide()) {
            modelId = ClientModelTracker.getModelFor(player.getUUID());
        } else {
            modelId = ServerModelData.getPlayerModel(player);
        }
        
        return ModelRegistry.get(modelId);
    }

    public static float getHitboxScale(Player player) {
        ModelPreset preset = getPreset(player);
        return preset != null ? preset.getHitboxScale() : 1.0f;
    }

    public static float getModelScale(Player player) {
        ModelPreset preset = getPreset(player);
        return preset != null ? preset.getModelScale() : 1.0f;
    }

    public static boolean shouldHideArmor(Player player) {
        ModelPreset preset = getPreset(player);
        return preset != null && preset.shouldHideArmor();
    }

    public static boolean shouldHideElytra(Player player) {
        ModelPreset preset = getPreset(player);
        return preset != null && preset.shouldHideElytra();
    }
}
