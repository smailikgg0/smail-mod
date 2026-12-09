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

import com.smailmod.core.Category;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;

public final class Hud {
    private static final Identifier LOGO = Identifier.of(SmailMod.ID, "textures/gui/logo.png");
    /** Last drawn bounds {x, y, w, h} of every HUD element (used by the HUD editor). */
    public static final java.util.Map<String, int[]> LAST = new java.util.HashMap<>();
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
        if (ModuleManager.ARMOR.enabled) renderArmor(ctx, mc, ModuleManager.ARMOR);
        if (ModuleManager.EFFECTS.enabled) renderEffects(ctx, mc, ModuleManager.EFFECTS);
        if (ModuleManager.COOLDOWNS.enabled) renderCooldowns(ctx, mc, ModuleManager.COOLDOWNS);
        if (ModuleManager.WATERMARK.enabled) renderWatermark(ctx, mc, ModuleManager.WATERMARK);
        if (ModuleManager.FUNCLIST.enabled) renderFuncList(ctx, mc, ModuleManager.FUNCLIST);
        if (ModuleManager.KEYSTROKES.enabled) renderKeystrokes(ctx, mc, ModuleManager.KEYSTROKES);
        if (ModuleManager.SHIELD.enabled) renderShield(ctx, mc, ModuleManager.SHIELD);
        Notifications.render(ctx, mc);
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
        boolean brand = m.on("brand");
        if (brand) {
            String brandText = "smailmod";
            widths.add(tr.getWidth(brandText));
            segs.add((c, t, x, col, al) -> c.drawText(t, brandText, x, 6, col, false));
        }
        boolean head = !brand && m.on("head") && entry != null, nm = !brand && m.on("name");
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
        LAST.put("pulsebar", new int[]{px, py, (int) (w * scale), (int) (h * scale)});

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
        LAST.put("infohud", new int[]{px, py, (int) ((w + 4) * scale), (int) (h * scale)});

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
        LAST.put("attackindicator", new int[]{cx - (int) (w * scale / 2), cy, (int) (w * scale), (int) (h * scale)});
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

    // ---------- Armor HUD ----------
    private static void renderArmor(DrawContext ctx, MinecraftClient mc, Module m) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        List<ItemStack> items = new ArrayList<>();
        for (EquipmentSlot slot : slots) {
            ItemStack st = mc.player.getEquippedStack(slot);
            if (!st.isEmpty()) items.add(st);
        }
        if (items.isEmpty()) return;

        TextRenderer tr = mc.textRenderer;
        boolean vertical = m.on("vertical"), dur = m.on("durability");
        int cell = dur ? (vertical ? 18 : 40) : 18;
        int w = vertical ? (dur ? 16 + 3 + tr.getWidth("100%") : 16) : items.size() * cell;
        int h = vertical ? items.size() * 18 : (dur ? 16 + 11 : 16);
        float scale = (float) m.num("scale");
        int px = (int) ((ctx.getScaledWindowWidth() - w * scale) * m.num("posX") / 100.0);
        int py = (int) ((ctx.getScaledWindowHeight() - h * scale) * m.num("posY") / 100.0);
        LAST.put("armorhud", new int[]{px, py, (int) (w * scale), (int) (h * scale)});

