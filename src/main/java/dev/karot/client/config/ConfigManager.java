package dev.karot.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.karot.client.KarotClient;
import dev.karot.client.module.Module;
import dev.karot.client.module.ModuleManager;
import dev.karot.client.setting.Setting;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;

/** Saves/loads every module's enabled state and settings to .minecraft/.../config/karot-client.json. */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type TYPE = new TypeToken<Map<String, ModuleData>>() {}.getType();

    private static class ModuleData {
        boolean enabled;
        Map<String, Double> settings = new LinkedHashMap<String, Double>();
    }

    private ConfigManager() {}

    private static File file() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        if (!dir.exists() && !dir.mkdirs()) KarotClient.LOGGER.warn("Could not create {}", dir);
        return new File(dir, "karot-client.json");
    }

    public static synchronized void save() {
        try {
            Map<String, ModuleData> out = new LinkedHashMap<String, ModuleData>();
            for (Module m : ModuleManager.all()) {
                ModuleData d = new ModuleData();
                d.enabled = m.isEnabled();
                for (Setting s : m.getSettings()) d.settings.put(s.id, s.get());
                out.put(m.id, d);
            }
            Files.write(file().toPath(), GSON.toJson(out, TYPE).getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            KarotClient.LOGGER.error("Failed to save config", e);
        }
    }

    public static synchronized void load() {
        File f = file();
        if (!f.exists()) {
            save(); // write defaults
            return;
        }
        try {
            String json = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
            Map<String, ModuleData> in = GSON.fromJson(json, TYPE);
            if (in == null) return;
            for (Module m : ModuleManager.all()) {
                ModuleData d = in.get(m.id);
                if (d == null) continue;
                m.setEnabled(d.enabled);
                if (d.settings == null) continue;
                for (Setting s : m.getSettings()) {
                    Double v = d.settings.get(s.id);
                    if (v != null) s.set(v);
                }
            }
        } catch (Exception e) {
            KarotClient.LOGGER.error("Failed to load config, using defaults", e);
        }
    }
}
