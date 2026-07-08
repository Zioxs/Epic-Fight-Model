package net.zioxs.efmodel.server;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.zioxs.efmodel.network.EFModelNetwork;
import net.zioxs.efmodel.network.S2CModelSyncPacket;

public class ServerModelData {

    private static final String NBT_KEY = "EFModel_SelectedID";

    /**
     * Gets the model ID from the player's persistent data.
     * Defaults to "player" if not set.
     */
    public static String getPlayerModel(Player player) {
        CompoundTag persistentData = player.getPersistentData();
        if (persistentData.contains(NBT_KEY)) {
            return persistentData.getString(NBT_KEY);
        }
        return "player";
    }

    /**
     * Sets the model ID in the player's persistent data and broadcasts it to tracking clients.
     */
    public static void setPlayerModel(ServerPlayer player, String modelId) {
        player.getPersistentData().putString(NBT_KEY, modelId);
        
        // Broadcast the change to everyone tracking this player (and the player themselves)
        EFModelNetwork.sendToTrackingAndSelf(new S2CModelSyncPacket(player.getUUID(), modelId), player);
    }
}
