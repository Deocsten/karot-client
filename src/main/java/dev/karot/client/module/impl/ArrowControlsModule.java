package dev.karot.client.module.impl;

import dev.karot.client.module.Category;
import dev.karot.client.module.Module;
import dev.karot.client.setting.Setting;
import org.lwjgl.input.Keyboard;

/**
 * Arrow keys rotate the camera in-game and move the focus between buttons in menus
 * (like Minecraft Bedrock / Pocket Edition).
 */
public class ArrowControlsModule extends Module {
    public static ArrowControlsModule instance;

    private final Setting camera = add(Setting.bool("camera", "Rotate camera with arrow keys", true));
    private final Setting speed = add(Setting.slider("speed", "Camera speed", 160, 40, 400, 10).suffix(" deg/s"));
    private final Setting menus = add(Setting.bool("menus", "Navigate menus with arrow keys", true));

    private long lastFrame;

    public ArrowControlsModule() {
        super("arrows", "Arrow Keys",
                "Rotate the camera and navigate menus with the arrow keys (Enter = select).",
                Category.CONTROLS, true);
        instance = this;
    }

    public static boolean menuNavigation() {
        ArrowControlsModule m = instance;
        return m != null && m.isEnabled() && m.menus.asBool();
    }

    @Override
    public void onRenderTick(float partialTicks) {
        long now = System.nanoTime();
        double dt = lastFrame == 0 ? 0 : (now - lastFrame) / 1.0e9;
        lastFrame = now;
        dt = Math.min(dt, 0.1);

        if (!camera.asBool() || mc.thePlayer == null || mc.currentScreen != null || !mc.inGameHasFocus) return;

        // Entity.setAngles() multiplies by 0.15 (the same path the mouse uses), so convert degrees -> "mouse units".
        float units = (float) (speed.asDouble() * dt / 0.15);
        float yaw = 0f;
        float pitch = 0f;
        if (Keyboard.isKeyDown(Keyboard.KEY_LEFT)) yaw -= units;
        if (Keyboard.isKeyDown(Keyboard.KEY_RIGHT)) yaw += units;
        if (Keyboard.isKeyDown(Keyboard.KEY_UP)) pitch += units;   // positive pitch = look up
        if (Keyboard.isKeyDown(Keyboard.KEY_DOWN)) pitch -= units;
        if (yaw != 0f || pitch != 0f) mc.thePlayer.setAngles(yaw, pitch);
    }
}
