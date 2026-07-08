package net.zioxs.efmodel.api;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.client.mesh.HumanoidMesh;

import java.util.function.Supplier;

/**
 * Fired on the Mod event bus ({@code FMLJavaModLoadingContext.get().getModEventBus()}) during mod setup.
 *
 * <p>Subscribe to this event to register custom EpicFight player model presets
 * that will appear in the in-game Model Switcher screen (default keybind: M).
 *
 * <h3>Example usage in an addon mod:</h3>
 * <pre>{@code
 * // Register your class on the MOD bus
 * @EventBusSubscriber(modid = "myaddon", bus = Mod.EventBusSubscriber.Bus.MOD)
 * public class MyAddonEvents {
 *
 *     @SubscribeEvent
 *     public static void onRegisterEFModels(RegisterEFModelsEvent event) {
 *         event.register(
 *             event.newPreset("my_model", "My Custom Model")
 *                  .armature(() -> Armatures.SKELETON)
 *                  .mesh(() -> Meshes.SKELETON)
 *                  .texture("myaddon:textures/entity/my_model.png")
 *                  .build()
 *         );
 *     }
 * }
 * }</pre>
 *
 * <h3>Notes:</h3>
 * <ul>
 *   <li>Null armature / mesh / texture means "use EpicFight's default player value".</li>
 *   <li>Preset IDs must be unique. Duplicate IDs overwrite earlier entries.</li>
 *   <li>Armature changes take full effect on next world load;
 *       mesh and texture changes are immediate.</li>
 * </ul>
 */
public class RegisterEFModelsEvent extends Event implements IModBusEvent {

    /**
     * Registers a {@link ModelPreset} into the EFModel registry.
     * Use {@link #newPreset(String, String)} for a fluent builder, or construct
     * {@link ModelPreset} directly if you prefer.
     *
     * @param preset the preset to register; must not be {@code null}
     */
    public void register(ModelPreset preset) {
        ModelRegistry.register(preset);
    }

    /**
     * Returns a fluent {@link ModelPreset.Builder} pre-filled with the given id and display name.
     * Call {@link ModelPreset.Builder#build()} to obtain the finished {@link ModelPreset},
     * then pass it to {@link #register(ModelPreset)}.
     *
     * @param id          unique identifier (lowercase, no spaces), e.g. {@code "my_skeleton"}
     * @param displayName human-readable name shown in the Model Switcher UI
     */
    public ModelPreset.Builder newPreset(String id, String displayName) {
        return new ModelPreset.Builder(id, displayName);
    }
}
