package net.zioxs.efmodel.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.zioxs.efmodel.config.EFModelConfig;
import net.zioxs.efmodel.model.ArmatureRuntimeUpdater;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;

import java.util.ArrayList;
import java.util.List;

/**
 * In-game Model Switcher screen.
 * Open with the configured keybind (default M).
 * Click a model card to apply it instantly. Press ESC to close.
 */
public class ModelSwitcherScreen extends Screen {

    // ── Layout ────────────────────────────────────────────────────────────────
    private static final int CARD_W       = 250;
    private static final int CARD_H       = 52;
    private static final int CARD_GAP     = 6;
    private static final int PANEL_PAD    = 18;
    private static final int HEADER_H     = 42;
    private static final int FOOTER_H     = 20;
    private static final int MAX_PANEL_H  = 400;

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

    // Computed in init()
    private int panelX, panelY, panelW, panelH, cardsStartY;

    public ModelSwitcherScreen() {
        super(Component.literal("Model Switcher"));
        this.presets.addAll(ModelRegistry.getAll());
        this.selectedId = EFModelConfig.getSelectedModelId();
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    protected void init() {
        int numCards = presets.size();
        int cardsH   = numCards * CARD_H + Math.max(0, numCards - 1) * CARD_GAP;

        panelW = CARD_W + PANEL_PAD * 2;
        panelH = HEADER_H + PANEL_PAD + cardsH + PANEL_PAD + FOOTER_H;
        panelH = Math.min(panelH, Math.min(MAX_PANEL_H, this.height - 40));

        panelX      = (this.width  - panelW) / 2;
        panelY      = (this.height - panelH) / 2;
        cardsStartY = panelY + HEADER_H + PANEL_PAD;
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        // 1. Full-screen dim overlay
        g.fill(0, 0, this.width, this.height, C_OVERLAY);

        // 2. Drop shadow
        g.fill(panelX + 4, panelY + 4, panelX + panelW + 4, panelY + panelH + 4, C_PANEL_SHADOW);

        // 3. Panel body
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, C_PANEL);

        // 4. Header gradient
        g.fillGradient(panelX, panelY, panelX + panelW, panelY + HEADER_H, C_HEADER_TOP, C_HEADER_BOT);

        // 5. Top accent bar (2px)
        g.fill(panelX, panelY, panelX + panelW, panelY + 2, C_ACCENT);

        // 6. Title
        String title = "Model Switcher";
        g.drawCenteredString(this.font, title, panelX + panelW / 2, panelY + (HEADER_H - 8) / 2, C_ACCENT);

        // 7. Subtitle
        String sub = "Select a model — changes apply instantly";
        g.drawCenteredString(this.font, sub, panelX + panelW / 2, panelY + HEADER_H - 12, C_TEXT_DIM);

        // 8. Model cards
        renderCards(g, mx, my);

        // 9. Footer hint
        String hint = "Press  ESC  to close";
        g.drawCenteredString(this.font, hint, panelX + panelW / 2, panelY + panelH - FOOTER_H + 4, C_TEXT_DIM);

        // 10. Bottom accent bar (2px)
        g.fill(panelX, panelY + panelH - 2, panelX + panelW, panelY + panelH, C_ACCENT);

        super.render(g, mx, my, pt);
    }

    private void renderCards(GuiGraphics g, int mx, int my) {
        int cardX = panelX + PANEL_PAD;
        int cardY = cardsStartY;

        for (ModelPreset preset : presets) {
            boolean selected = preset.getId().equals(selectedId);
            boolean hovered  = mx >= cardX && mx < cardX + CARD_W && my >= cardY && my < cardY + CARD_H;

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
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) { // Left click
            int cardX = panelX + PANEL_PAD;
            int cardY = cardsStartY;
            for (ModelPreset preset : presets) {
                if (mx >= cardX && mx < cardX + CARD_W && my >= cardY && my < cardY + CARD_H) {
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

    // ── Model switching ───────────────────────────────────────────────────────

    private void applyPreset(String id) {
        this.selectedId = id;
        EFModelConfig.setSelectedModelId(id);
        EFModelConfig.save();
        ArmatureRuntimeUpdater.updateForCurrentConfig();
        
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
