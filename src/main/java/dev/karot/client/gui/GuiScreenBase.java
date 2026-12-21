package dev.karot.client.gui;

import net.minecraft.client.gui.GuiScreen;

/** Shared defaults for Karot screens: they don't pause single-player. */
public abstract class GuiScreenBase extends GuiScreen {
    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
