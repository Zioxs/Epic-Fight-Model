package net.zioxs.efmodel.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.zioxs.efmodel.EFModel;
import net.zioxs.efmodel.client.screen.ModelSwitcherScreen;
import net.zioxs.efmodel.model.ArmatureRuntimeUpdater;
import org.lwjgl.glfw.GLFW;

public class ClientEventHandler {

    public static final KeyMapping MODEL_SWITCHER_KEY = new KeyMapping(
            "key.efmodel.open_model_switcher",   // Translation key (add to en_us.json for localization)
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            "key.categories.efmodel"             // Category shown in Controls settings
    );

    @Mod.EventBusSubscriber(modid = EFModel.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(MODEL_SWITCHER_KEY);
        }
    }

    @Mod.EventBusSubscriber(modid = EFModel.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeBusEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen == null) {
                while (MODEL_SWITCHER_KEY.consumeClick()) {
                    mc.setScreen(new ModelSwitcherScreen());
                }
            }
        }
        
        @SubscribeEvent
        public static void onEntityJoinLevel(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
            if (event.getLevel().isClientSide && event.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
                // Ensure the armature is instantly applied to the player (fixes ReplayMod fake players)
                String modelId = ClientModelTracker.getModelFor(player.getUUID());
                ArmatureRuntimeUpdater.applyArmatureForModel(player, modelId);
            }
        }
    }
}
