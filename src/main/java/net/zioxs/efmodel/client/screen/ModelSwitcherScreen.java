package net.zioxs.efmodel.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.zioxs.efmodel.client.ClientModelTracker;
import net.zioxs.efmodel.config.EFModelConfig;
import net.zioxs.efmodel.model.ArmatureRuntimeUpdater;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;

import java.util.ArrayList;
import java.util.List;

public class ModelSwitcherScreen extends Screen {

    // ── Layout ────────────────────────────────────────────────────────────────
    private static final int PANEL_W      = 400; // Narrower panel
    private static final int CARD_W       = 200;
    private static final int CARD_H       = 52;
    private static final int CARD_GAP     = 6;
    private static final int PANEL_PAD    = 18;
    private static final int HEADER_H     = 42;
    private static final int FOOTER_H     = 20;
    private static final int MAX_PANEL_H  = 250;

    // ── Color palette (dark ocean theme) ──────────────────────────────────────
    private static final int C_OVERLAY       = 0xB4000000;
    private static final int C_PANEL         = 0xFF0A1628;
    private static final int C_HEADER_TOP    = 0xFF173B5E;
    private static final int C_HEADER_BOT    = 0xFF0A1628;
    private static final int C_CARD          = 0xFF0F2035;
    private static final int C_CARD_HOVER    = 0xFF162C47;
    private static final int C_CARD_SELECTED = 0xFF1A3A5C;
    private static final int C_ACCENT        = 0xFF4DC8D4;   // teal
    private static final int C_ACCENT_GREEN  = 0xFF6ECFA7;   // mint
    private static final int C_BORDER        = 0xFF1E3550;
    private static final int C_BORDER_SEL    = 0xFF4DC8D4;
    private static final int C_TEXT          = 0xFFDDE8F0;
    private static final int C_TEXT_DIM      = 0xFF6A8AA0;
    private static final int C_PANEL_SHADOW  = 0x55000000;

    // ── State ─────────────────────────────────────────────────────────────────
    private final List<ModelPreset> presets = new ArrayList<>();
    private String selectedId;
    private String lastPreviewId = null;
    
    private double scrollOffset = 0;
    private int maxScroll = 0;

    // Computed in init()
    private int panelX, panelY, panelH, cardsStartY, cardsHeight;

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
        panelH = Math.min(MAX_PANEL_H, this.height - 40);

        panelX      = (this.width  - PANEL_W) / 2;
        panelY      = (this.height - panelH) / 2;
        cardsStartY = panelY + HEADER_H + PANEL_PAD;
        cardsHeight = panelH - HEADER_H - FOOTER_H - (PANEL_PAD * 2);
        
