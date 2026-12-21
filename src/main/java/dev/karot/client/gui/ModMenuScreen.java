package dev.karot.client.gui;

import dev.karot.client.KarotClient;
import dev.karot.client.config.ConfigManager;
import dev.karot.client.module.Category;
import dev.karot.client.module.Module;
import dev.karot.client.module.ModuleManager;
import dev.karot.client.setting.Setting;
import dev.karot.client.util.RenderUtil;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Mouse;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static dev.karot.client.util.RenderUtil.inside;

/** The Right Shift menu: category sidebar, module cards, per-module settings. */
public class ModMenuScreen extends GuiScreenBase {
    private static final int ACCENT = 0xFFFF8A1F;
    private static final int BG = 0xF0111118;
    private static final int SIDE = 0xFF171722;
    private static final int CARD = 0xFF1E1E2B;
    private static final int CARD_HOVER = 0xFF272739;
    private static final int MUTED = 0xFF9A9AB2;
    private static final int OFF = 0xFF3B3B50;
    private static final int SIDEBAR = 104;
    private static final int CARD_H = 52;
    private static final int ROW_H = 24;

    private static Category lastCategory = Category.OPTIMIZATION;

    private Category category = lastCategory;
    private Module open;
    private int scroll;
    private Setting dragging;
    private int px, py, pw, ph, cx, cy, cw, ch;

    /** One line in the settings view. {@code setting == null} means the module's own on/off switch. */
    private static final class Row {
        final String label;
        final Setting setting;

        Row(String label, Setting setting) {
            this.label = label;
            this.setting = setting;
        }
    }

    @Override
    public void initGui() {
        pw = Math.min(width - 20, 600);
        ph = Math.min(height - 20, 340);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        cx = px + SIDEBAR + 6;
        cy = py + 30;
        cw = pw - SIDEBAR - 14;
        ch = ph - 38;
    }

    // ------------------------------------------------------------------ layout helpers

    private int cardW() { return (cw - 8) / 2; }

    private int cardX(int i) { return cx + (i % 2) * (cardW() + 8); }

    private int cardY(int i) { return cy + (i / 2) * (CARD_H + 8) - scroll; }

    private int rowY(int i) { return cy + i * ROW_H - scroll; }

    private int trackX() { return cx + cw - 196; }

    private static final int TRACK_W = 120;

    private List<Row> rows(Module m) {
        List<Row> rows = new ArrayList<Row>();
        rows.add(new Row("Enabled", null));
        for (Setting s : m.getSettings()) if (!s.hidden) rows.add(new Row(s.name, s));
        return rows;
    }

    private int contentHeight() {
        if (open != null) return rows(open).size() * ROW_H;
        int n = ModuleManager.byCategory(category).size();
        return ((n + 1) / 2) * (CARD_H + 8);
    }

    private int maxScroll() { return Math.max(0, contentHeight() - ch); }

    // ------------------------------------------------------------------ drawing

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        drawRect(0, 0, width, height, 0x88000000);
        RenderUtil.roundedRect(px, py, pw, ph, 6, BG);
        RenderUtil.roundedRect(px + 4, py + 4, SIDEBAR - 4, ph - 8, 5, SIDE);

