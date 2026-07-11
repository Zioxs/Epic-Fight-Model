package net.zioxs.efmodel.compat;

import net.minecraft.network.protocol.Packet;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkDirection;
import net.zioxs.efmodel.network.EFModelNetwork;

public class ReplayFightCompat {

    private static boolean isReplayFightLoaded = false;
    private static boolean initialized = false;

    public static void checkReplayFight() {
        if (!initialized) {
            isReplayFightLoaded = ModList.get().isLoaded("replaymod");
            initialized = true;
        }
    }

    public static void savePacketToReplay(Object packetMsg) {
        checkReplayFight();
        if (!isReplayFightLoaded) return;

        Packet<?> vanillaPacket = EFModelNetwork.CHANNEL.toVanillaPacket(packetMsg, NetworkDirection.PLAY_TO_CLIENT);
        com.replaymod.recording.ReplayModRecording.instance.getConnectionEventHandler().getPacketListener().save(vanillaPacket);
    }
}
