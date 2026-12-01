package net.zioxs.efmodel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.zioxs.efmodel.model.ArmatureRuntimeUpdater;
import net.zioxs.efmodel.server.ServerModelData;

import java.util.function.Supplier;

public record C2SModelSelectPacket(String modelId) {

    public C2SModelSelectPacket(FriendlyByteBuf buffer) {
        this(buffer.readUtf(256));
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.modelId());
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                // Update player's persistent data on the server
                ServerModelData.setPlayerModel(player, this.modelId());

                // Update server-side armature for hitboxes and traces
                ArmatureRuntimeUpdater.applyArmatureForModel(player, this.modelId());

                // Refresh server-side hitboxes to apply the new model's scale
                player.refreshDimensions();
            }
        });
        context.setPacketHandled(true);
    }
}
