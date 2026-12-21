package dev.karot.client.module.impl;

import dev.karot.client.module.Category;
import dev.karot.client.module.Module;
import dev.karot.client.setting.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public class PerformanceModule extends Module {
    public static PerformanceModule instance;

    private final Setting skipGlCheck = add(Setting.bool("skipGlCheck", "Skip GL error checks", true));
    private final Setting unfocusedFps = add(Setting.slider("unfocusedFps", "FPS when window unfocused", 15, 0, 60, 5).off(0));
    private final Setting entityDistance = add(Setting.slider("entityDistance", "Entity render distance", 128, 16, 256, 8)
            .suffix(" blocks").off(256));

    public PerformanceModule() {
        super("performance", "Performance Boost",
                "Skips useless GL checks, throttles FPS in background and culls far-away entities.",
                Category.OPTIMIZATION, true);
        instance = this;
    }

    // ----- hooks used by mixins / events (all null-safe, called very often) -----

    public static boolean skipGlErrorCheck() {
        PerformanceModule p = instance;
        return p != null && p.isEnabled() && p.skipGlCheck.asBool();
    }

    /** 0 = no limit. */
    public static int unfocusedFpsLimit() {
        PerformanceModule p = instance;
        return p != null && p.isEnabled() ? p.unfocusedFps.asInt() : 0;
    }

    public boolean shouldCull(EntityLivingBase entity) {
        if (!isEnabled()) return false;
        double d = entityDistance.asDouble();
        if (d >= entityDistance.max) return false;
        Entity view = mc.getRenderViewEntity();
        if (view == null || entity == view || entity == mc.thePlayer) return false;
        return entity.getDistanceSqToEntity(view) > d * d;
    }
}