        GlStateManager.pushMatrix();
        GlStateManager.translate((float) (px + 14), (float) (py + 12), 0f);
        GlStateManager.scale(1.8f, 1.8f, 1f);
        fontRendererObj.drawStringWithShadow("KAROT", 0, 0, ACCENT);
        GlStateManager.popMatrix();
        fontRendererObj.drawString("CLIENT  " + KarotClient.VERSION, px + 14, py + 32, MUTED);

        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            int y = py + 50 + i * 22;
            boolean sel = cats[i] == category;
            if (sel) RenderUtil.roundedRect(px + 8, y, SIDEBAR - 12, 20, 4, 0x40FF8A1F);
            else if (inside(mx, my, px + 8, y, SIDEBAR - 12, 20)) RenderUtil.roundedRect(px + 8, y, SIDEBAR - 12, 20, 4, 0x22FFFFFF);
            fontRendererObj.drawString(cats[i].title, px + 16, y + 6, sel ? ACCENT : 0xFFDDDDEE);
        }
        sideButton("Edit HUD", py + ph - 52, mx, my);
        sideButton("Mods folder", py + ph - 28, mx, my);

        // header
        fontRendererObj.drawStringWithShadow(open == null ? category.title : open.name, cx, py + 12, 0xFFFFFFFF);
        if (open != null) {
            boolean hov = inside(mx, my, cx + cw - 52, py + 8, 52, 16);
            RenderUtil.roundedRect(cx + cw - 52, py + 8, 52, 16, 4, hov ? CARD_HOVER : CARD);
            fontRendererObj.drawString("< Back", cx + cw - 45, py + 12, 0xFFFFFFFF);
        }

        RenderUtil.scissor(cx, cy, cw, ch);
        if (open == null) drawCards(mx, my); else drawRows(mx, my);
        RenderUtil.endScissor();
    }

    private void sideButton(String label, int y, int mx, int my) {
        boolean hov = inside(mx, my, px + 8, y, SIDEBAR - 12, 20);
        RenderUtil.roundedRect(px + 8, y, SIDEBAR - 12, 20, 4, hov ? CARD_HOVER : CARD);
        fontRendererObj.drawString(label, px + 8 + (SIDEBAR - 12 - fontRendererObj.getStringWidth(label)) / 2, y + 6, 0xFFFFFFFF);
    }

    private void pill(int x, int y, boolean on) {
        RenderUtil.roundedRect(x, y, 26, 12, 6, on ? ACCENT : OFF);
        RenderUtil.roundedRect(on ? x + 15 : x + 1, y + 1, 10, 10, 5, 0xFFFFFFFF);
    }

    private void drawCards(int mx, int my) {
        List<Module> mods = ModuleManager.byCategory(category);
        int w = cardW();
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int x = cardX(i);
            int y = cardY(i);
            if (y + CARD_H < cy || y > cy + ch) continue;
            boolean hov = inside(mx, my, x, y, w, CARD_H) && inside(mx, my, cx, cy, cw, ch);
            RenderUtil.roundedRect(x, y, w, CARD_H, 5, hov ? CARD_HOVER : CARD);
            fontRendererObj.drawString(m.name, x + 8, y + 7, 0xFFFFFFFF);
            pill(x + w - 34, y + 6, m.isEnabled());
            List<String> lines = fontRendererObj.listFormattedStringToWidth(m.description, w - 16);
            for (int l = 0; l < Math.min(2, lines.size()); l++) {
                fontRendererObj.drawString(lines.get(l), x + 8, y + 20 + l * 10, MUTED);
            }
            if (m.hasVisibleSettings()) fontRendererObj.drawString("Settings >", x + 8, y + 41, ACCENT);
        }
    }

    private void drawRows(int mx, int my) {
        List<Row> rows = rows(open);
        for (int i = 0; i < rows.size(); i++) {
            int y = rowY(i);
            if (y + ROW_H < cy || y > cy + ch) continue;
            Row r = rows.get(i);
            RenderUtil.roundedRect(cx, y, cw, ROW_H - 2, 4, CARD);
            fontRendererObj.drawString(r.label, cx + 8, y + 7, 0xFFFFFFFF);
            int right = cx + cw;
            if (r.setting == null) {
                pill(right - 34, y + 5, open.isEnabled());
                continue;
            }
            Setting s = r.setting;
            switch (s.type) {
                case BOOLEAN:
                    pill(right - 34, y + 5, s.asBool());
                    break;
                case COLOR:
                    RenderUtil.roundedRect(right - 30, y + 4, 22, 14, 3, s.asColor());
                    break;
                default:
                    int tx = trackX();
                    double t = (s.get() - s.min) / (s.max - s.min);
                    RenderUtil.roundedRect(tx, y + 9, TRACK_W, 4, 2, OFF);
                    RenderUtil.roundedRect(tx, y + 9, (int) (TRACK_W * t), 4, 2, ACCENT);
                    RenderUtil.roundedRect(tx + (int) (TRACK_W * t) - 3, y + 6, 6, 10, 3, 0xFFFFFFFF);
                    fontRendererObj.drawString(s.display(), tx + TRACK_W + 10, y + 7, MUTED);
            }
        }
    }

    // ------------------------------------------------------------------ input

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        super.mouseClicked(mx, my, button);
        if (button != 0) return;

        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            if (inside(mx, my, px + 8, py + 50 + i * 22, SIDEBAR - 12, 20)) {
                category = cats[i];
                lastCategory = category;
                open = null;
                scroll = 0;
                return;
            }
        }
        if (inside(mx, my, px + 8, py + ph - 52, SIDEBAR - 12, 20)) {
            mc.displayGuiScreen(new HudEditorScreen());
            return;
        }
        if (inside(mx, my, px + 8, py + ph - 28, SIDEBAR - 12, 20)) {
            openModsFolder();
            return;
        }
        if (open != null && inside(mx, my, cx + cw - 52, py + 8, 52, 16)) {
            open = null;
            scroll = 0;
            return;
        }
        if (!inside(mx, my, cx, cy, cw, ch)) return;

        if (open == null) clickCards(mx, my); else clickRows(mx, my);
    }

    private void clickCards(int mx, int my) {
        List<Module> mods = ModuleManager.byCategory(category);
        for (int i = 0; i < mods.size(); i++) {
            int x = cardX(i);
            int y = cardY(i);
            if (!inside(mx, my, x, y, cardW(), CARD_H)) continue;
            Module m = mods.get(i);
            boolean onPill = inside(mx, my, x + cardW() - 34, y + 6, 26, 12);
            if (onPill || !m.hasVisibleSettings()) {
                m.toggle();
            } else {
                open = m;
                scroll = 0;
            }
            return;
        }
    }

    private void clickRows(int mx, int my) {
        List<Row> rows = rows(open);
        for (int i = 0; i < rows.size(); i++) {
            int y = rowY(i);
            if (my < y || my >= y + ROW_H - 2) continue;
            Setting s = rows.get(i).setting;
            if (s == null) {
                open.toggle();
            } else if (s.type == Setting.Type.BOOLEAN) {
                s.toggle();
            } else if (s.type == Setting.Type.COLOR) {
                s.cycleColor();
            } else if (mx >= trackX() - 6 && mx <= trackX() + TRACK_W + 6) {
                dragging = s;
                updateSlider(mx);
            }
            return;
        }
    }

    private void updateSlider(int mx) {
        double t = Math.max(0, Math.min(1, (mx - trackX()) / (double) TRACK_W));
        dragging.set(dragging.min + t * (dragging.max - dragging.min));
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        if (dragging != null) updateSlider(mx);
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        dragging = null;
        super.mouseReleased(mx, my, state);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) scroll = Math.max(0, Math.min(maxScroll(), scroll + (wheel > 0 ? -22 : 22)));
    }

    @Override
    protected void keyTyped(char c, int keyCode) throws IOException {
        if (KarotClient.menuKey != null && keyCode == KarotClient.menuKey.getKeyCode()) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(c, keyCode);
    }

    @Override
    public void onGuiClosed() {
        ConfigManager.save();
    }

    private void openModsFolder() {
        try {
            File dir = new File(mc.mcDataDir, "mods");
            if (!dir.exists()) dir.mkdirs();
            String os = System.getProperty("os.name", "").toLowerCase();
            String path = dir.getAbsolutePath();
            if (os.contains("win")) new ProcessBuilder("explorer.exe", path).start();
            else if (os.contains("mac")) new ProcessBuilder("open", path).start();
            else new ProcessBuilder("xdg-open", path).start();
        } catch (Exception e) {
            KarotClient.LOGGER.warn("Could not open mods folder", e);
        }
    }
}
