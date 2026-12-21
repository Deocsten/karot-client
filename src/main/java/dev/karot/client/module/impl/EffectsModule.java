package dev.karot.client.module.impl;

import dev.karot.client.module.Category;
import dev.karot.client.module.Module;
import dev.karot.client.setting.Setting;

/** Toggles for visual effects that OptiFine does not expose. "On" = effect is shown. */
public class EffectsModule extends Module {
    public static EffectsModule instance;

    private final Setting digging = add(Setting.bool("digging", "Digging particles (while mining)", true));
    private final Setting breaking = add(Setting.bool("breaking", "Block break particles", true));
    private final Setting hit = add(Setting.bool("hit", "Hit particles (crit / sharpness)", true));
    private final Setting hurtShake = add(Setting.bool("hurtShake", "Hurt camera shake", true));
    private final Setting fire = add(Setting.bool("fire", "Fire overlay", true));
    private final Setting water = add(Setting.bool("water", "Underwater overlay", true));
    private final Setting crack = add(Setting.bool("crack", "Block crack animation", true));
    private final Setting shadows = add(Setting.bool("shadows", "Entity shadows", false));

    public EffectsModule() {
        super("effects", "Particles & Effects",
                "Turn off particles, hurt shake, overlays and shadows that OptiFine cannot disable.",
                Category.EFFECTS, true);
        instance = this;
    }

    @Override
    public void onRenderTick(float partialTicks) {
        if (mc.getRenderManager() != null) mc.getRenderManager().setRenderShadow(shadows.asBool());
    }

    @Override
    protected void onDisable() {
        if (mc.getRenderManager() != null) mc.getRenderManager().setRenderShadow(true);
    }

    public boolean fireOverlay() { return fire.asBool(); }

    public boolean waterOverlay() { return water.asBool(); }

    // ----- static helpers for mixins (module disabled => vanilla behaviour) -----

    private static boolean on(Setting s) {
        EffectsModule m = instance;
        return m == null || !m.isEnabled() || s.asBool();
    }

    public static boolean diggingParticles() { return instance == null || on(instance.digging); }

    public static boolean breakParticles() { return instance == null || on(instance.breaking); }

    public static boolean hitParticles() { return instance == null || on(instance.hit); }

    public static boolean hurtShake() { return instance == null || on(instance.hurtShake); }

    public static boolean blockCrack() { return instance == null || on(instance.crack); }
}
