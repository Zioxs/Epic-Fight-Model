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

    /**
     * Gets the model ID for a specific player being rendered on this client.
     */
    public static String getModelFor(UUID playerUuid) {
        // For the local player, we can fall back to the config if not synced yet,
        // but generally the server is the source of truth once connected.
        return PLAYER_MODELS.getOrDefault(playerUuid, "player");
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
