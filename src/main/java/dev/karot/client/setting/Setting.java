package dev.karot.client.setting;

import java.util.Locale;

/** A single user-tweakable value (toggle, slider or colour). Everything is stored as a double so config is trivial. */
public final class Setting {
    public enum Type { BOOLEAN, SLIDER, COLOR }

    public static final int[] PALETTE = {
            0xFFFFFF, 0xFF8A1F, 0xFF5555, 0x55FF55, 0x55FFFF, 0x5599FF, 0xFFFF55, 0xFF55FF, 0xAAAAAA
    };

    public final String id;
    public final String name;
    public final Type type;
    public final double min;
    public final double max;
    public final double step;
    public boolean hidden;

    private double value;
    private String suffix = "";
    private Double offValue;

    private Setting(String id, String name, Type type, double def, double min, double max, double step) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.min = min;
        this.max = max;
        this.step = step;
        set(def);
    }

    public static Setting bool(String id, String name, boolean def) {
        return new Setting(id, name, Type.BOOLEAN, def ? 1 : 0, 0, 1, 1);
    }

    public static Setting slider(String id, String name, double def, double min, double max, double step) {
        return new Setting(id, name, Type.SLIDER, def, min, max, step);
    }

    public static Setting color(String id, String name, int rgb) {
        return new Setting(id, name, Type.COLOR, rgb & 0xFFFFFF, 0, 0xFFFFFF, 1);
    }

    public Setting suffix(String s) { this.suffix = s; return this; }

    /** Value that should be displayed as "Off". */
    public Setting off(double v) { this.offValue = v; return this; }

    public Setting hide() { this.hidden = true; return this; }

    public double get() { return value; }

    public void set(double v) {
        switch (type) {
            case BOOLEAN:
                value = v >= 0.5 ? 1 : 0;
                break;
            case COLOR:
                value = ((int) v) & 0xFFFFFF;
                break;
            default:
                if (step > 0) v = Math.round((v - min) / step) * step + min;
                value = Math.max(min, Math.min(max, v));
        }
    }

    public boolean asBool() { return value >= 0.5; }

    public int asInt() { return (int) Math.round(value); }

    public double asDouble() { return value; }

    /** ARGB colour (opaque). */
    public int asColor() { return 0xFF000000 | (int) value; }

    public void toggle() { set(asBool() ? 0 : 1); }

    public void cycleColor() {
        int cur = (int) value;
        int idx = -1;
        for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == cur) idx = i;
        set(PALETTE[(idx + 1) % PALETTE.length]);
    }

    public String display() {
        if (type == Type.BOOLEAN) return asBool() ? "On" : "Off";
        if (type == Type.COLOR) return String.format(Locale.ROOT, "#%06X", (int) value);
        if (offValue != null && Math.abs(value - offValue) < 1e-6) return "Off";
        String num = step >= 1 ? String.valueOf(asInt()) : String.format(Locale.ROOT, "%.1f", value);
        return num + suffix;
    }
}