        int totalCardsH = presets.size() * CARD_H + Math.max(0, presets.size() - 1) * CARD_GAP;
        maxScroll = Math.max(0, totalCardsH - cardsHeight);
    }
    
    @Override
    public void removed() {
        super.removed();
        ClientModelTracker.clearPreviewModel();
        ArmatureRuntimeUpdater.applyArmatureForModel(minecraft.player, this.selectedId);
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        // 1. Full-screen dim overlay
        g.fill(0, 0, this.width, this.height, C_OVERLAY);

        // 2. Drop shadow
        g.fill(panelX + 4, panelY + 4, panelX + PANEL_W + 4, panelY + panelH + 4, C_PANEL_SHADOW);

        // 3. Panel body
        g.fill(panelX, panelY, panelX + PANEL_W, panelY + panelH, C_PANEL);

        // 4. Header gradient
        g.fillGradient(panelX, panelY, panelX + PANEL_W, panelY + HEADER_H, C_HEADER_TOP, C_HEADER_BOT);

        // 5. Top accent bar (2px)
        g.fill(panelX, panelY, panelX + PANEL_W, panelY + 2, C_ACCENT);

        // 6. Title
        String title = "Model Switcher";
        g.drawCenteredString(this.font, title, panelX + PANEL_W / 2, panelY + (HEADER_H - 8) / 2, C_ACCENT);

        // 7. Subtitle
        String sub = "Select a model — changes apply instantly";
        g.drawCenteredString(this.font, sub, panelX + PANEL_W / 2, panelY + HEADER_H - 12, C_TEXT_DIM);

        // 8. Model cards (with clipping)
        g.enableScissor(panelX, cardsStartY, panelX + CARD_W + PANEL_PAD * 2, cardsStartY + cardsHeight);
        renderCards(g, mx, my);
        g.disableScissor();
        
        // Scrollbar
        if (maxScroll > 0) {
            int scrollX = panelX + PANEL_PAD + CARD_W + 4;
            int scrollBarH = Math.max(20, (int) ((cardsHeight / (float) (cardsHeight + maxScroll)) * cardsHeight));
            int scrollY = cardsStartY + (int) ((scrollOffset / maxScroll) * (cardsHeight - scrollBarH));
            g.fill(scrollX, cardsStartY, scrollX + 2, cardsStartY + cardsHeight, C_CARD);
            g.fill(scrollX, scrollY, scrollX + 2, scrollY + scrollBarH, C_BORDER_SEL);
        }

        // 9. Live Preview
        renderPreview(g, mx, my);

        // 10. Footer hint
        String hint = "Press  ESC  to close";
        g.drawCenteredString(this.font, hint, panelX + PANEL_W / 2, panelY + panelH - FOOTER_H + 4, C_TEXT_DIM);

        // 11. Bottom accent bar (2px)
        g.fill(panelX, panelY + panelH - 2, panelX + PANEL_W, panelY + panelH, C_ACCENT);

        super.render(g, mx, my, pt);
    }

    private void renderCards(GuiGraphics g, int mx, int my) {
        int cardX = panelX + PANEL_PAD;
        int cardY = cardsStartY - (int) scrollOffset;
        
        String hoveredId = null;

        for (ModelPreset preset : presets) {
            boolean selected = preset.getId().equals(selectedId);
            boolean hovered  = mx >= cardX && mx < cardX + CARD_W && my >= cardsStartY && my < cardsStartY + cardsHeight 
                               && my >= cardY && my < cardY + CARD_H;
                               
            if (hovered) {
                hoveredId = preset.getId();
            }

            // ── Card background ───────────────────────────────────────────────
            int bg = selected ? C_CARD_SELECTED : (hovered ? C_CARD_HOVER : C_CARD);
            g.fill(cardX, cardY, cardX + CARD_W, cardY + CARD_H, bg);

            // ── Borders ───────────────────────────────────────────────────────
            int bc = selected ? C_BORDER_SEL : C_BORDER;
            g.fill(cardX,              cardY,           cardX + CARD_W,     cardY + 1,      bc); // top
            g.fill(cardX,              cardY + CARD_H - 1, cardX + CARD_W, cardY + CARD_H, bc); // bottom
            g.fill(cardX,              cardY,           cardX + 1,          cardY + CARD_H, bc); // left
            g.fill(cardX + CARD_W - 1, cardY,           cardX + CARD_W,    cardY + CARD_H, bc); // right

            // ── Left accent bar (3px) for selected ────────────────────────────
            if (selected) {
                g.fill(cardX + 1, cardY + 1, cardX + 4, cardY + CARD_H - 1, C_ACCENT);
            }

            // ── Model name ────────────────────────────────────────────────────
            int textX = cardX + (selected ? 12 : 10);
            g.drawString(this.font, preset.getDisplayName(), textX, cardY + 11,
                    selected ? C_ACCENT : C_TEXT, false);

            // ── Status line ───────────────────────────────────────────────────
            int statusY = cardY + CARD_H - 18;
            if (selected) {
                g.drawString(this.font, "▶  Active", textX, statusY, C_ACCENT_GREEN, false);
            } else if (hovered) {
                g.drawString(this.font, "Click to apply", textX, statusY, C_TEXT_DIM, false);
            } else {
                // Dim model id as subtitle
                g.drawString(this.font, preset.getId(), textX, statusY, C_BORDER_SEL, false);
            }

            cardY += CARD_H + CARD_GAP;
        }
        
        // Update the preview model tracker so the mixins render the hovered model
        String targetId = hoveredId != null ? hoveredId : selectedId;
        if (!targetId.equals(lastPreviewId)) {
            lastPreviewId = targetId;
            ClientModelTracker.setPreviewModel(targetId);
            if (this.minecraft != null && this.minecraft.player != null) {
                ArmatureRuntimeUpdater.applyArmatureForModel(this.minecraft.player, targetId);
            }
        }
    }
    
    private void renderPreview(GuiGraphics g, int mx, int my) {
        if (this.minecraft == null || this.minecraft.player == null) return;
        
        int previewX = panelX + CARD_W + PANEL_PAD * 2 + 10;
        int previewW = PANEL_W - (CARD_W + PANEL_PAD * 3) - 10;
        
        // Preview Background
        g.fill(previewX, cardsStartY, previewX + previewW, cardsStartY + cardsHeight, C_CARD);
        g.fill(previewX, cardsStartY, previewX + previewW, cardsStartY + 1, C_BORDER);
        g.fill(previewX, cardsStartY + cardsHeight - 1, previewX + previewW, cardsStartY + cardsHeight, C_BORDER);
        g.fill(previewX, cardsStartY, previewX + 1, cardsStartY + cardsHeight, C_BORDER);
        g.fill(previewX + previewW - 1, cardsStartY, previewX + previewW, cardsStartY + cardsHeight, C_BORDER);
        
        // Render Entity
        int drawX = previewX + previewW / 2;
        int drawY = cardsStartY + cardsHeight - 20;
        int scale = Math.min(60, cardsHeight / 3);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, drawX, drawY, scale, drawX - mx, drawY - (cardsHeight / 2f) - my, this.minecraft.player);
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) { // Left click
            int cardX = panelX + PANEL_PAD;
            int cardY = cardsStartY - (int) scrollOffset;
            
            for (ModelPreset preset : presets) {
                if (mx >= cardX && mx < cardX + CARD_W && my >= cardsStartY && my < cardsStartY + cardsHeight 
                    && my >= cardY && my < cardY + CARD_H) {
                    if (preset != null) {
                        applyPreset(preset.getId());
                    }
                    return true;
                }
                cardY += CARD_H + CARD_GAP;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
    
    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (maxScroll > 0) {
            scrollOffset = Mth.clamp(scrollOffset - delta * (CARD_H + CARD_GAP), 0, maxScroll);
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
            net.zioxs.efmodel.client.ClientModelTracker.setPlayerModel(this.minecraft.player.getUUID(), id);
            net.zioxs.efmodel.network.EFModelNetwork.sendToServer(new net.zioxs.efmodel.network.C2SModelSelectPacket(id));
        }
    }

    // ── Misc ──────────────────────────────────────────────────────────────────

    /** Return false so the game doesn't pause when this screen is open — lets you see model in action. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
