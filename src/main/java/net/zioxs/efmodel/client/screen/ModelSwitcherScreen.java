package net.zioxs.efmodel.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.zioxs.efmodel.client.ClientModelTracker;
import net.zioxs.efmodel.config.EFModelConfig;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;
import net.zioxs.efmodel.network.C2SModelSelectPacket;
import net.zioxs.efmodel.network.EFModelNetwork;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.api.client.model.Mesh;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.mesh.HumanoidMesh;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Grid based model selector. Every card renders its own 3D preview of the model's mesh.
 */
public class ModelSwitcherScreen extends Screen {

    // ── Layout ────────────────────────────────────────────────────────────────
    private static final int COLUMNS     = 4;
    private static final int CARD_W      = 94;
    private static final int CARD_H      = 124;
    private static final int CARD_GAP    = 8;
    private static final int PANEL_PAD   = 18;
    private static final int HEADER_H    = 40;
    private static final int FOOTER_H    = 20;
    private static final int MAX_PANEL_H = 300;
    private static final float REST_YAW    = 200f;  // pose when not hovered
    private static final float SPIN_SPEED  = 70f;   // degrees per second while hovered
    private static final float RETURN_RATE = 7f;    // higher = snappier return to rest
    private static final int LABEL_H     = 28;   // name + status area at the bottom of a card

    private static final int GRID_W  = COLUMNS * CARD_W + (COLUMNS - 1) * CARD_GAP;
    private static final int PANEL_W = GRID_W + PANEL_PAD * 2 + 8;

    // ── Color palette (single-tone dark, neutral greys) ───────────────────────
    private static final int C_OVERLAY      = 0xA0000000;
    private static final int C_PANEL        = 0xFF121212;
    private static final int C_CARD         = 0xFF1A1A1A;
    private static final int C_CARD_HOVER   = 0xFF222222;
    private static final int C_CARD_SEL     = 0xFF262626;
    private static final int C_LINE         = 0xFF2A2A2A;
    private static final int C_LINE_HOVER   = 0xFF4A4A4A;
    private static final int C_LINE_SEL     = 0xFFE6E6E6;
    private static final int C_TEXT         = 0xFFE6E6E6;
    private static final int C_TEXT_DIM     = 0xFF7A7A7A;

    // ── State ─────────────────────────────────────────────────────────────────
    private final List<ModelPreset> presets = new ArrayList<>();
    private String selectedId;

    /** Per-card rotation (degrees), so every card spins and returns on its own. */
    private final Map<String, Float> cardYaw = new HashMap<>();
    private long lastFrameMs = Util.getMillis();
    private float frameDt = 0f;

    private double scrollOffset = 0;
    private int maxScroll = 0;

    // Computed in init()
    private int panelX, panelY, panelH, gridX, gridY, gridViewH;

    public ModelSwitcherScreen() {
        super(Component.literal("Model Switcher"));
        this.presets.addAll(ModelRegistry.getAll());

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            this.selectedId = ClientModelTracker.getModelFor(mc.player.getUUID());
        } else {
            this.selectedId = EFModelConfig.getSelectedModelId();
        }
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    protected void init() {
        panelH = Math.min(MAX_PANEL_H, this.height - 20);

        panelX    = (this.width - PANEL_W) / 2;
        panelY    = (this.height - panelH) / 2;
        gridX     = panelX + (PANEL_W - 8 - GRID_W) / 2;
        gridY     = panelY + HEADER_H + 10;
        gridViewH = panelH - HEADER_H - FOOTER_H - 14;

        int rows = (presets.size() + COLUMNS - 1) / COLUMNS;
        int totalH = rows * CARD_H + Math.max(0, rows - 1) * CARD_GAP;
        maxScroll = Math.max(0, totalH - gridViewH);
        scrollOffset = Mth.clamp(scrollOffset, 0, maxScroll);
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        long now = Util.getMillis();
        frameDt = Math.min((now - lastFrameMs) / 1000f, 0.1f);
        lastFrameMs = now;

        g.fill(0, 0, this.width, this.height, C_OVERLAY);
        g.fill(panelX, panelY, panelX + PANEL_W, panelY + panelH, C_PANEL);
        outline(g, panelX, panelY, PANEL_W, panelH, C_LINE);

        g.drawString(this.font, "Models", panelX + PANEL_PAD, panelY + 16, C_TEXT, false);
        String count = presets.size() + (presets.size() == 1 ? " model" : " models");
        g.drawString(this.font, count, panelX + PANEL_W - PANEL_PAD - this.font.width(count), panelY + 16, C_TEXT_DIM, false);
        g.fill(panelX + PANEL_PAD, panelY + HEADER_H - 6, panelX + PANEL_W - PANEL_PAD, panelY + HEADER_H - 5, C_LINE);

        // Cards (clipped to grid viewport)
        g.enableScissor(panelX, gridY, panelX + PANEL_W, gridY + gridViewH);
        for (int i = 0; i < presets.size(); i++) {
            renderCard(g, presets.get(i), i, mx, my);
        }
        g.disableScissor();

        // Scrollbar
        if (maxScroll > 0) {
            int sx = panelX + PANEL_W - 8;
            int barH = Math.max(20, (int) ((gridViewH / (float) (gridViewH + maxScroll)) * gridViewH));
            int barY = gridY + (int) ((scrollOffset / maxScroll) * (gridViewH - barH));
            g.fill(sx, gridY, sx + 2, gridY + gridViewH, C_CARD);
            g.fill(sx, barY, sx + 2, barY + barH, C_LINE_HOVER);
        }

        g.drawCenteredString(this.font, "ESC to close", panelX + PANEL_W / 2, panelY + panelH - FOOTER_H + 4, C_TEXT_DIM);

        super.render(g, mx, my, pt);
    }

