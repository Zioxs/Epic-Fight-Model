package net.zioxs.efmodel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.NetworkEvent;
import net.zioxs.efmodel.client.ClientModelTracker;
import net.zioxs.efmodel.model.ArmatureRuntimeUpdater;

import java.util.function.Supplier;

public class S2CEntityModelSyncPacket {
    public final int entityId;
    public final String modelId;

    public S2CEntityModelSyncPacket(int entityId, String modelId) {
        this.entityId = entityId;
        this.modelId = modelId;
    }

    public S2CEntityModelSyncPacket(FriendlyByteBuf buffer) {
        this.entityId = buffer.readInt();
        this.modelId = buffer.readUtf(256);
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeInt(this.entityId);
        buffer.writeUtf(this.modelId);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.level != null) {
                Entity entity = mc.level.getEntity(this.entityId);
                if (entity != null) {
                    ClientModelTracker.setPlayerModel(entity.getUUID(), this.modelId);
                    entity.refreshDimensions();
                    
                    if (entity instanceof LivingEntity livingEntity) {
                        ArmatureRuntimeUpdater.applyArmatureForModel(livingEntity, this.modelId);
                    }
                }
            }
        });
        context.setPacketHandled(true);
    }
}
