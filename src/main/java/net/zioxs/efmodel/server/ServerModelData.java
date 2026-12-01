package net.zioxs.efmodel.server;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.zioxs.efmodel.model.ArmatureRuntimeUpdater;
import net.zioxs.efmodel.network.EFModelNetwork;
import net.zioxs.efmodel.network.S2CEntityModelSyncPacket;
import net.zioxs.efmodel.network.S2CModelSyncPacket;

public class ServerModelData {

    private static final String NBT_KEY = "EFModel_SelectedID";

    /**
     * Gets the model ID from the entity's persistent data.
     * Defaults to "player" for players, or null/empty for other entities if not set.
     */
    public static String getModel(Entity entity) {
        CompoundTag persistentData = entity.getPersistentData();
        if (persistentData.contains(NBT_KEY)) {
            return persistentData.getString(NBT_KEY);
        }
        return entity instanceof Player ? "player" : null;
    }
    
    public static String getPlayerModel(Player player) {
        return getModel(player);
    }

    /**
     * Sets the model ID in the entity's persistent data and broadcasts it to tracking clients.
     */
    public static void setModel(Entity entity, String modelId) {
        entity.getPersistentData().putString(NBT_KEY, modelId);
        
        // Broadcast the change to everyone tracking this entity
        // If it's a ServerPlayer, EFModelNetwork needs to send to self as well
        if (entity instanceof ServerPlayer serverPlayer) {
            EFModelNetwork.sendToTrackingAndSelf(new S2CModelSyncPacket(entity.getUUID(), modelId), serverPlayer);
        } else {
            EFModelNetwork.sendToTrackingEntity(new S2CEntityModelSyncPacket(entity.getId(), modelId), entity);
        }
        
        // Update the hitboxes immediately if it's a living entity
        if (entity instanceof LivingEntity livingEntity) {
            ArmatureRuntimeUpdater.applyArmatureForModel(livingEntity, modelId);
        }
    }
    
    public static void setPlayerModel(ServerPlayer player, String modelId) {
        setModel(player, modelId);
    }
}
