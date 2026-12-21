package dev.karot.client.module;

import dev.karot.client.hud.ArmorStatusHud;
import dev.karot.client.hud.HudModule;
import dev.karot.client.hud.KeystrokesHud;
import dev.karot.client.hud.PotionStatusHud;
import dev.karot.client.hud.TextHuds;
import dev.karot.client.module.impl.ArrowControlsModule;
import dev.karot.client.module.impl.AutoSprintModule;
import dev.karot.client.module.impl.EffectsModule;
import dev.karot.client.module.impl.PerformanceModule;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<Module>();
    private static final List<HudModule> HUDS = new ArrayList<HudModule>();

    private ModuleManager() {}

    public static void init() {
        if (!MODULES.isEmpty()) return;
        add(new PerformanceModule());
        add(new EffectsModule());

        add(new TextHuds.Fps());
        add(new TextHuds.Cps());
        add(new TextHuds.Ping());
        add(new TextHuds.Coordinates());
        add(new TextHuds.Direction());
        add(new TextHuds.Memory());
        add(new TextHuds.Clock());

        add(new KeystrokesHud());
        add(new ArmorStatusHud());
        add(new PotionStatusHud());
        add(new AutoSprintModule());

        add(new ArrowControlsModule());
    }

    private static void add(Module m) {
        MODULES.add(m);
        if (m instanceof HudModule) HUDS.add((HudModule) m);
    }

    public static List<Module> all() { return MODULES; }

    public static List<HudModule> hudModules() { return HUDS; }

    public static List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<Module>();
        for (Module m : MODULES) if (m.category == c) out.add(m);
        return out;
    }
}
