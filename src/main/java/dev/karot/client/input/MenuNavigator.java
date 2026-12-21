package dev.karot.client.input;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.GuiSlider;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import org.lwjgl.input.Keyboard;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Spatial (up/down/left/right) focus movement between GuiButtons, plus a safety check for screens that need the arrow keys. */
public final class MenuNavigator {
    private static final Map<Class<?>, Boolean> CACHE = new HashMap<Class<?>, Boolean>();

    private MenuNavigator() {}

    /** False for screens where arrow keys already mean something (chat, inventories, text fields, scroll lists...). */
    public static boolean isNavigable(GuiScreen screen) {
        if (screen instanceof GuiContainer || screen instanceof GuiChat
                || screen instanceof GuiScreenBook || screen instanceof GuiEditSign) {
            return false;
        }
        Class<?> cls = screen.getClass();
        Boolean cached = CACHE.get(cls);
        if (cached == null) {
            cached = scan(cls);
            CACHE.put(cls, cached);
        }
        return cached;
    }

    private static boolean scan(Class<?> cls) {
        for (Class<?> c = cls; c != null && c != GuiScreen.class && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                Class<?> t = f.getType();
                if (t.isArray()) t = t.getComponentType();
                if (GuiTextField.class.isAssignableFrom(t) || GuiSlot.class.isAssignableFrom(t)) return false;
            }
        }
        return true;
    }

    public static boolean isSlider(GuiButton b) {
        return b instanceof GuiOptionSlider || b instanceof GuiSlider;
    }

    /** Next button to focus when pressing {@code key} (an LWJGL arrow key code). Returns {@code current} if nothing lies in that direction. */
    public static GuiButton next(List<GuiButton> buttons, GuiButton current, int key) {
        List<GuiButton> c = new ArrayList<GuiButton>();
        for (GuiButton b : buttons) if (b.visible && b.enabled) c.add(b);
        if (c.isEmpty()) return null;
        if (current == null || !c.contains(current)) return c.get(0);

        double cx = current.xPosition + current.width / 2.0;
        double cy = current.yPosition + current.height / 2.0;
        GuiButton best = null;
        double bestScore = Double.MAX_VALUE;
        for (GuiButton b : c) {
            if (b == current) continue;
            double dx = b.xPosition + b.width / 2.0 - cx;
            double dy = b.yPosition + b.height / 2.0 - cy;
            double main;
            double off;
            if (key == Keyboard.KEY_DOWN) { main = dy; off = dx; }
            else if (key == Keyboard.KEY_UP) { main = -dy; off = dx; }
            else if (key == Keyboard.KEY_RIGHT) { main = dx; off = dy; }
            else { main = -dx; off = dy; }
            if (main < 1.0) continue; // not in the requested direction
            double score = main + Math.abs(off) * 2.0;
            if (score < bestScore) {
                bestScore = score;
                best = b;
            }
        }
        return best != null ? best : current;
    }
}
