package com.smailmod.gui;

import com.smailmod.core.ConfigManager;
import com.smailmod.core.Module;
import com.smailmod.core.ModuleManager;
import com.smailmod.core.Setting;
import com.smailmod.hud.Hud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Lets you drag every enabled HUD element with the mouse. Positions are saved on release. */
public class HudEditScreen extends Screen {
    private static final int ACCENT = 0xFFFFD23F;

    private record El(Module m, String key, String label, int dw, int dh, boolean attack) {}

    private final Screen parent;
    private final List<El> els = new ArrayList<>();
    private El dragging;
    private double grabX, grabY;

    public HudEditScreen(Screen parent) {
        super(Text.literal("Move HUD"));
        this.parent = parent;
        els.add(new El(ModuleManager.PULSE, "pulsebar", "Pulse Bar", 190, 20, false));
        els.add(new El(ModuleManager.INFO, "infohud", "FPS & Coordinates", 150, 22, false));
        els.add(new El(ModuleManager.ARMOR, "armorhud", "Armor HUD", 44, 72, false));
        els.add(new El(ModuleManager.EFFECTS, "effectshud", "Effects HUD", 90, 40, false));
        els.add(new El(ModuleManager.COOLDOWNS, "cooldownshud", "Cooldowns HUD", 66, 22, false));
        els.add(new El(ModuleManager.WATERMARK, "watermark", "Watermark", 110, 16, false));
        els.add(new El(ModuleManager.FUNCLIST, "functionlist", "Function List", 90, 60, false));
        els.add(new El(ModuleManager.KEYSTROKES, "keystrokes", "Keystrokes", 58, 74, false));
        els.add(new El(ModuleManager.SHIELD, "shieldstatus", "Shield Status", 90, 16, false));
        els.add(new El(ModuleManager.ATTACK, "attackindicator", "Attack Indicator", 30, 4, true));
    }

    @Override public boolean shouldPause() { return false; }

    /** Current bounds {x, y, w, h}: last drawn ones, or an estimate if the element is not visible right now. */
    private int[] bounds(El e) {
        int[] r = Hud.LAST.get(e.key());
        if (r != null) return r;
        float scale = (float) e.m().num("scale");
        int w = Math.max(8, (int) (e.dw() * scale)), h = Math.max(6, (int) (e.dh() * scale));
        if (e.attack()) {
            int cx = width / 2 + (int) e.m().num("offsetX");
            return new int[]{cx - w / 2, height / 2 + (int) e.m().num("offsetY"), w, h};
        }
        int px = (int) ((width - w) * e.m().num("posX") / 100.0);
        int py = (int) ((height - h) * e.m().num("posY") / 100.0);
        return new int[]{px, py, w, h};
    }

    private static void set(Setting s, double v) { s.value = Math.max(s.min, Math.min(s.max, v)); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x66000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        for (El e : els) {
            if (!e.m().enabled) continue;
            int[] r = bounds(e);
            int x = r[0], y = r[1], w = Math.max(r[2], 8), h = Math.max(r[3], 6);
            int c = e == dragging ? ACCENT : 0xAAFFD23F;
            ctx.fill(x, y, x + w, y + h, 0x30FFD23F);
            ctx.fill(x, y, x + w, y + 1, c);
            ctx.fill(x, y + h - 1, x + w, y + h, c);
            ctx.fill(x, y, x + 1, y + h, c);
            ctx.fill(x + w - 1, y, x + w, y + h, c);
            ctx.drawText(textRenderer, e.label(), x + 2, Math.max(2, y - 10), ACCENT, true);
        }
        String help = "Drag HUD elements with the mouse. ESC - back";
        ctx.drawText(textRenderer, help, (width - textRenderer.getWidth(help)) / 2, 6, ACCENT, true);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            for (int i = els.size() - 1; i >= 0; i--) {
                El e = els.get(i);
                if (!e.m().enabled) continue;
                int[] r = bounds(e);
                if (click.x() >= r[0] && click.x() <= r[0] + Math.max(r[2], 8)
                        && click.y() >= r[1] && click.y() <= r[1] + Math.max(r[3], 6)) {
                    dragging = e;
                    grabX = click.x() - r[0];
                    grabY = click.y() - r[1];
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging != null) {
            int[] r = bounds(dragging);
            double x = click.x() - grabX, y = click.y() - grabY;
            Module m = dragging.m();
            if (dragging.attack()) {
                double cx = x + Math.max(r[2], 8) / 2.0;
                set(m.get("offsetX"), cx - width / 2.0);
                set(m.get("offsetY"), y - height / 2.0);
            } else {
                double availW = width - r[2], availH = height - r[3];
                set(m.get("posX"), availW > 0 ? x * 100.0 / availW : 0);
                set(m.get("posY"), availH > 0 ? y * 100.0 / availH : 0);
            }
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging != null) {
            dragging = null;
            ConfigManager.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        ConfigManager.save();
        MinecraftClient.getInstance().setScreen(parent);
    }
}
