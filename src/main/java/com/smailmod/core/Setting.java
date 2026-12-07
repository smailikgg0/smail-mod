package com.smailmod.core;

import java.util.Locale;

public final class Setting {
    public enum Type { BOOL, NUMBER, COLOR, CHOICE, KEY }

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

    /** A keyboard key (GLFW key code), rebound from the menu. */
    public static Setting key(String key, String label, int defCode) {
        return new Setting(key, label, Type.KEY, defCode, 0, 400, 1);
    }

    public static String keyName(int code) {
        return switch (code) {
            case 32 -> "Space"; case 257 -> "Enter"; case 258 -> "Tab"; case 259 -> "Backspace";
            case 260 -> "Insert"; case 261 -> "Delete"; case 262 -> "Right"; case 263 -> "Left";
            case 264 -> "Down"; case 265 -> "Up"; case 266 -> "Page Up"; case 267 -> "Page Down";
            case 268 -> "Home"; case 269 -> "End"; case 280 -> "Caps Lock";
            case 340 -> "L Shift"; case 344 -> "R Shift"; case 341 -> "L Ctrl"; case 345 -> "R Ctrl";
            case 342 -> "L Alt"; case 346 -> "R Alt";
            default -> {
                if (code >= 290 && code <= 301) yield "F" + (code - 289);
                String n = code > 0 ? org.lwjgl.glfw.GLFW.glfwGetKeyName(code, 0) : null;
                yield n != null ? n.toUpperCase(Locale.ROOT) : (code <= 0 ? "None" : "Key " + code);
            }
        };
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
            case KEY -> keyName((int) value);
            case NUMBER -> step >= 1 ? String.valueOf((int) value) : String.format(Locale.ROOT, step >= 0.1 ? "%.1f" : "%.2f", value);
        };
    }
}
