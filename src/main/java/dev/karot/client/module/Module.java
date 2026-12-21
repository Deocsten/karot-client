package dev.karot.client.module;

import dev.karot.client.setting.Setting;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    protected static final Minecraft mc = Minecraft.getMinecraft();

    public final String id;
    public final String name;
    public final String description;
    public final Category category;

    private boolean enabled;
    private final List<Setting> settings = new ArrayList<Setting>();

    protected Module(String id, String name, String description, Category category, boolean enabledByDefault) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = enabledByDefault;
    }

    protected <T extends Setting> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }

    public List<Setting> getSettings() { return Collections.unmodifiableList(settings); }

    public boolean hasVisibleSettings() {
        for (Setting s : settings) if (!s.hidden) return true;
        return false;
    }

    protected void onEnable() {}

    protected void onDisable() {}

    /** End of each client tick, only while enabled. */
    public void onTick() {}

    /** Start of each rendered frame, only while enabled. */
    public void onRenderTick(float partialTicks) {}
}
