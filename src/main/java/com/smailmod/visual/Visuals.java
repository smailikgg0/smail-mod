package com.smailmod.visual;

import com.smailmod.core.ModuleManager;
import net.minecraft.client.util.math.MatrixStack;

import java.util.HashSet;
import java.util.Set;

/** Helper logic called from mixins. Keeps mixin classes tiny. */
public final class Visuals {
    private static final Set<String> LOGGED = new HashSet<>();
    private static boolean firePushed;
    /** True while options.txt is being written (set by GameOptionsMixin). */
    public static volatile boolean savingOptions;

    /** Logs once per hook so you can verify in latest.log that a mixin really fired. */
    public static void hit(String hook) {
        if (LOGGED.add(hook)) System.out.println("[SmailMod] hook active: " + hook);
    }

    public static void fireBegin(MatrixStack m) {
        if (!ModuleManager.LOWFIRE.enabled) return;
        hit("lowfire");
        m.push();
        m.translate(0.0, -ModuleManager.LOWFIRE.num("drop"), 0.0);
        firePushed = true;
    }

    public static void fireEnd(MatrixStack m) {
        if (!firePushed) return;
        m.pop();
        firePushed = false;
    }

    private Visuals() {}
}
