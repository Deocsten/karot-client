package dev.karot.client.hud;

import dev.karot.client.util.CpsTracker;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

public class KeystrokesHud extends HudModule {
    private static final int S = 20;
    private static final int G = 2;

    public KeystrokesHud() {
        super("keystrokes", "Keystrokes", "WASD, mouse buttons and space with live CPS.", true, 4, 140, false);
    }

    @Override public int width() { return 3 * S + 2 * G; }

    @Override public int height() { return 3 * (S + G) + 12; }

    @Override
    protected void draw() {
        net.minecraft.client.settings.GameSettings gs = mc.gameSettings;
        box(gs.keyBindForward.isKeyDown(), "W", S + G, 0, S, S);
        box(gs.keyBindLeft.isKeyDown(), "A", 0, S + G, S, S);
        box(gs.keyBindBack.isKeyDown(), "S", S + G, S + G, S, S);
        box(gs.keyBindRight.isKeyDown(), "D", 2 * (S + G), S + G, S, S);

        int mw = (width() - G) / 2;
        box(gs.keyBindAttack.isKeyDown(), CpsTracker.left() + " CPS", 0, 2 * (S + G), mw, S);
        box(gs.keyBindUseItem.isKeyDown(), CpsTracker.right() + " CPS", mw + G, 2 * (S + G), mw, S);

        boolean jump = gs.keyBindJump.isKeyDown();
        int y = 3 * (S + G);
        Gui.drawRect(0, y, width(), y + 12, jump ? 0xA0FFFFFF : 0x70000000);
        Gui.drawRect(8, y + 5, width() - 8, y + 7, jump ? 0xFF000000 : color.asColor());
    }

    private void box(boolean down, String label, int x, int y, int w, int h) {
        Gui.drawRect(x, y, x + w, y + h, down ? 0xA0FFFFFF : 0x70000000);
        FontRenderer f = mc.fontRendererObj;
        f.drawString(label, x + (w - f.getStringWidth(label)) / 2, y + (h - 8) / 2,
                down ? 0xFF000000 : color.asColor(), false);
    }
}
