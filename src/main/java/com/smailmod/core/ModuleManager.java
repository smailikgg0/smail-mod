package com.smailmod.core;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    public static final List<Module> ALL = new ArrayList<>();

    public static final Module PULSE = register(new Module("pulsebar", "Pulse Bar", Category.HUD, true)
            .add(Setting.bool("logo", "Logo", true))
            .add(Setting.bool("brand", "Brand text (smailmod)", false))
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
            .add(Setting.num("offsetX", "X offset", 0, -300, 300, 1))
            .add(Setting.num("offsetY", "Y offset", 14, -300, 300, 1))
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

    public static final Module ASPECT = register(new Module("aspectratio", "Aspect Ratio", Category.VISUALS, false)
            .add(Setting.num("ratio", "Ratio (w/h)", 1.78, 0.8, 3.0, 0.01)));

    public static final Module TIME = register(new Module("timechanger", "Time Changer", Category.WORLD, false)
            .add(Setting.num("time", "Time of day", 6000, 0, 24000, 100)));

    public static final String[] PARTICLE_STYLES = {"End Rod", "Flame", "Soul Fire", "Glow", "Electric Spark", "Happy Villager", "Crit", "Enchanted Hit"};
    public static final String[] WORLD_STYLES = {"Snow", "Ash", "White Ash", "Cherry Leaves", "End Rod", "Glow"};

    public static final Module JUMP = register(new Module("jumpcircles", "Jump Circles", Category.ANIMATIONS, false)
            .add(Setting.choice("style", "Style", 0, PARTICLE_STYLES))
            .add(Setting.num("radius", "Radius", 1.2, 0.5, 3.0, 0.1))
            .add(Setting.num("count", "Particles", 24, 8, 64, 2)));

    public static final Module TRAILS = register(new Module("trails", "Trails", Category.ANIMATIONS, false)
            .add(Setting.choice("style", "Style", 3, PARTICLE_STYLES))
            .add(Setting.num("density", "Density", 2, 1, 6, 1)));

    public static final Module WORLDPART = register(new Module("worldparticles", "World Particles", Category.WORLD, false)
            .add(Setting.choice("style", "Style", 0, WORLD_STYLES))
            .add(Setting.num("density", "Density", 3, 1, 10, 1))
            .add(Setting.num("radius", "Radius", 12, 4, 24, 1)));

    public static final String[] HIT_SOUNDS = {"Orb Pickup", "Level Up", "Crit", "Arrow Hit", "Item Pickup", "Anvil"};

    public static final Module HITCOLOR = register(new Module("hitcolor", "Hit Color", Category.ANIMATIONS, false)
            .add(Setting.color("color", "Color", 4))
            .add(Setting.num("opacity", "Opacity %", 70, 10, 100, 5)));

    public static final Module HITSOUND = register(new Module("hitsound", "Hit Sound", Category.ANIMATIONS, false)
            .add(Setting.choice("sound", "Sound", 0, HIT_SOUNDS))
            .add(Setting.num("volume", "Volume %", 50, 0, 100, 5))
            .add(Setting.num("pitch", "Pitch", 1.0, 0.5, 2.0, 0.05)));

    public static final Module MENU = register(new Module("menu", "Menu", Category.INTERFACE, true)
            .add(Setting.key("key", "Menu key", 344)));

    public static final Module HAND = register(new Module("customhand", "Custom Hand", Category.ANIMATIONS, false)
            .add(Setting.num("scale", "Hand scale", 1.0, 0.3, 1.5, 0.05))
            .add(Setting.num("offX", "Offset X", 0.0, -0.5, 0.5, 0.05))
            .add(Setting.num("offY", "Offset Y", 0.0, -0.5, 0.5, 0.05))
            .add(Setting.num("offZ", "Offset Z", 0.0, -0.5, 0.5, 0.05)));

    public static final Module TWEAKS = register(new Module("rendertweaks", "Render Tweaks", Category.ANIMATIONS, false)
            .add(Setting.bool("noHurtTilt", "No hurt camera tilt", true))
            .add(Setting.bool("noBob", "No view bobbing", false)));

    public static final Module WORLDCUSTOM = register(new Module("worldcustomizer", "World Customizer", Category.WORLD, false)
            .add(Setting.color("color", "Sky/fog tint", 2))
            .add(Setting.num("strength", "Tint strength %", 30, 0, 100, 5)));

    public static final Module PARTICLES = register(new Module("particles", "Particles", Category.WORLD, false)
            .add(Setting.num("density", "Particle density %", 50, 10, 100, 10)));

    public static final Module WATERMARK = register(new Module("watermark", "Watermark", Category.HUD, false)
            .add(Setting.bool("fps", "Show FPS", true))
            .add(Setting.num("posX", "X position %", 1, 0, 100, 1))
            .add(Setting.num("posY", "Y position %", 1, 0, 100, 1))
            .add(Setting.num("scale", "Size", 1.0, 0.5, 2.5, 0.1))
            .add(Setting.num("opacity", "Opacity %", 65, 0, 100, 1))
            .add(Setting.color("color", "Text color", 4)));

    public static final Module FUNCLIST = register(new Module("functionlist", "Function List", Category.HUD, false)
            .add(Setting.bool("includeHud", "Include HUD modules", false))
            .add(Setting.num("posX", "X position %", 99, 0, 100, 1))
            .add(Setting.num("posY", "Y position %", 1, 0, 100, 1))
            .add(Setting.num("scale", "Size", 1.0, 0.5, 2.5, 0.1))
            .add(Setting.num("opacity", "Opacity %", 45, 0, 100, 1))
            .add(Setting.color("color", "Text color", 0))
            .add(Setting.color("accent", "Accent color", 4)));

    public static final Module KEYSTROKES = register(new Module("keystrokes", "Keystrokes", Category.HUD, false)
            .add(Setting.bool("cps", "Show CPS", true))
            .add(Setting.num("posX", "X position %", 2, 0, 100, 1))
            .add(Setting.num("posY", "Y position %", 70, 0, 100, 1))
            .add(Setting.num("scale", "Size", 1.0, 0.5, 2.5, 0.1))
            .add(Setting.num("opacity", "Opacity %", 55, 0, 100, 1))
            .add(Setting.color("color", "Pressed color", 4)));

    public static final Module SHIELD = register(new Module("shieldstatus", "Shield Status", Category.HUD, false)
            .add(Setting.bool("hideNoShield", "Hide without shield", true))
            .add(Setting.num("posX", "X position %", 50, 0, 100, 1))
            .add(Setting.num("posY", "Y position %", 62, 0, 100, 1))
            .add(Setting.num("scale", "Size", 1.0, 0.5, 2.5, 0.1))
            .add(Setting.num("opacity", "Opacity %", 55, 0, 100, 1))
            .add(Setting.color("color", "Ready color", 3)));

    public static final Module NOTIFY = register(new Module("notifications", "Notifications", Category.INTERFACE, true)
            .add(Setting.bool("toggle", "Module toggle messages", true))
            .add(Setting.num("duration", "Duration (s)", 2.5, 1.0, 6.0, 0.5)));

    public static final String[] CROSS_STYLES = {"Cross", "Dot", "Plus", "Circle"};

    public static final Module ZOOM = register(new Module("zoom", "Zoom", Category.RENDER, false)
            .add(Setting.num("factor", "Zoom factor", 4.0, 1.5, 10.0, 0.5))
            .add(Setting.bool("hold", "Hold key to zoom", true)));

    public static final Module CROSSHAIR = register(new Module("crosshair", "Crosshair", Category.RENDER, false)
            .add(Setting.choice("style", "Style", 0, CROSS_STYLES))
            .add(Setting.num("size", "Arm length", 4, 1, 14, 1))
            .add(Setting.num("gap", "Gap", 2, 0, 10, 1))
            .add(Setting.num("thickness", "Thickness", 1, 1, 4, 1))
            .add(Setting.num("opacity", "Opacity %", 100, 10, 100, 5))
            .add(Setting.bool("outline", "Outline", true))
            .add(Setting.color("color", "Color", 0)));

    public static final Module THIRDPERSON = register(new Module("thirdperson", "Third Person", Category.RENDER, false)
            .add(Setting.num("distance", "Camera distance", 4.0, 1.0, 12.0, 0.5)));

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
