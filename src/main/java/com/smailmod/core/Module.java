package com.smailmod.core;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public final String id, name;
    public final Category category;
    public final boolean defEnabled;
    public boolean enabled;
    /** GLFW key code that toggles this module (0 = not bound). */
    public int bind;
    public final List<Setting> settings = new ArrayList<>();

    public Module(String id, String name, Category category, boolean defEnabled) {
        this.id = id; this.name = name; this.category = category;
        this.defEnabled = defEnabled; this.enabled = defEnabled;
    }

    public Module add(Setting s) { settings.add(s); return this; }

    public Setting get(String key) {
        for (Setting s : settings) if (s.key.equals(key)) return s;
        throw new IllegalArgumentException("No setting " + key + " in " + id);
    }
    public boolean on(String key) { return get(key).bool(); }
    public double num(String key) { return get(key).value; }

    public void reset() {
        enabled = defEnabled;
        bind = 0;
        settings.forEach(Setting::reset);
    }
}
