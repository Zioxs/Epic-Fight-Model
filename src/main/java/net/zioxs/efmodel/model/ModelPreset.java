package net.zioxs.efmodel.model;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.client.mesh.HumanoidMesh;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import yesman.epicfight.api.animation.LivingMotion;
import yesman.epicfight.api.animation.types.StaticAnimation;

/**
 * Represents a selectable EpicFight player model preset.
 *
 * <p>Each component (armature, mesh, texture) is optional — a {@code null} supplier
 * means "no override; use EpicFight's default player value for this component".
 *
 * <p>Use {@link Builder} for convenient fluent construction:
 * <pre>{@code
 * ModelPreset preset = new ModelPreset.Builder("skeleton", "Skeleton")
 *     .armature(() -> Armatures.SKELETON)
 *     .mesh(() -> Meshes.SKELETON)
 *     .texture("minecraft:textures/entity/skeleton/skeleton.png")
 *     .build();
 * }</pre>
 */
public class ModelPreset {

    private final String id;
    private final String displayName;

    /** Null → use EpicFight's default player armature */
    @Nullable private final Supplier<AssetAccessor<? extends Armature>> armatureSupplier;
    /** Null → use EpicFight's default player mesh */
    @Nullable private final Supplier<AssetAccessor<HumanoidMesh>> meshSupplier;
    /** Null → use the player's own skin texture */
    @Nullable private final ResourceLocation texture;

    /** Defaults to 1.0f if null */
    @Nullable private final Float hitboxScale;
    /** Defaults to 1.0f if null */
    @Nullable private final Float modelScale;

    private final boolean hideArmor;
    private final boolean hideElytra;
    private final Map<LivingMotion, AnimationManager.AnimationAccessor<? extends StaticAnimation>> livingMotions;

    public ModelPreset(String id, String displayName,
                       @Nullable Supplier<AssetAccessor<? extends Armature>> armatureSupplier,
                       @Nullable Supplier<AssetAccessor<HumanoidMesh>> meshSupplier,
                       @Nullable ResourceLocation texture,
                       @Nullable Float hitboxScale,
                       @Nullable Float modelScale,
                       boolean hideArmor,
                       boolean hideElytra,
                       Map<LivingMotion, AnimationManager.AnimationAccessor<? extends StaticAnimation>> livingMotions) {
        this.id = id;
        this.displayName = displayName;
        this.armatureSupplier = armatureSupplier;
        this.meshSupplier = meshSupplier;
        this.texture = texture;
        this.hitboxScale = hitboxScale;
        this.modelScale = modelScale;
        this.hideArmor = hideArmor;
        this.hideElytra = hideElytra;
        this.livingMotions = livingMotions;
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public String getId()          { return id; }
    public String getDisplayName() { return displayName; }

    public boolean hasArmatureOverride() { return armatureSupplier != null; }
    public boolean hasMeshOverride()     { return meshSupplier != null; }
    public boolean hasTextureOverride()  { return texture != null; }

    @Nullable public AssetAccessor<? extends Armature> getArmature() {
        return armatureSupplier != null ? armatureSupplier.get() : null;
    }

    @Nullable public AssetAccessor<HumanoidMesh> getMesh() {
        return meshSupplier != null ? meshSupplier.get() : null;
    }

    @Nullable public ResourceLocation getTexture() { return texture; }
    
    public float getHitboxScale() { return hitboxScale != null ? hitboxScale : 1.0f; }
    public float getModelScale()  { return modelScale != null ? modelScale : 1.0f; }
    public boolean shouldHideArmor() { return hideArmor; }
    public boolean shouldHideElytra() { return hideElytra; }

    public boolean hasLivingMotions() { return !livingMotions.isEmpty(); }

    @Nullable public AnimationManager.AnimationAccessor<? extends StaticAnimation> getLivingMotionOverride(LivingMotion motion) {
        return livingMotions.get(motion);
    }

    // ── Builder ───────────────────────────────────────────────────────────────

    /**
     * Fluent builder for {@link ModelPreset}.
     *
     * <p>All component setters are optional. Omitting a setter leaves the
     * corresponding component as {@code null} (no override).
     */
    public static final class Builder {

        private final String id;
        private final String displayName;

        @Nullable private Supplier<AssetAccessor<? extends Armature>> armatureSupplier;
        @Nullable private Supplier<AssetAccessor<HumanoidMesh>>       meshSupplier;
        @Nullable private ResourceLocation                             texture;
        @Nullable private Float                                        hitboxScale;
        @Nullable private Float                                        modelScale;
        private boolean                                                hideArmor;
        private boolean                                                hideElytra;
        private final Map<LivingMotion, AnimationManager.AnimationAccessor<? extends StaticAnimation>>               livingMotions = new HashMap<>();

        /**
         * @param id          unique identifier (lowercase, no spaces)
         * @param displayName human-readable name shown in the Model Switcher UI
         */
        public Builder(String id, String displayName) {
            this.id = id;
            this.displayName = displayName;
        }

        /**
         * Sets the EpicFight armature supplier.
         * Use a lambda to avoid eager class-loading: {@code () -> Armatures.SKELETON}.
         */
        public Builder armature(Supplier<AssetAccessor<? extends Armature>> supplier) {
            this.armatureSupplier = supplier;
            return this;
        }

        /**
         * Sets the EpicFight mesh supplier.
         * Use a lambda to avoid eager class-loading: {@code () -> Meshes.SKELETON}.
         */
        public Builder mesh(Supplier<AssetAccessor<HumanoidMesh>> supplier) {
            this.meshSupplier = supplier;
            return this;
        }

        /**
         * Sets the texture as a {@link ResourceLocation}.
         */
        public Builder texture(ResourceLocation location) {
            this.texture = location;
            return this;
        }

        /**
         * Sets the texture from a resource location string, e.g.
         * {@code "minecraft:textures/entity/skeleton/skeleton.png"}.
         */
        public Builder texture(String resourceLocation) {
            this.texture = ResourceLocation.parse(resourceLocation);
            return this;
        }
        
        /**
         * Sets both hitbox and model scale at once.
         */
        public Builder scale(float scale) {
            this.hitboxScale = scale;
            this.modelScale = scale;
            return this;
        }

        /** Sets the physical hitbox scale. */
        public Builder hitboxScale(float scale) {
            this.hitboxScale = scale;
            return this;
        }

        /** Sets the visual rendering scale. */
        public Builder modelScale(float scale) {
            this.modelScale = scale;
            return this;
        }

        /** Disables rendering of armor (both Vanilla and Epic Fight). */
        public Builder hideArmor(boolean hide) {
            this.hideArmor = hide;
            return this;
        }

        /** Disables rendering of elytra (Vanilla). */
        public Builder hideElytra(boolean hide) {
            this.hideElytra = hide;
            return this;
        }

        /** Adds a custom LivingMotion animation to this preset. */
        public Builder addLivingMotion(LivingMotion motion, AnimationManager.AnimationAccessor<? extends StaticAnimation> animation) {
            this.livingMotions.put(motion, animation);
            return this;
        }

        /** Constructs the {@link ModelPreset}. */
        public ModelPreset build() {
            return new ModelPreset(id, displayName, armatureSupplier, meshSupplier, texture, hitboxScale, modelScale, hideArmor, hideElytra, livingMotions);
        }
    }
}
