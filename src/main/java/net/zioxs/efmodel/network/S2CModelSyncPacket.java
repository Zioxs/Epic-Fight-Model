package net.zioxs.efmodel.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.zioxs.efmodel.client.ClientModelTracker;
import net.zioxs.efmodel.model.ArmatureRuntimeUpdater;

import java.util.UUID;
import java.util.function.Supplier;

public class S2CModelSyncPacket {
    public final UUID playerUuid;
    public final String modelId;

    public S2CModelSyncPacket(UUID playerUuid, String modelId) {
        this.playerUuid = playerUuid;
        this.modelId = modelId;
    }

    public S2CModelSyncPacket(FriendlyByteBuf buffer) {
        this.playerUuid = buffer.readUUID();
        this.modelId = buffer.readUtf(256);
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeUUID(this.playerUuid);
        buffer.writeUtf(this.modelId);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            // Handled on the client main thread
            ClientModelTracker.setPlayerModel(this.playerUuid, this.modelId);
            
            // Refresh client-side hitboxes/eye height
            Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.level != null) {
                Player player = mc.level.getPlayerByUUID(this.playerUuid);
                if (player != null) {
                    player.refreshDimensions();
                    
                    // Update client-side armature for other players visually
                    ArmatureRuntimeUpdater.applyArmatureForModel(player, this.modelId);
                }
            }
        });
        context.setPacketHandled(true);
    }
}