    private int cardX(int index) {
        return gridX + (index % COLUMNS) * (CARD_W + CARD_GAP);
    }

    private int cardY(int index) {
        return gridY + (index / COLUMNS) * (CARD_H + CARD_GAP) - (int) scrollOffset;
    }

    private boolean isOverCard(int index, double mx, double my) {
        int x = cardX(index), y = cardY(index);
        return mx >= x && mx < x + CARD_W && my >= y && my < y + CARD_H
                && my >= gridY && my < gridY + gridViewH;
    }

    private void renderCard(GuiGraphics g, ModelPreset preset, int index, int mx, int my) {
        int x = cardX(index), y = cardY(index);
        // Skip cards fully outside the viewport
        if (y + CARD_H < gridY || y > gridY + gridViewH) return;

        boolean selected = preset.getId().equals(selectedId);
        boolean hovered  = isOverCard(index, mx, my);

        // Flat card, border only on hover / selected
        g.fill(x, y, x + CARD_W, y + CARD_H, selected ? C_CARD_SEL : (hovered ? C_CARD_HOVER : C_CARD));
        outline(g, x, y, CARD_W, CARD_H, selected ? C_LINE_SEL : (hovered ? C_LINE_HOVER : C_LINE));

        // 3D preview (no separate box, same tone as the card)
        int px = x + 4, py = y + 4, pw = CARD_W - 8, ph = CARD_H - LABEL_H - 8;
        float yaw = cardYaw.getOrDefault(preset.getId(), REST_YAW);
        if (hovered || selected) {
            yaw += SPIN_SPEED * frameDt;
        } else {
            // ease back to the rest pose along the shortest arc
            float diff = Mth.wrapDegrees(REST_YAW - yaw);
            yaw += diff * (1f - (float) Math.exp(-RETURN_RATE * frameDt));
            if (Math.abs(diff) < 0.05f) yaw = REST_YAW;
        }
        yaw = Mth.wrapDegrees(yaw);
        cardYaw.put(preset.getId(), yaw);
        g.enableScissor(px, Math.max(py, gridY), px + pw, Math.min(py + ph, gridY + gridViewH));
        renderModel3D(g, preset, px + pw / 2, py + ph - 6, (ph - 14) / 1.95f, yaw);
        g.disableScissor();

        // Name + ID
        int ly = y + CARD_H - LABEL_H + 3;
        String name = this.font.plainSubstrByWidth(preset.getDisplayName(), CARD_W - 8);
        String id = this.font.plainSubstrByWidth(preset.getId(), CARD_W - 8);
        g.drawCenteredString(this.font, name, x + CARD_W / 2, ly, selected ? C_LINE_SEL : C_TEXT);
        g.drawCenteredString(this.font, id, x + CARD_W / 2, ly + 11, C_TEXT_DIM);
    }

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    /** Draws the preset's mesh in bind pose, rotated by {@code yaw}, with feet at (cx, feetY). */
    private void renderModel3D(GuiGraphics g, ModelPreset preset, int cx, int feetY, float scale, float yaw) {
        Minecraft mc = Minecraft.getInstance();
        HumanoidMesh mesh = resolveMesh(preset, mc);
        if (mesh == null) return;

        ResourceLocation tex = preset.getTexture();
        if (tex == null && mc.player != null) tex = mc.player.getSkinTextureLocation();
        if (tex == null) return;

        float s = scale * Mth.clamp(preset.getModelScale(), 0.5f, 1.0f);

        g.flush();
        mesh.initialize();
        if (!preset.hasMeshOverride()) applyPlayerSkinLayers(mesh, mc);

        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(cx, feetY, 150);
        pose.scale(s, -s, s);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));

        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
        RenderSystem.setShaderTexture(0, tex);

        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        Armature armature = null;
        OpenMatrix4f[] poseMatrices = null;
        try {
            AssetAccessor<? extends Armature> armAcc = preset.getArmature();
            armature = armAcc != null ? armAcc.get() : Armatures.BIPED.get();
            StaticAnimation idle = resolveIdle(preset);
            if (armature != null && idle != null) {
                float total = Math.max(idle.getTotalTime(), 0.05F);
                float time = (Util.getMillis() % (long) (total * 1000L)) / 1000F;
                poseMatrices = armature.getPoseAsTransformMatrix(idle.getRawPose(time), false);
            }
        } catch (Throwable ignored) {
            poseMatrices = null;
        }

        if (poseMatrices != null) {
            mesh.drawPosed(pose, bb, Mesh.DrawingFunction.POSITION_TEX_COLOR_NORMAL, -1,
                    0.9411F, 0.9411F, 0.9411F, 1.0F, OverlayTexture.NO_OVERLAY, armature, poseMatrices);
        } else {
            mesh.draw(pose, bb, Mesh.DrawingFunction.POSITION_TEX_COLOR_NORMAL, -1,
                    0.9411F, 0.9411F, 0.9411F, 1.0F, OverlayTexture.NO_OVERLAY);
        }
        BufferUploader.drawWithShader(bb.end());

        pose.popPose();
        RenderSystem.enableCull();
        // Wipe depth so the GUI drawn afterwards isn't hidden behind the model's z=150 plane
        RenderSystem.clear(256, Minecraft.ON_OSX);
        RenderSystem.disableDepthTest();
    }

    /**
     * Same as Epic Fight's PPlayerRenderer#prepareModel: the default player mesh shows the
     * skin layers (hat, jacket, sleeves, pants) only if the player enabled them in Skin Customization.
     */
    private static void applyPlayerSkinLayers(HumanoidMesh mesh, Minecraft mc) {
        if (mc.player == null) return;
        mesh.head.setHidden(false);
        mesh.torso.setHidden(false);
        mesh.leftArm.setHidden(false);
        mesh.rightArm.setHidden(false);
        mesh.leftLeg.setHidden(false);
        mesh.rightLeg.setHidden(false);
        mesh.hat.setHidden(!mc.player.isModelPartShown(PlayerModelPart.HAT));
        mesh.jacket.setHidden(!mc.player.isModelPartShown(PlayerModelPart.JACKET));
        mesh.leftSleeve.setHidden(!mc.player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE));
        mesh.rightSleeve.setHidden(!mc.player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE));
        mesh.leftPants.setHidden(!mc.player.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG));
        mesh.rightPants.setHidden(!mc.player.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG));
    }

    /** The preset's IDLE living motion override, or Epic Fight's default biped idle. */
    private static StaticAnimation resolveIdle(ModelPreset preset) {
        var override = preset.getLivingMotionOverride(LivingMotions.IDLE);
        return override != null ? override.get() : Animations.BIPED_IDLE.get();
    }

    private static HumanoidMesh resolveMesh(ModelPreset preset, Minecraft mc) {
        try {
            AssetAccessor<HumanoidMesh> accessor = preset.getMesh();
            if (accessor == null) {
                boolean slim = mc.player != null && "slim".equals(mc.player.getModelName());
                accessor = slim ? Meshes.ALEX : Meshes.BIPED;
            }
            return accessor.get();
        } catch (Throwable t) {
            return null;
        }
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            for (int i = 0; i < presets.size(); i++) {
                if (isOverCard(i, mx, my)) {
                    applyPreset(presets.get(i).getId());
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (maxScroll > 0) {
            scrollOffset = Mth.clamp(scrollOffset - delta * (CARD_H + CARD_GAP) / 2.0, 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    // ── Model switching ───────────────────────────────────────────────────────

    private void applyPreset(String id) {
        this.selectedId = id;
        EFModelConfig.setSelectedModelId(id);
        EFModelConfig.save();
        net.zioxs.efmodel.client.ClientArmatureUpdater.updateForCurrentConfig();

        // Notify server so other players see the change
        if (this.minecraft != null && this.minecraft.player != null) {
            ClientModelTracker.setPlayerModel(this.minecraft.player.getUUID(), id);
            EFModelNetwork.sendToServer(new C2SModelSelectPacket(id));
        }
    }

    // ── Misc ──────────────────────────────────────────────────────────────────

    /** Return false so the game doesn't pause when this screen is open. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
