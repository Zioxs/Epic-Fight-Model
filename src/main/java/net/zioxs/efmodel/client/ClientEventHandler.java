package net.zioxs.efmodel.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Defines the Model Switcher keybind (default: M).
 * Registration is performed by EFModel via the mod event bus.
 */
public class ClientEventHandler {

    public static final KeyMapping MODEL_SWITCHER_KEY = new KeyMapping(
            "key.efmodel.open_model_switcher",   // Translation key (add to en_us.json for localization)
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            "key.categories.efmodel"             // Category shown in Controls settings
    );

    /** Called from EFModel on the mod event bus. */
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(MODEL_SWITCHER_KEY);
    }
}
