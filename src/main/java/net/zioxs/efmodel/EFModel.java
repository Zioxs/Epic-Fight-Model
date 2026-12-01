package net.zioxs.efmodel;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.zioxs.efmodel.api.RegisterEFModelsEvent;
import net.zioxs.efmodel.config.EFModelConfig;
import net.zioxs.efmodel.epicfight.gameasset.EFModelArmatures;
import net.zioxs.efmodel.epicfight.gameasset.EFModelMeshes;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;
import org.slf4j.Logger;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.gameasset.Armatures;

@Mod(EFModel.MODID)
public class EFModel {

    public static final String MODID = "efmodel";
    private static final Logger LOGGER = LogUtils.getLogger();

    public EFModel() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Load persisted model selection from config/efmodel/settings.json
        EFModelConfig.load();

        // Register lifecycle listeners
        modEventBus.addListener(this::onCommonSetup);

        LOGGER.info("[EFModel] Loaded. Active model: '{}'", EFModelConfig.getSelectedModelId());
    }

    /**
     * Registers EFModel's built-in presets.
     * Called explicitly before firing the event to addons to guarantee they load first.
     */
    private static void onRegisterBuiltinModels(RegisterEFModelsEvent event) {
        // PLAYER — no overrides; uses EpicFight's default humanoid rig + player's own skin
        event.register(new ModelPreset("player", "Player (Default)", null, null, null, null, null, false, false, null));

        // SKELETON
        event.register(event.newPreset("skeleton", "Skeleton")
                .armature(() -> Armatures.SKELETON)
                .mesh(() -> Meshes.SKELETON)
                .texture("minecraft:textures/entity/skeleton/skeleton.png")
                .build());

        // WITHER SKELETON — same rig as skeleton, different texture, but taller
        event.register(event.newPreset("wither_skeleton", "Wither Skeleton")
                .armature(() -> Armatures.SKELETON)
                .mesh(() -> Meshes.SKELETON)
                .texture("minecraft:textures/entity/skeleton/wither_skeleton.png")
                .scale(1.25f)
                .addLivingMotion(LivingMotions.WALK, Animations.WITHER_SKELETON_WALK)
                .addLivingMotion(LivingMotions.RUN, Animations.WITHER_SKELETON_CHASE)
                .build());

        event.register(event.newPreset("rosaria", "Rosaria")
                .armature(() -> EFModelArmatures.ROSARIA)
                .mesh(() -> EFModelMeshes.ROSARIA)
                .texture(ResourceLocation.fromNamespaceAndPath(EFModel.MODID, "textures/efmodel/rosaria.png"))
                .modelScale(0.75F)
                .hideElytra(true)
                .hideArmor(true)
                .build());

        event.register(event.newPreset("anon_chihaya", "Anon Chihaya")
                .armature(() -> EFModelArmatures.ANON_CHIHAYA)
                .mesh(() -> EFModelMeshes.ANON_CHIHAYA)
                .texture(ResourceLocation.fromNamespaceAndPath(EFModel.MODID, "textures/efmodel/anon_chihaya.png"))
                .modelScale(0.8F)
                .hideElytra(true)
                .hideArmor(true)
                .build());

        event.register(event.newPreset("girl", "Girl")
                .armature(() -> EFModelArmatures.GIRL)
                .mesh(() -> EFModelMeshes.GIRL)
                .texture(ResourceLocation.fromNamespaceAndPath(EFModel.MODID, "textures/efmodel/girl.png"))
                .modelScale(1.0F)
                .hideElytra(true)
                .hideArmor(true)
                .build());

        LOGGER.info("[EFModel] Registered {} built-in preset(s).", ModelRegistry.getAll().size());
    }
    /**
     * Runs during mod setup.
     *
     * <p>We fire {@link RegisterEFModelsEvent} synchronously here (NOT in enqueueWork).
     * This guarantees that our registry is fully populated before the deferred work
     * queue runs (which is where EpicFight registers its armatures).
     */
    private void onCommonSetup(FMLCommonSetupEvent event) {
        // Initialize network packets
        net.zioxs.efmodel.network.EFModelNetwork.init();
        
        RegisterEFModelsEvent registerEvent = new RegisterEFModelsEvent();
        
        // 1. Explicitly register built-ins first (no @SubscribeEvent magic needed)
        onRegisterBuiltinModels(registerEvent);

        // 2. Post to the MOD bus so addon mods can register theirs
        ModLoader.get().postEvent(registerEvent);
        
        LOGGER.info("[EFModel] Model registration complete. {} preset(s) available.",
                ModelRegistry.getAll().size());
    }
}
