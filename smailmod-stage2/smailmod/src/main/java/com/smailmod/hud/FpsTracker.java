package com.smailmod.hud;

import net.minecraft.client.MinecraftClient;

/** Samples FPS every 100 ms and keeps the last 60 seconds. */
public final class FpsTracker {
    private static final int[] buf = new int[600];
    private static int idx, count;
    private static long last;

    public static void update(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        if (now - last < 100) return;
        last = now;
        buf[idx] = mc.getCurrentFps();
        idx = (idx + 1) % buf.length;
        count = Math.min(count + 1, buf.length);
    }
    public static int max() { int m = 0; for (int i = 0; i < count; i++) m = Math.max(m, buf[i]); return m; }
    public static int min() { if (count == 0) return 0; int m = Integer.MAX_VALUE; for (int i = 0; i < count; i++) m = Math.min(m, buf[i]); return m; }
    public static int avg() { if (count == 0) return 0; long s = 0; for (int i = 0; i < count; i++) s += buf[i]; return (int) (s / count); }

    private FpsTracker() {}
}
