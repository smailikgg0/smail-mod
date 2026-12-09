package com.smailmod.gui;

import com.smailmod.core.*;
import com.smailmod.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.List;

public class SmailScreen extends Screen {
    private static Category cat = Category.HUD;
    private static Module sel;
    private static final int W = 380, H = 230;
    private static final int ACCENT = 0xFFFFD23F; // yellow
    private static Setting listening;
    private static Module bindingFor;
    private static int modPage;
    private static boolean suppress;
    private int left, top;

    public static boolean isListening() { return listening != null || bindingFor != null; }
    public static boolean consumeSuppress() { boolean s = suppress; suppress = false; return s; }

    public SmailScreen() { super(Text.literal("Smail Mod Pro")); }

    @Override public boolean shouldPause() { return false; }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;

        int y = top + 26;
        for (Category c : Category.values()) {
            addDrawableChild(ButtonWidget.builder(Text.literal((c == cat ? "> " : "") + c.label), b -> {
                cat = c; sel = null; modPage = 0; rebuild();
            }).dimensions(left + 6, y, 68, 16).build());
            y += 18;
        }

        y = top + 26;
        List<Module> mods = ModuleManager.inCategory(cat);
        int per = mods.size() > 10 ? 9 : 10;
        int pages = Math.max(1, (mods.size() + per - 1) / per);
        if (modPage >= pages) modPage = 0;
        for (int i = modPage * per; i < Math.min(mods.size(), (modPage + 1) * per); i++) {
            Module m = mods.get(i);
            addDrawableChild(ButtonWidget.builder(Text.literal((m.enabled ? "[+] " : "[-] ") + m.name), b -> {
                sel = m; rebuild();
            }).dimensions(left + 80, y, 88, 16).build());
            y += 18;
        }
        if (pages > 1) {
            final int pg = pages;
            addDrawableChild(ButtonWidget.builder(Text.literal("Page " + (modPage + 1) + "/" + pages + " >"), b -> {
                modPage = (modPage + 1) % pg; rebuild();
            }).dimensions(left + 80, top + 26 + per * 18, 88, 16).build());
        }

        if (sel != null && sel.category == cat) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Enabled: " + (sel.enabled ? "ON" : "OFF")), b -> {
                sel.enabled = !sel.enabled; rebuild();
            }).dimensions(left + 174, top + 26, 124, 16).build());
            final Module target = sel;
            addDrawableChild(ButtonWidget.builder(Text.literal(bindingFor == target ? "Press key..."
                    : "Bind: " + (target.bind > 0 ? Setting.keyName(target.bind) : "None")), b -> {
                bindingFor = target;
                rebuild();
            }).dimensions(left + 302, top + 26, 70, 16).build());
            int i = 0;
            for (Setting s : sel.settings) {
                int col = i / 6, row = i % 6;
                int x = left + 174 + col * 100, yy = top + 44 + row * 18;
                if (s.type == Setting.Type.NUMBER) {
                    addDrawableChild(new NumSlider(x, yy, 98, s));
                } else if (s.type == Setting.Type.KEY) {
                    addDrawableChild(ButtonWidget.builder(Text.literal(listening == s
                            ? s.label + ": press a key..." : s.label + ": " + s.display()), b -> {
                        listening = s;
                        rebuild();
                    }).dimensions(x, yy, 98, 16).build());
                } else {
                    addDrawableChild(ButtonWidget.builder(Text.literal(s.label + ": " + s.display()), b -> {
                        if (s.type == Setting.Type.BOOL) s.toggle(); else s.next();
                        b.setMessage(Text.literal(s.label + ": " + s.display()));
                    }).dimensions(x, yy, 98, 16).build());
                }
                i++;
            }
        }

        int by = top + H - 22;
        addDrawableChild(ButtonWidget.builder(Text.literal("Profile: " + ConfigManager.active), b -> {
            ConfigManager.nextProfile(); rebuild();
        }).dimensions(left + 6, by, 120, 16).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("New"), b -> {
            ConfigManager.createProfile(); rebuild();
        }).dimensions(left + 130, by, 40, 16).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> {
            ConfigManager.resetCurrent(); rebuild();
        }).dimensions(left + 174, by, 50, 16).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Move HUD"), b ->
                MinecraftClient.getInstance().setScreen(new HudEditScreen(this))
        ).dimensions(left + 228, by, 70, 16).build());
    }

    private void rebuild() { clearChildren(); init(); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        super.renderBackground(ctx, mx, my, delta);
        ctx.fill(left, top, left + W, top + H, 0xE0101018);
        // yellow frame
        ctx.fill(left, top, left + W, top + 1, ACCENT);
        ctx.fill(left, top + H - 1, left + W, top + H, ACCENT);
        ctx.fill(left, top, left + 1, top + H, ACCENT);
        ctx.fill(left + W - 1, top, left + W, top + H, ACCENT);
        ctx.fill(left + 6, top + 21, left + W - 6, top + 22, 0x80FFD23F);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawText(textRenderer, "Smail Mod Pro", left + 8, top + 9, ACCENT, true);
        if (ModuleManager.inCategory(cat).isEmpty())
            ctx.drawText(textRenderer, "Coming in next stages", left + 82, top + 30, 0xFFAAAAAA, false);
        else if (sel == null || sel.category != cat)
            ctx.drawText(textRenderer, "Select a module", left + 176, top + 30, 0xFFAAAAAA, false);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (bindingFor != null) {
            int k = input.key();
            if (k == 261 || k == 259) bindingFor.bind = 0;   // Delete / Backspace clears the bind
            else if (k != 256) bindingFor.bind = k;           // ESC cancels
            bindingFor = null;
            suppress = true;
            ConfigManager.save();
            rebuild();
            return true;
        }
        if (listening != null) {
            if (input.key() != 256) { // ESC cancels
                listening.value = input.key();
                ConfigManager.save();
            }
            listening = null;
            suppress = true;
            rebuild();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        listening = null;
        bindingFor = null;
        ConfigManager.save();
        super.close();
    }

    private static class NumSlider extends SliderWidget {
        private final Setting s;
        NumSlider(int x, int y, int w, Setting s) {
            super(x, y, w, 16, Text.empty(), (s.value - s.min) / (s.max - s.min));
            this.s = s;
            updateMessage();
        }
        @Override protected void updateMessage() {
            if (s != null) setMessage(Text.literal(s.label + ": " + s.display()));
        }
        @Override protected void applyValue() { s.setValue(s.min + value * (s.max - s.min)); }
    }
}