        Matrix3x2fStack st = ctx.getMatrices();
        st.pushMatrix();
        st.translate(px, py);
        st.scale(scale, scale);
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            int x = vertical ? 0 : i * cell;
            int y = vertical ? i * 18 : 0;
            ctx.drawItem(stack, x, y);
            if (dur && stack.isDamageable()) {
                int max = stack.getMaxDamage();
                int pct = Math.max(0, Math.min(100, 100 * (max - stack.getDamage()) / Math.max(1, max)));
                int rgb = ((255 * (100 - pct) / 100) << 16) | ((255 * pct / 100) << 8);
                String txt = pct + "%";
                if (vertical) ctx.drawText(tr, txt, x + 19, y + 4, Gfx.argb(255, rgb), true);
                else ctx.drawText(tr, txt, x + 8 - tr.getWidth(txt) / 2, y + 18, Gfx.argb(255, rgb), true);
            }
        }
        st.popMatrix();
    }

    // ---------- Potion effects HUD ----------
    private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

    private static void renderEffects(DrawContext ctx, MinecraftClient mc, Module m) {
        List<String> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            String name = e.getEffectType().value().getName().getString();
            int amp = e.getAmplifier();
            String lvl = amp < ROMAN.length ? ROMAN[amp] : String.valueOf(amp + 1);
            String line = name + " " + lvl;
            if (m.on("timer")) {
                if (e.isInfinite()) line += "  **:**";
                else {
                    int sec = Math.max(0, e.getDuration() / 20);
                    line += String.format(Locale.ROOT, "  %d:%02d", sec / 60, sec % 60);
                }
            }
            lines.add(line);
            colors.add(e.getEffectType().value().getColor());
        }
        if (lines.isEmpty()) return;

        TextRenderer tr = mc.textRenderer;
        int w = 0;
        for (String l : lines) w = Math.max(w, tr.getWidth(l));
        int h = lines.size() * 10 + 2;
        float scale = (float) m.num("scale");
        int px = (int) ((ctx.getScaledWindowWidth() - (w + 4) * scale) * m.num("posX") / 100.0);
        int py = (int) ((ctx.getScaledWindowHeight() - h * scale) * m.num("posY") / 100.0);
        LAST.put("effectshud", new int[]{px, py, (int) ((w + 4) * scale), (int) (h * scale)});

        Matrix3x2fStack st = ctx.getMatrices();
        st.pushMatrix();
        st.translate(px, py);
        st.scale(scale, scale);
        int bgA = (int) (m.num("opacity") / 100.0 * 255);
        if (bgA > 0) ctx.fill(0, 0, w + 4, h, Gfx.argb(bgA, 0x000000));
        for (int i = 0; i < lines.size(); i++) {
            int rgb = colors.get(i) == 0 ? 0xFFFFFF : colors.get(i);
            ctx.drawText(tr, lines.get(i), 2, 2 + i * 10, Gfx.argb(255, rgb), true);
        }
        st.popMatrix();
    }

    // ---------- Vanilla item cooldowns HUD ----------
    private static void renderCooldowns(DrawContext ctx, MinecraftClient mc, Module m) {
        Map<Item, Float> active = new LinkedHashMap<>();
        var inv = mc.player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty() || active.containsKey(stack.getItem())) continue;
            float p = mc.player.getItemCooldownManager().getCooldownProgress(stack, 0.0f);
            if (p > 0f) active.put(stack.getItem(), p);
        }
        if (active.isEmpty()) return;

        int count = active.size();
        int w = count * 22, h = 22;
        float scale = (float) m.num("scale");
        int px = (int) ((ctx.getScaledWindowWidth() - w * scale) * m.num("posX") / 100.0);
        int py = (int) ((ctx.getScaledWindowHeight() - h * scale) * m.num("posY") / 100.0);
        LAST.put("cooldownshud", new int[]{px, py, (int) (w * scale), (int) (h * scale)});
        int rgb = m.get("color").rgb();

        Matrix3x2fStack st = ctx.getMatrices();
        st.pushMatrix();
        st.translate(px, py);
        st.scale(scale, scale);
        int i = 0;
        for (Map.Entry<Item, Float> en : active.entrySet()) {
            int x = i * 22;
            ctx.drawItem(new ItemStack(en.getKey()), x, 0);
            ctx.fill(x, 18, x + 16, 21, Gfx.argb(160, 0x000000));
            ctx.fill(x, 18, x + (int) (16 * (1f - en.getValue())), 21, Gfx.argb(255, rgb));
            i++;
        }
        st.popMatrix();
    }

    // ---------- Watermark ----------
    private static void renderWatermark(DrawContext ctx, MinecraftClient mc, Module m) {
        TextRenderer tr = mc.textRenderer;
        String text = "Smail Mod Pro" + (m.on("fps") ? "  |  " + mc.getCurrentFps() + " FPS" : "");
        int w = tr.getWidth(text) + 12, h = 16;
        float scale = (float) m.num("scale");
        int px = (int) ((ctx.getScaledWindowWidth() - w * scale) * m.num("posX") / 100.0);
        int py = (int) ((ctx.getScaledWindowHeight() - h * scale) * m.num("posY") / 100.0);
        LAST.put("watermark", new int[]{px, py, (int) (w * scale), (int) (h * scale)});

        Matrix3x2fStack st = ctx.getMatrices();
        st.pushMatrix();
        st.translate(px, py);
        st.scale(scale, scale);
        Gfx.rounded(ctx, 0, 0, w, h, 4, Gfx.argb((int) (m.num("opacity") / 100.0 * 255), 0x0B0B12), Gfx.argb(70, 0xFFFFFF));
        ctx.drawText(tr, text, 6, 4, Gfx.argb(255, m.get("color").rgb()), false);
        st.popMatrix();
    }

    // ---------- Function list (enabled modules) ----------
    private static void renderFuncList(DrawContext ctx, MinecraftClient mc, Module m) {
        TextRenderer tr = mc.textRenderer;
        List<String> names = new ArrayList<>();
        for (Module mod : ModuleManager.ALL) {
            if (!mod.enabled || mod == ModuleManager.MENU) continue;
            if (!m.on("includeHud") && mod.category == Category.HUD) continue;
            names.add(mod.name);
        }
        if (names.isEmpty()) return;
        names.sort((a, b) -> tr.getWidth(b) - tr.getWidth(a));

        int w = tr.getWidth(names.get(0)) + 10, lh = 11, h = names.size() * lh;
        float scale = (float) m.num("scale");
        int px = (int) ((ctx.getScaledWindowWidth() - w * scale) * m.num("posX") / 100.0);
        int py = (int) ((ctx.getScaledWindowHeight() - h * scale) * m.num("posY") / 100.0);
        LAST.put("functionlist", new int[]{px, py, (int) (w * scale), (int) (h * scale)});

        int bg = Gfx.argb((int) (m.num("opacity") / 100.0 * 255), 0x000000);
        int text = Gfx.argb(255, m.get("color").rgb()), accent = Gfx.argb(255, m.get("accent").rgb());
        Matrix3x2fStack st = ctx.getMatrices();
        st.pushMatrix();
        st.translate(px, py);
        st.scale(scale, scale);
        for (int i = 0; i < names.size(); i++) {
            String n = names.get(i);
            int y = i * lh;
            int lw = tr.getWidth(n) + 10;
            ctx.fill(w - lw, y, w, y + lh, bg);
            ctx.fill(w - 2, y, w, y + lh, accent);
            ctx.drawText(tr, n, w - lw + 3, y + 2, text, true);
        }
        st.popMatrix();
    }

    // ---------- Keystrokes ----------
    private static final Deque<Long> CLICKS_L = new ArrayDeque<>(), CLICKS_R = new ArrayDeque<>();
    private static boolean wasL, wasR;

    private static int cps(Deque<Long> q) {
        long now = System.currentTimeMillis();
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
        return q.size();
    }

    private static void key(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, String label,
                            boolean down, int bgA, int accent) {
        Gfx.rounded(ctx, x, y, w, h, 3, down ? Gfx.argb(200, accent) : Gfx.argb(bgA, 0x0B0B12), Gfx.argb(70, 0xFFFFFF));
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2 + 1, down ? 0xFF000000 : 0xFFFFFFFF, false);
    }

    private static void renderKeystrokes(DrawContext ctx, MinecraftClient mc, Module m) {
        TextRenderer tr = mc.textRenderer;
        long win = mc.getWindow().getHandle();
        boolean free = mc.currentScreen == null;
        boolean w = free && GLFW.glfwGetKey(win, GLFW.GLFW_KEY_W) == GLFW.GLFW_PRESS;
        boolean a = free && GLFW.glfwGetKey(win, GLFW.GLFW_KEY_A) == GLFW.GLFW_PRESS;
        boolean s = free && GLFW.glfwGetKey(win, GLFW.GLFW_KEY_S) == GLFW.GLFW_PRESS;
        boolean d = free && GLFW.glfwGetKey(win, GLFW.GLFW_KEY_D) == GLFW.GLFW_PRESS;
        boolean sp = free && GLFW.glfwGetKey(win, GLFW.GLFW_KEY_SPACE) == GLFW.GLFW_PRESS;
        boolean l = free && GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = free && GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (l && !wasL) CLICKS_L.addLast(System.currentTimeMillis());
        if (r && !wasR) CLICKS_R.addLast(System.currentTimeMillis());
        wasL = l;
        wasR = r;

        boolean showCps = m.on("cps");
        int bw = 58, bh = 74;
        float scale = (float) m.num("scale");
        int px = (int) ((ctx.getScaledWindowWidth() - bw * scale) * m.num("posX") / 100.0);
        int py = (int) ((ctx.getScaledWindowHeight() - bh * scale) * m.num("posY") / 100.0);
        LAST.put("keystrokes", new int[]{px, py, (int) (bw * scale), (int) (bh * scale)});

        int bgA = (int) (m.num("opacity") / 100.0 * 255), accent = m.get("color").rgb();
        Matrix3x2fStack st = ctx.getMatrices();
        st.pushMatrix();
        st.translate(px, py);
        st.scale(scale, scale);
        key(ctx, tr, 20, 0, 18, 18, "W", w, bgA, accent);
        key(ctx, tr, 0, 20, 18, 18, "A", a, bgA, accent);
        key(ctx, tr, 20, 20, 18, 18, "S", s, bgA, accent);
        key(ctx, tr, 40, 20, 18, 18, "D", d, bgA, accent);
        key(ctx, tr, 0, 40, 58, 14, "SPACE", sp, bgA, accent);
        key(ctx, tr, 0, 56, 28, 18, showCps ? "L " + cps(CLICKS_L) : "LMB", l, bgA, accent);
        key(ctx, tr, 30, 56, 28, 18, showCps ? "R " + cps(CLICKS_R) : "RMB", r, bgA, accent);
        st.popMatrix();
    }

    // ---------- Shield status ----------
    private static void renderShield(DrawContext ctx, MinecraftClient mc, Module m) {
        boolean has = mc.player.getMainHandStack().isOf(Items.SHIELD) || mc.player.getOffHandStack().isOf(Items.SHIELD);
        if (!has && m.on("hideNoShield")) return;

        String text;
        int rgb;
        if (!has) {
            text = "Shield: none";
            rgb = 0xAAAAAA;
        } else {
            float cd = mc.player.getItemCooldownManager().getCooldownProgress(new ItemStack(Items.SHIELD), 0.0f);
            if (cd > 0f) {
                text = "Shield: cooldown " + (int) (cd * 100) + "%";
                rgb = 0xFF5555;
            } else if (mc.player.isBlocking()) {
                text = "Shield: blocking";
                rgb = 0xFFE24A;
            } else {
                text = "Shield: ready";
                rgb = m.get("color").rgb();
            }
        }
        TextRenderer tr = mc.textRenderer;
        int w = tr.getWidth(text) + 12, h = 16;
        float scale = (float) m.num("scale");
        int px = (int) ((ctx.getScaledWindowWidth() - w * scale) * m.num("posX") / 100.0);
        int py = (int) ((ctx.getScaledWindowHeight() - h * scale) * m.num("posY") / 100.0);
        LAST.put("shieldstatus", new int[]{px, py, (int) (w * scale), (int) (h * scale)});

        Matrix3x2fStack st = ctx.getMatrices();
        st.pushMatrix();
        st.translate(px, py);
        st.scale(scale, scale);
        Gfx.rounded(ctx, 0, 0, w, h, 4, Gfx.argb((int) (m.num("opacity") / 100.0 * 255), 0x0B0B12), Gfx.argb(70, 0xFFFFFF));
        ctx.drawText(tr, text, 6, 4, Gfx.argb(255, rgb), false);
        st.popMatrix();
    }

    private Hud() {}
}
