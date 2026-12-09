package com.smailmod.hud;

import com.smailmod.core.Module;
import com.smailmod.core.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Small toast messages in the bottom-right corner (for example when a module is toggled by its key). */
public final class Notifications {
    private record Note(String text, boolean on, long start) {}

    private static final List<Note> LIST = new ArrayList<>();

    public static void toggled(Module m) {
        if (!ModuleManager.NOTIFY.enabled || !ModuleManager.NOTIFY.on("toggle")) return;
        LIST.add(new Note(m.name + (m.enabled ? " enabled" : " disabled"), m.enabled, System.currentTimeMillis()));
        while (LIST.size() > 5) LIST.remove(0);
    }

    public static void render(DrawContext ctx, MinecraftClient mc) {
        if (LIST.isEmpty()) return;
        long now = System.currentTimeMillis();
        long life = (long) (ModuleManager.NOTIFY.num("duration") * 1000);
        LIST.removeIf(n -> now - n.start() > life);

        TextRenderer tr = mc.textRenderer;
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        int y = sh - 34;
        for (int i = LIST.size() - 1; i >= 0; i--) {
            Note n = LIST.get(i);
            long age = now - n.start();
            float slide = Math.min(1f, age / 200f);
            float fade = Math.min(1f, Math.max(0f, (life - age) / 300f));
            float a = Math.min(slide, fade);
            if (a < 0.05f) { y -= 20; continue; }
            int rgb = n.on() ? 0x55FF77 : 0xFF5555;
            int w = tr.getWidth(n.text()) + 16, h = 16;
            int x = sw - w - 8 + (int) ((1f - slide) * 24);
            Gfx.rounded(ctx, x, y, w, h, 4, Gfx.argb((int) (190 * a), 0x0B0B12), Gfx.argb((int) (110 * a), rgb));
            ctx.drawText(tr, n.text(), x + 8, y + 4, Gfx.argb((int) (255 * a), rgb), false);
            y -= 20;
        }
    }

    private Notifications() {}
}
