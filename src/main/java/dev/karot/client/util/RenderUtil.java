package dev.karot.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.opengl.GL11;

public final class RenderUtil {
    private RenderUtil() {}

    /** Filled rectangle with rounded corners, drawn with plain rects (no GL state needed). */
    public static void roundedRect(int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        Gui.drawRect(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            Gui.drawRect(x + inset, y + i, x + w - inset, y + i + 1, color);
            Gui.drawRect(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    public static void outline(int x, int y, int w, int h, int thickness, int color) {
        Gui.drawRect(x, y, x + w, y + thickness, color);
        Gui.drawRect(x, y + h - thickness, x + w, y + h, color);
        Gui.drawRect(x, y, x + thickness, y + h, color);
        Gui.drawRect(x + w - thickness, y, x + w, y + h, color);
    }

    /** Clip drawing to a rectangle given in GUI-scaled coordinates. */
    public static void scissor(int x, int y, int w, int h) {
        Minecraft mc = Minecraft.getMinecraft();
        int f = new ScaledResolution(mc).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * f, mc.displayHeight - (y + h) * f, Math.max(0, w * f), Math.max(0, h * f));
    }

    public static void endScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    public static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
