package net.zioxs.efmodel.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.simple.SimpleChannel;
import net.zioxs.efmodel.EFModel;
import net.zioxs.efmodel.compat.ReplayFightCompat;

public class EFModelNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(EFModel.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void init() {
        int id = 0;

        CHANNEL.messageBuilder(C2SModelSelectPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(C2SModelSelectPacket::new)
                .encoder(C2SModelSelectPacket::toBytes)
                .consumerMainThread(C2SModelSelectPacket::handle)
                .add();

        CHANNEL.messageBuilder(S2CModelSyncPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(S2CModelSyncPacket::new)
                .encoder(S2CModelSyncPacket::toBytes)
                .consumerMainThread(S2CModelSyncPacket::handle)
                .add();

        CHANNEL.messageBuilder(S2CEntityModelSyncPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(S2CEntityModelSyncPacket::new)
                .encoder(S2CEntityModelSyncPacket::toBytes)
                .consumerMainThread(S2CEntityModelSyncPacket::handle)
                .add();
    }

    /**
     * Sends a packet to the server.
     */
    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }

    /**
     * Sends a packet to all clients tracking a specific player, AND the player themselves.
     */
    public static void sendToTrackingAndSelf(Object packet, ServerPlayer player) {
        ReplayFightCompat.savePacketToReplay(packet);
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), packet);
    }

    /**
     * Sends a packet to a specific player.
     */
    public static void sendToPlayer(Object packet, ServerPlayer player) {
        ReplayFightCompat.savePacketToReplay(packet);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    /**
     * Sends a packet to all clients tracking an entity.
     */
    public static void sendToTrackingEntity(Object packet, Entity entity) {
        ReplayFightCompat.savePacketToReplay(packet);
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), packet);
    }
}
