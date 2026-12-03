package com.smailmod.hud;

import net.minecraft.client.gui.DrawContext;

public final class Gfx {
    public static int argb(int alpha, int rgb) { return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF); }

    /** Rounded rectangle built from 1px rows. border == 0 means no outline. */
    public static void rounded(DrawContext c, int x, int y, int w, int h, int r, int fill, int border) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int row = 0; row < h; row++) {
            int d = row < r ? row : (row >= h - r ? h - 1 - row : r);
            int inset = d < r ? (int) Math.round(r - Math.sqrt(r * r - Math.pow(r - d - 0.5, 2))) : 0;
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, fill);
            if (border != 0) {
                if (row == 0 || row == h - 1) {
                    c.fill(x + inset, y + row, x + w - inset, y + row + 1, border);
                } else {
                    c.fill(x + inset, y + row, x + inset + 1, y + row + 1, border);
                    c.fill(x + w - inset - 1, y + row, x + w - inset, y + row + 1, border);
                }
            }
        }
    }
    private Gfx() {}
}
