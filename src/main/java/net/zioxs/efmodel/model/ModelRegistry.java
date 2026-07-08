package net.zioxs.efmodel.model;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;

/**
 * Central registry for all EpicFight player model presets.
 *
 * <p>Presets are populated at mod setup time via {@link net.zioxs.efmodel.api.RegisterEFModelsEvent}.
 * EFModel's own built-in presets (Player, Skeleton, Wither Skeleton, Zombie) are registered at
 * {@link net.minecraftforge.eventbus.api.EventPriority#HIGH}, so they always appear before
 * addon presets (which use the default {@code NORMAL} priority).
 *
 * <p>Addon mods should register their presets via {@link net.zioxs.efmodel.api.RegisterEFModelsEvent}
 * rather than calling {@link #register(ModelPreset)} directly, to guarantee correct ordering.
 */
public class ModelRegistry {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** Insertion-ordered so the UI displays presets in registration order. */
    private static final LinkedHashMap<String, ModelPreset> REGISTRY = new LinkedHashMap<>();

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Registers a {@link ModelPreset}. Duplicate IDs overwrite earlier entries.
     * Prefer registering via {@link net.zioxs.efmodel.api.RegisterEFModelsEvent}
     * to guarantee ordering relative to built-in presets.
     */
    public static void register(ModelPreset preset) {
        REGISTRY.put(preset.getId(), preset);
        LOGGER.debug("[EFModel] Registered model preset: '{}'", preset.getId());
    }

    /**
     * Retrieves a preset by ID.
     * Falls back to {@code "skeleton"} if the ID is not found.
     * Returns {@code null} only if the registry is completely empty (should never happen
     * after normal startup, but guarded here to prevent {@link java.util.NoSuchElementException}).
     */
    @Nullable
    public static ModelPreset get(String id) {
        if (REGISTRY.isEmpty()) {
            LOGGER.error("[EFModel] ModelRegistry is empty when get('{}') was called! " +
                    "RegisterEFModelsEvent may not have fired yet.", id);
            return null;
        }
        ModelPreset preset = REGISTRY.get(id);
        if (preset == null) {
            LOGGER.warn("[EFModel] Unknown model id '{}', falling back to skeleton", id);
            preset = REGISTRY.getOrDefault("skeleton", REGISTRY.values().iterator().next());
        }
        return preset;
    }

    /** Returns an unmodifiable view of all registered presets in insertion order. */
    public static Collection<ModelPreset> getAll() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }
}
