package net.zioxs.efmodel.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.zioxs.efmodel.EFModel;
import net.zioxs.efmodel.config.EFModelConfig;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = EFModel.MODID, value = Dist.CLIENT)
public class ClientModelTracker {

    private static final Map<UUID, String> PLAYER_MODELS = new ConcurrentHashMap<>();
    private static String previewModelId = null;

    /**
     * Gets the model ID for a specific player being rendered on this client.
     * If this is the local player and a preview is active, returns the preview ID.
     */
    public static String getModelFor(UUID playerUuid) {
        if (previewModelId != null && Minecraft.getInstance().player != null 
            && Minecraft.getInstance().player.getUUID().equals(playerUuid)) {
            return previewModelId;
        }
        
        // If it's the self player (even a fake ReplayMod player with our UUID), fallback to local config if missing
        if (playerUuid.equals(Minecraft.getInstance().getUser().getProfileId())) {
            return PLAYER_MODELS.getOrDefault(playerUuid, EFModelConfig.getSelectedModelId());
        }
        
        return PLAYER_MODELS.getOrDefault(playerUuid, "player");
    }

    /** Sets the temporary preview model ID (e.g., when hovering in the UI). */
    public static void setPreviewModel(String modelId) {
        if (modelId == null ? previewModelId != null : !modelId.equals(previewModelId)) {
            previewModelId = modelId;
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.refreshDimensions();
            }
        }
    }

    /** Clears the preview model ID. */
    public static void clearPreviewModel() {
        setPreviewModel(null);
    }

    /**
     * Called by the S2CModelSyncPacket to update a player's model on this client.
     */
    public static void setPlayerModel(UUID playerUuid, String modelId) {
        PLAYER_MODELS.put(playerUuid, modelId);
    }

    /**
     * Clear the tracker when logging out so we don't leak memory or carry over
     * state to other servers.
     */
    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        PLAYER_MODELS.clear();
    }
    
    /**
     * When logging in to a server, we immediately set our own local model from the config,
     * so it renders correctly before the server responds.
     */
    @SubscribeEvent
    public static void onClientLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        if (event.getPlayer() != null) {
            PLAYER_MODELS.put(event.getPlayer().getUUID(), EFModelConfig.getSelectedModelId());
        }
    }
}
