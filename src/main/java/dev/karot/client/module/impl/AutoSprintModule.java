package dev.karot.client.module.impl;

import dev.karot.client.module.Category;
import dev.karot.client.module.Module;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

/** Holds the sprint key for you (same as the "toggle sprint" option in other 1.8.9 clients). */
public class AutoSprintModule extends Module {
    public AutoSprintModule() {
        super("autosprint", "Auto Sprint", "Sprint automatically while you walk forward.", Category.PVP, false);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer != null && mc.currentScreen == null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
        }
    }

    @Override
    protected void onDisable() {
        if (mc.gameSettings != null) {
            int code = mc.gameSettings.keyBindSprint.getKeyCode();
            KeyBinding.setKeyBindState(code, code > 0 && Keyboard.isKeyDown(code));
        }
    }
}
