package com.smailmod.core;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    public static final List<Module> ALL = new ArrayList<>();

    public static final Module PULSE = register(new Module("pulsebar", "Pulse Bar", Category.HUD, true)
            .add(Setting.bool("logo", "Logo", true))
            .add(Setting.bool("head", "Head", true))
            .add(Setting.bool("name", "Nickname", true))
            .add(Setting.bool("ping", "Ping", true))
            .add(Setting.bool("fps", "FPS", true))
            .add(Setting.num("posX", "X position %", 50, 0, 100, 1))
            .add(Setting.num("posY", "Y position %", 2, 0, 100, 1))
            .add(Setting.num("opacity", "Opacity %", 65, 0, 100, 1))
            .add(Setting.num("scale", "Scale", 1.0, 0.5, 2.0, 0.1))
            .add(Setting.color("color", "Text color", 0)));

    public static final Module INFO = register(new Module("infohud", "FPS & Coordinates", Category.HUD, true)
            .add(Setting.bool("fps", "Current FPS", true))
            .add(Setting.bool("max", "Max FPS", true))
            .add(Setting.bool("avg", "Avg FPS", true))
            .add(Setting.bool("min", "Min FPS", true))
            .add(Setting.bool("coords", "Coordinates", true))
            .add(Setting.num("posX", "X position %", 1, 0, 100, 1))
            .add(Setting.num("posY", "Y position %", 12, 0, 100, 1))
            .add(Setting.num("opacity", "Background %", 35, 0, 100, 1))
            .add(Setting.num("scale", "Text size", 1.0, 0.5, 2.5, 0.1))
            .add(Setting.color("color", "Text color", 0)));

    public static final Module ATTACK = register(new Module("attackindicator", "Attack Indicator", Category.HUD, false)
            .add(Setting.bool("hideFull", "Hide when ready", true))
            .add(Setting.bool("percent", "Show percent", false))
            .add(Setting.num("offsetX", "X offset", 0, -100, 100, 1))
            .add(Setting.num("offsetY", "Y offset", 14, -100, 100, 1))
            .add(Setting.num("scale", "Size", 1.0, 0.5, 3.0, 0.1))
            .add(Setting.num("opacity", "Opacity %", 70, 0, 100, 1))
            .add(Setting.color("color", "Bar color", 4)));

    public static final Module ARMOR = register(new Module("armorhud", "Armor HUD", Category.HUD, false)
            .add(Setting.bool("vertical", "Vertical layout", true))
            .add(Setting.bool("durability", "Show durability %", true))
            .add(Setting.num("posX", "X position %", 99, 0, 100, 1))
            .add(Setting.num("posY", "Y position %", 50, 0, 100, 1))
            .add(Setting.num("scale", "Size", 1.0, 0.5, 2.5, 0.1)));

    public static final Module EFFECTS = register(new Module("effectshud", "Effects HUD", Category.HUD, false)
            .add(Setting.bool("timer", "Show time left", true))
            .add(Setting.num("posX", "X position %", 1, 0, 100, 1))
            .add(Setting.num("posY", "Y position %", 35, 0, 100, 1))
            .add(Setting.num("scale", "Text size", 1.0, 0.5, 2.5, 0.1))
            .add(Setting.num("opacity", "Background %", 30, 0, 100, 1)));

    public static final Module COOLDOWNS = register(new Module("cooldownshud", "Cooldowns HUD", Category.HUD, false)
            .add(Setting.num("posX", "X position %", 50, 0, 100, 1))
            .add(Setting.num("posY", "Y position %", 70, 0, 100, 1))
            .add(Setting.num("scale", "Size", 1.0, 0.5, 2.5, 0.1))
            .add(Setting.color("color", "Bar color", 4)));

    public static final Module STREAMER = register(new Module("streamer", "Streamer Mode", Category.MISC, false)
            .add(Setting.bool("hideName", "Hide nickname", true))
            .add(Setting.bool("hideCoords", "Hide coordinates", true)));

    // ---- Stage 2: BactroMod-style visuals ----
    public static final Module FULLBRIGHT = register(new Module("fullbright", "Fullbright", Category.VISUALS, false)
            .add(Setting.num("level", "Brightness", 12, 1, 15, 0.5)));

    public static final Module NIGHTVISION = register(new Module("nvcleanup", "Night Vision Cleanup", Category.VISUALS, false));

    public static final Module PUMPKIN = register(new Module("nopumpkin", "No Pumpkin Blur", Category.VISUALS, false));

    public static final Module LOWFIRE = register(new Module("lowfire", "Low Fire", Category.VISUALS, false)
            .add(Setting.num("drop", "Fire drop", 0.3, 0.0, 0.6, 0.05)));

    public static final Module LOWSHIELD = register(new Module("lowshield", "Low Shield", Category.VISUALS, false)
            .add(Setting.num("drop", "Shield drop", 0.2, 0.0, 0.6, 0.05)));

    public static final Module ITEMSCALE = register(new Module("itemscale", "Item Scaling", Category.VISUALS, false)
            .add(Setting.num("scale", "Item scale", 0.8, 0.3, 1.5, 0.05)));

    public static final Module RIPTIDEFIX = register(new Module("riptidefix", "Riptide + Shield Fix", Category.VISUALS, false));

    // ---- Stage 3: fog and totem ----
    public static final Module FOG = register(new Module("fog", "Fog Controls", Category.WORLD, false)
            .add(Setting.bool("terrain", "No terrain fog", false))
            .add(Setting.num("distance", "Terrain fog dist x", 1.0, 1.0, 4.0, 0.1))
            .add(Setting.bool("water", "No water fog", false))
            .add(Setting.bool("lava", "No lava fog", false))
            .add(Setting.bool("snow", "No powder snow fog", false))
            .add(Setting.bool("overlay", "No underwater overlay", false)));

    public static final Module BOATMAP = register(new Module("boatmap", "Boat Map Visibility", Category.VISUALS, false));

    public static final Module TOTEM = register(new Module("totempop", "Small Totem Pop", Category.ANIMATIONS, false)
            .add(Setting.bool("animation", "Show pop animation", true))
            .add(Setting.num("size", "Animation size %", 50, 10, 100, 5))
            .add(Setting.num("particles", "Particles %", 30, 0, 100, 5)));

    private static Module register(Module m) { ALL.add(m); return m; }

    public static List<Module> inCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : ALL) if (m.category == c) out.add(m);
        return out;
    }

    public static void resetAll() { ALL.forEach(Module::reset); }

    private ModuleManager() {}
}
