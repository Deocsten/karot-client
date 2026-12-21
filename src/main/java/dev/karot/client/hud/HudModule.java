package dev.karot.client.hud;

import dev.karot.client.module.Category;
import dev.karot.client.module.Module;
import dev.karot.client.setting.Setting;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;

/** Base class for every on-screen element. Position is stored in GUI-scaled pixels. */
public abstract class HudModule extends Module {
    protected final Setting posX;
    protected final Setting posY;
    protected final Setting scale;
    protected final Setting color;
    protected final Setting shadow;
    protected final Setting background;

    protected HudModule(String id, String name, String description, boolean enabledByDefault,
                        int defX, int defY, boolean backgroundByDefault) {
        super(id, name, description, Category.HUD, enabledByDefault);
        posX = add(Setting.slider("x", "X", defX, 0, 4096, 1).hide());
        posY = add(Setting.slider("y", "Y", defY, 0, 4096, 1).hide());
        scale = add(Setting.slider("scale", "Scale", 1.0, 0.5, 2.0, 0.1));
        color = add(Setting.color("color", "Text color", 0xFFFFFF));
        shadow = add(Setting.bool("shadow", "Text shadow", true));
        background = add(Setting.bool("background", "Background", backgroundByDefault));
    }

    /** Content size in unscaled pixels. */
    public abstract int width();

    public abstract int height();

    /** Draw the content with its top-left corner at (0, 0). */
    protected abstract void draw();

    public int getX() { return posX.asInt(); }

    public int getY() { return posY.asInt(); }

    public void setPos(int x, int y) {
        posX.set(x);
        posY.set(y);
    }

    public float getScale() { return (float) scale.asDouble(); }

    public void setScale(double s) { scale.set(s); }

    public int scaledWidth() { return Math.round(width() * getScale()); }

    public int scaledHeight() { return Math.round(height() * getScale()); }

    public boolean contains(int mx, int my) {
        return mx >= getX() && mx <= getX() + scaledWidth() && my >= getY() && my <= getY() + scaledHeight();
    }

    public void render() {
        float s = getScale();
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) getX(), (float) getY(), 0f);
        GlStateManager.scale(s, s, 1f);
        if (background.asBool()) Gui.drawRect(0, 0, width(), height(), 0x70000000);
        draw();
        GlStateManager.popMatrix();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    protected void drawText(String text, int x, int y) {
        mc.fontRendererObj.drawString(text, x, y, color.asColor(), shadow.asBool());
    }
}
