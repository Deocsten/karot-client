package dev.karot.client.gui;

import dev.karot.client.config.ConfigManager;
import dev.karot.client.hud.HudModule;
import dev.karot.client.module.ModuleManager;
import dev.karot.client.util.RenderUtil;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.List;

/** Drag HUD elements around, scroll over one to resize it. */
public class HudEditorScreen extends GuiScreenBase {
    private HudModule dragging;
    private int offX;
    private int offY;

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, width, height, 0x66000000);
        drawCenteredString(fontRendererObj, "Drag to move  |  Scroll to resize  |  ESC to save", width / 2, 8, 0xFFFFFFFF);
        for (HudModule h : ModuleManager.hudModules()) {
            if (!h.isEnabled()) continue;
            h.render();
            boolean hot = h == dragging || (dragging == null && h.contains(mouseX, mouseY));
            RenderUtil.outline(h.getX() - 1, h.getY() - 1, h.scaledWidth() + 2, h.scaledHeight() + 2, 1,
                    hot ? 0xFFFF8A1F : 0x66FFFFFF);
        }
    }

    private HudModule hit(int mx, int my) {
        List<HudModule> list = ModuleManager.hudModules();
        for (int i = list.size() - 1; i >= 0; i--) {
            HudModule h = list.get(i);
            if (h.isEnabled() && h.contains(mx, my)) return h;
        }
        return null;
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        super.mouseClicked(mx, my, button);
        if (button != 0) return;
        dragging = hit(mx, my);
        if (dragging != null) {
            offX = mx - dragging.getX();
            offY = my - dragging.getY();
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        if (dragging == null) return;
        int x = Math.max(0, Math.min(width - dragging.scaledWidth(), mx - offX));
        int y = Math.max(0, Math.min(height - dragging.scaledHeight(), my - offY));
        dragging.setPos(x, y);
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
        if (wheel == 0) return;
        int mx = Mouse.getEventX() * width / mc.displayWidth;
        int my = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        HudModule h = hit(mx, my);
        if (h != null) h.setScale(h.getScale() + (wheel > 0 ? 0.1 : -0.1));
    }

    @Override
    public void onGuiClosed() {
        ConfigManager.save();
    }
}
