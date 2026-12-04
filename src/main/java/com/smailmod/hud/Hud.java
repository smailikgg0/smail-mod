package com.smailmod.hud;

import com.smailmod.SmailMod;
import com.smailmod.core.Module;
import com.smailmod.core.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Hud {
    private static final Identifier LOGO = Identifier.of(SmailMod.ID, "textures/gui/logo.png");
    private static float pulseAnim, infoAnim;
    private static long lastNs = System.nanoTime();

    public static void register() {
        HudElementRegistry.addLast(Identifier.of(SmailMod.ID, "hud"), Hud::render);
    }

    private static float approach(float cur, boolean on, float dt) {
        float target = on ? 1f : 0f;
        return cur + (target - cur) * Math.min(1f, dt * 10f);
    }

    private static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastNs) / 1e9f);
        lastNs = now;
        FpsTracker.update(mc);

        pulseAnim = approach(pulseAnim, ModuleManager.PULSE.enabled, dt);
        infoAnim = approach(infoAnim, ModuleManager.INFO.enabled, dt);
        if (pulseAnim > 0.02f) renderPulse(ctx, mc, ModuleManager.PULSE, pulseAnim);
        if (infoAnim > 0.02f) renderInfo(ctx, mc, ModuleManager.INFO, infoAnim);
        if (ModuleManager.ATTACK.enabled) renderAttack(ctx, mc, ModuleManager.ATTACK);
    }

    // ---------- PulseVisuals-style bar ----------
    private interface Seg { void draw(DrawContext c, TextRenderer tr, int x, int textColor, int a); }

    private static void renderPulse(DrawContext ctx, MinecraftClient mc, Module m, float anim) {
        TextRenderer tr = mc.textRenderer;
        int textRgb = m.get("color").rgb();
        int a = (int) (255 * anim);
        int bgA = (int) (m.num("opacity") / 100.0 * 255 * anim);
        String name = ModuleManager.STREAMER.enabled && ModuleManager.STREAMER.on("hideName")
                ? "Player" : mc.player.getName().getString();

        PlayerListEntry entry = mc.getNetworkHandler() == null ? null
                : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        int ping = entry == null ? 0 : entry.getLatency();

        List<Integer> widths = new ArrayList<>();
        List<Seg> segs = new ArrayList<>();

        if (m.on("logo")) {
            widths.add(12);
            segs.add((c, t, x, col, al) -> {
                // 16x16 texture drawn at 12x12 (same size as the player head)
                Matrix3x2fStack ls = c.getMatrices();
                ls.pushMatrix();
                ls.translate(x, 4);
                ls.scale(0.75f, 0.75f);
                c.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, 0, 0, 0f, 0f, 16, 16, 16, 16);
                ls.popMatrix();
            });
        }
        boolean head = m.on("head") && entry != null, nm = m.on("name");
        if (head || nm) {
            int w = (head ? 12 : 0) + (head && nm ? 4 : 0) + (nm ? tr.getWidth(name) : 0);
            widths.add(w);
            segs.add((c, t, x, col, al) -> {
                int cx = x;
                if (head) { PlayerSkinDrawer.draw(c, entry.getSkinTextures(), cx, 4, 12); cx += 16; }
                if (nm) c.drawText(t, name, cx, 6, col, false);
            });
        }
        if (m.on("ping")) {
            String n = String.valueOf(ping);
            widths.add(tr.getWidth(n + " ms"));
            segs.add((c, t, x, col, al) -> {
                c.drawText(t, n, x, 6, col, false);
                c.drawText(t, " ms", x + t.getWidth(n), 6, Gfx.argb(al, 0xAAAAAA), false);
            });
        }
        if (m.on("fps")) {
            String n = String.valueOf(mc.getCurrentFps());
            widths.add(tr.getWidth(n + " FPS"));
            segs.add((c, t, x, col, al) -> {
                c.drawText(t, n, x, 6, col, false);
                c.drawText(t, " FPS", x + t.getWidth(n), 6, Gfx.argb(al, 0xAAAAAA), false);
            });
        }
        if (segs.isEmpty()) return;

        int pad = 7, gap = 6, h = 20;
        int w = pad * 2 + (segs.size() - 1) * (gap * 2 + 1);
        for (int sw : widths) w += sw;

        float scale = (float) m.num("scale");
        int sx = ctx.getScaledWindowWidth(), sy = ctx.getScaledWindowHeight();
        int px = (int) ((sx - w * scale) * m.num("posX") / 100.0);
        int py = (int) ((sy - h * scale) * m.num("posY") / 100.0);

        Matrix3x2fStack st = ctx.getMatrices();
        st.pushMatrix();
        st.translate(px, py);
        st.scale(scale, scale);

        Gfx.rounded(ctx, 0, 0, w, h, 5, Gfx.argb(bgA, 0x0B0B12), Gfx.argb((int) (70 * anim), 0xFFFFFF));
        int x = pad, col = Gfx.argb(a, textRgb);
        for (int i = 0; i < segs.size(); i++) {
            segs.get(i).draw(ctx, tr, x, col, a);
            x += widths.get(i);
            if (i < segs.size() - 1) {
                x += gap;
                ctx.fill(x, 5, x + 1, h - 5, Gfx.argb((int) (60 * anim), 0xFFFFFF));
                x += 1 + gap;
            }
        }
        st.popMatrix();
    }

    // ---------- FPS min/avg/max + XYZ ----------
    private static void renderInfo(DrawContext ctx, MinecraftClient mc, Module m, float anim) {
        TextRenderer tr = mc.textRenderer;
        List<String> lines = new ArrayList<>();

        List<String> extra = new ArrayList<>();
        if (m.on("max")) extra.add("max. " + FpsTracker.max());
        if (m.on("avg")) extra.add("avg. " + FpsTracker.avg());
        if (m.on("min")) extra.add("min. " + FpsTracker.min());
        String fps = m.on("fps") ? mc.getCurrentFps() + " FPS" : "";
        if (!extra.isEmpty()) fps += (fps.isEmpty() ? "" : " ") + "(" + String.join(" / ", extra) + ")";
        if (!fps.isEmpty()) lines.add(fps);

        if (m.on("coords")) {
            if (ModuleManager.STREAMER.enabled && ModuleManager.STREAMER.on("hideCoords"))
                lines.add("X: ?, Y: ?, Z: ?");
            else lines.add(String.format(Locale.ROOT, "X: %.2f, Y: %.2f, Z: %.2f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        if (lines.isEmpty()) return;

        int w = 0;
        for (String l : lines) w = Math.max(w, tr.getWidth(l));
        int lh = 10, h = lines.size() * lh + 2;
        float scale = (float) m.num("scale");
        int px = (int) ((ctx.getScaledWindowWidth() - (w + 4) * scale) * m.num("posX") / 100.0);
        int py = (int) ((ctx.getScaledWindowHeight() - h * scale) * m.num("posY") / 100.0);

        Matrix3x2fStack st = ctx.getMatrices();
        st.pushMatrix();
        st.translate(px, py);
        st.scale(scale, scale);
        int bgA = (int) (m.num("opacity") / 100.0 * 255 * anim);
        if (bgA > 0) ctx.fill(0, 0, w + 4, h, Gfx.argb(bgA, 0x000000));
        int col = Gfx.argb((int) (255 * anim), m.get("color").rgb());
        for (int i = 0; i < lines.size(); i++) ctx.drawText(tr, lines.get(i), 2, 2 + i * lh, col, true);
        st.popMatrix();
    }

    // ---------- Attack cooldown indicator ----------
    private static void renderAttack(DrawContext ctx, MinecraftClient mc, Module m) {
        float progress = Math.max(0f, Math.min(1f, mc.player.getAttackCooldownProgress(0.0f)));
        boolean full = progress >= 0.999f;
        if (full && m.on("hideFull")) return;

        int w = 30, h = 4;
        float scale = (float) m.num("scale");
        int cx = ctx.getScaledWindowWidth() / 2 + (int) m.num("offsetX");
        int cy = ctx.getScaledWindowHeight() / 2 + (int) m.num("offsetY");
        int a = (int) (m.num("opacity") / 100.0 * 255);
        int rgb = m.get("color").rgb();

        Matrix3x2fStack st = ctx.getMatrices();
        st.pushMatrix();
        st.translate(cx, cy);
        st.scale(scale, scale);
        int x = -w / 2;
        ctx.fill(x - 1, -1, x + w + 1, h + 1, Gfx.argb(a / 2, 0x000000));
        ctx.fill(x, 0, x + w, h, Gfx.argb(a / 3, 0x000000));
        ctx.fill(x, 0, x + (int) (w * progress), h, Gfx.argb(a, rgb));
        if (m.on("percent")) {
            String txt = (int) (progress * 100) + "%";
            ctx.drawText(mc.textRenderer, txt, -mc.textRenderer.getWidth(txt) / 2, h + 3,
                    Gfx.argb(Math.max(a, 90), 0xFFFFFF), true);
        }
        st.popMatrix();
    }

    private Hud() {}
}
