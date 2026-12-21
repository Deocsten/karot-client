package dev.karot.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.EnumFacing;
import dev.karot.client.util.CpsTracker;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** The simple one-line HUD elements. */
public final class TextHuds {
    private TextHuds() {}

    public static class Fps extends TextHud {
        public Fps() { super("fps", "FPS", "Shows your frames per second.", true, 4, 4); }

        @Override protected String label() { return Minecraft.getDebugFPS() + " FPS"; }
    }

    public static class Cps extends TextHud {
        public Cps() { super("cps", "CPS", "Clicks per second (left | right).", true, 4, 22); }

        @Override protected String label() { return "CPS: " + CpsTracker.left() + " | " + CpsTracker.right(); }
    }

    public static class Ping extends TextHud {
        public Ping() { super("ping", "Ping", "Latency to the current server.", true, 4, 40); }

        @Override protected String label() {
            int ping = 0;
            if (mc.thePlayer != null && mc.getNetHandler() != null) {
                NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
                if (info != null) ping = info.getResponseTime();
            }
            return "Ping: " + ping + " ms";
        }
    }

    public static class Coordinates extends TextHud {
        public Coordinates() { super("coords", "Coordinates", "Your XYZ position.", false, 4, 58); }

        @Override protected String label() {
            if (mc.thePlayer == null) return "XYZ: 0 / 0 / 0";
            return String.format(Locale.ROOT, "XYZ: %d / %d / %d",
                    (int) Math.floor(mc.thePlayer.posX), (int) Math.floor(mc.thePlayer.posY), (int) Math.floor(mc.thePlayer.posZ));
        }
    }

    public static class Direction extends TextHud {
        public Direction() { super("direction", "Direction", "Compass direction you are facing.", false, 4, 76); }

        @Override protected String label() {
            if (mc.thePlayer == null) return "Facing: North";
            String n = EnumFacing.fromAngle(mc.thePlayer.rotationYaw).getName();
            return "Facing: " + Character.toUpperCase(n.charAt(0)) + n.substring(1);
        }
    }

    public static class Memory extends TextHud {
        public Memory() { super("memory", "Memory", "Java memory usage.", false, 4, 94); }

        @Override protected String label() {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / 1048576L;
            return "Mem: " + used + " / " + (rt.maxMemory() / 1048576L) + " MB";
        }
    }

    public static class Clock extends TextHud {
        private final SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss");

        public Clock() { super("clock", "Clock", "Your computer's time.", false, 4, 112); }

        @Override protected String label() { return format.format(new Date()); }
    }
}
