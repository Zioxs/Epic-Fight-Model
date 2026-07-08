package net.zioxs.efmodel.config;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.*;
import java.nio.file.*;

public class EFModelConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Path CONFIG_DIR = FMLPaths.CONFIGDIR.get().resolve("efmodel");
    private static final Path SETTINGS_FILE = CONFIG_DIR.resolve("settings.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static String selectedModelId = "skeleton";

    public static String getSelectedModelId() {
        return selectedModelId;
    }

    public static void setSelectedModelId(String id) {
        selectedModelId = id;
    }

    public static void load() {
        if (!Files.exists(SETTINGS_FILE)) {
            save(); // Write defaults on first launch
            return;
        }
        try (Reader reader = Files.newBufferedReader(SETTINGS_FILE)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json.has("selected")) {
                selectedModelId = json.get("selected").getAsString();
                LOGGER.info("[EFModel] Loaded model selection: {}", selectedModelId);
            }
        } catch (Exception e) {
            LOGGER.error("[EFModel] Failed to load config: {}", e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_DIR);
            JsonObject json = new JsonObject();
            json.addProperty("selected", selectedModelId);
            try (Writer writer = Files.newBufferedWriter(SETTINGS_FILE)) {
                GSON.toJson(json, writer);
            }
        } catch (Exception e) {
            LOGGER.error("[EFModel] Failed to save config: {}", e.getMessage());
        }
    }

}
