package net.zioxs.efmodel.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.zioxs.efmodel.EFModel;
import net.zioxs.efmodel.model.ArmatureRuntimeUpdater;
import net.zioxs.efmodel.network.EFModelNetwork;
import net.zioxs.efmodel.network.S2CModelSyncPacket;

@Mod.EventBusSubscriber(modid = EFModel.MODID)
public class ServerEventHandler {

    /**
     * When a player logs in, send them their own model ID (if it was saved from a previous session).
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            String modelId = ServerModelData.getPlayerModel(player);
            EFModelNetwork.sendToPlayer(new S2CModelSyncPacket(player.getUUID(), modelId), player);
            
            // Apply custom armature to the server's Epic Fight patch for accurate hitboxes
            ArmatureRuntimeUpdater.applyArmatureForModel(player, modelId);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer trackingPlayer) {
            String modelId = ServerModelData.getModel(event.getTarget());
            if (modelId != null && !modelId.isEmpty() && !"player".equals(modelId)) {
                if (event.getTarget() instanceof Player trackedPlayer) {
                    EFModelNetwork.sendToPlayer(new S2CModelSyncPacket(trackedPlayer.getUUID(), modelId), trackingPlayer);
                } else {
                    EFModelNetwork.sendToPlayer(new net.zioxs.efmodel.network.S2CEntityModelSyncPacket(event.getTarget().getId(), modelId), trackingPlayer);
                }
            } else if (event.getTarget() instanceof Player trackedPlayer) {
                // Default player model
                modelId = ServerModelData.getPlayerModel(trackedPlayer);
                EFModelNetwork.sendToPlayer(new S2CModelSyncPacket(trackedPlayer.getUUID(), modelId), trackingPlayer);
            }
        }
    }

    /**
     * When a player dies and respawns (or returns from the End), copy their persistent data
     * to the new player entity instance.
     */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() || !event.isWasDeath()) { // Copy on both death and dimension change
            Player original = event.getOriginal();
            Player clone = event.getEntity();
            
            String modelId = ServerModelData.getPlayerModel(original);
            clone.getPersistentData().putString("EFModel_SelectedID", modelId);
            
            // Apply custom armature to the new clone's server patch
            ArmatureRuntimeUpdater.applyArmatureForModel(clone, modelId);
            
            // Note: StartTracking handles syncing to others, but we need to sync to the clone itself
            if (clone instanceof ServerPlayer serverClone) {
                EFModelNetwork.sendToPlayer(new S2CModelSyncPacket(clone.getUUID(), modelId), serverClone);
            }
        }
    }

    /**
     * Register commands.
     */
    @SubscribeEvent
    public static void onRegisterCommands(net.minecraftforge.event.RegisterCommandsEvent event) {
        net.zioxs.efmodel.command.EFModelCommand.register(event.getDispatcher());
    }
}
