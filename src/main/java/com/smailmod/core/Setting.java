package com.smailmod.core;

import java.util.Locale;

public final class Setting {
    public enum Type { BOOL, NUMBER, COLOR, CHOICE }

    public static final String[] COLOR_NAMES = {"White", "Purple", "Cyan", "Green", "Yellow", "Red", "Orange", "Gray"};
    public static final int[] COLOR_RGB = {0xFFFFFF, 0x8C64FF, 0x38D6FF, 0x55FF77, 0xFFE24A, 0xFF5555, 0xFF9F33, 0xAAAAAA};

    public final String key, label;
    public final Type type;
    public final double def, min, max, step;
    public double value;
    public final String[] options;

    private Setting(String key, String label, Type type, double def, double min, double max, double step) {
        this(key, label, type, def, min, max, step, null);
    }

    private Setting(String key, String label, Type type, double def, double min, double max, double step, String[] options) {
        this.options = options;
        this.key = key; this.label = label; this.type = type;
        this.def = def; this.min = min; this.max = max; this.step = step;
        this.value = def;
    }

    public static Setting bool(String key, String label, boolean def) {
        return new Setting(key, label, Type.BOOL, def ? 1 : 0, 0, 1, 1);
    }
    public static Setting num(String key, String label, double def, double min, double max, double step) {
        return new Setting(key, label, Type.NUMBER, def, min, max, step);
    }
    public static Setting color(String key, String label, int defIndex) {
        return new Setting(key, label, Type.COLOR, defIndex, 0, COLOR_RGB.length - 1, 1);
    }

    public static Setting choice(String key, String label, int defIndex, String... options) {
        return new Setting(key, label, Type.CHOICE, defIndex, 0, options.length - 1, 1, options);
    }

    public int index() { return Math.max(0, Math.min(options == null ? 0 : options.length - 1, (int) value)); }

    /** Cycles a COLOR or CHOICE setting to its next value. */
    public void next() {
        if (type == Type.CHOICE) value = (index() + 1) % options.length;
        else if (type == Type.COLOR) nextColor();
    }

    public boolean bool() { return value > 0.5; }
    public int rgb() { return COLOR_RGB[Math.max(0, Math.min(COLOR_RGB.length - 1, (int) value))]; }

    public void setValue(double v) {
        if (step > 0) v = Math.round(v / step) * step;
        value = Math.max(min, Math.min(max, v));
    }
    public void toggle() { value = bool() ? 0 : 1; }
    public void nextColor() { value = (((int) value) + 1) % COLOR_RGB.length; }
    public void reset() { value = def; }

    public String display() {
        return switch (type) {
            case BOOL -> bool() ? "ON" : "OFF";
            case COLOR -> COLOR_NAMES[(int) value];
            case CHOICE -> options[index()];
            case NUMBER -> step >= 1 ? String.valueOf((int) value) : String.format(Locale.ROOT, step >= 0.1 ? "%.1f" : "%.2f", value);
        };
    }
}
