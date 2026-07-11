package net.zioxs.efmodel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.zioxs.efmodel.server.ServerModelData;

import java.util.function.Supplier;

public class C2SModelSelectPacket {
    public final String modelId;

    public C2SModelSelectPacket(String modelId) {
        this.modelId = modelId;
    }

    public C2SModelSelectPacket(FriendlyByteBuf buffer) {
        this.modelId = buffer.readUtf(256);
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.modelId);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                // Update player's persistent data on the server
                ServerModelData.setPlayerModel(player, this.modelId);
                // Refresh server-side hitboxes to apply the new model's scale
                player.refreshDimensions();
                
                // Update server-side armature for hitboxes and traces
                net.zioxs.efmodel.model.ArmatureRuntimeUpdater.applyArmatureForModel(player, this.modelId);
            }
        });
        context.setPacketHandled(true);
    }
}
