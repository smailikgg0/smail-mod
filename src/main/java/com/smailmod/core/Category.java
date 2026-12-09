package com.smailmod.core;

public enum Category {
    VISUALS("Visuals"), RENDER("Render"), HUD("HUD"), ANIMATIONS("Animations"),
    WORLD("World"), INTERFACE("Interface"), MISC("Miscellaneous");

    public final String label;
    Category(String label) { this.label = label; }
}
