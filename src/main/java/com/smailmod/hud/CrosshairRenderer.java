package com.smailmod.hud;

import com.smailmod.core.Module;
import com.smailmod.core.ModuleManager;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Custom crosshair drawn in the centre of the screen instead of the vanilla one. */
public final class CrosshairRenderer {
    public static void draw(DrawContext ctx) {
        Module m = ModuleManager.CROSSHAIR;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        int size = (int) m.num("size"), gap = (int) m.num("gap"), t = (int) m.num("thickness");
        int a = (int) (m.num("opacity") / 100.0 * 255);
        int col = Gfx.argb(a, m.get("color").rgb());
        int dark = Gfx.argb(a, 0x000000);
        int half = t / 2;

        List<int[]> rects = new ArrayList<>();
        switch (m.get("style").index()) {
            case 0, 2 -> {
                int g = m.get("style").index() == 2 ? 0 : gap;
                rects.add(new int[]{cx - half, cy - g - size, cx - half + t, cy - g});
                rects.add(new int[]{cx - half, cy + g, cx - half + t, cy + g + size});
                rects.add(new int[]{cx - g - size, cy - half, cx - g, cy - half + t});
                rects.add(new int[]{cx + g, cy - half, cx + g + size, cy - half + t});
            }
            case 1 -> {
                int s = Math.max(1, t + 1);
                rects.add(new int[]{cx - s / 2, cy - s / 2, cx - s / 2 + s, cy - s / 2 + s});
            }
            default -> {
                double r = gap + size;
                for (int i = 0; i < 28; i++) {
                    double ang = Math.PI * 2 * i / 28;
                    int px = cx + (int) Math.round(Math.cos(ang) * r), py = cy + (int) Math.round(Math.sin(ang) * r);
                    rects.add(new int[]{px - half, py - half, px - half + t, py - half + t});
                }
            }
        }
        if (m.on("outline"))
            for (int[] r : rects) ctx.fill(r[0] - 1, r[1] - 1, r[2] + 1, r[3] + 1, dark);
        for (int[] r : rects) ctx.fill(r[0], r[1], r[2], r[3], col);
    }

    private CrosshairRenderer() {}
}
