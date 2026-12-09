package com.smailmod.visual;

import com.smailmod.core.ModuleManager;
import com.smailmod.core.Module;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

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

    /**
     * First-person held item tweaks (Low Shield, Item Scaling, Riptide + Shield Fix).
     * Returns true if a matrix push was made (caller must pop it afterwards).
     */
    public static boolean heldBegin(AbstractClientPlayerEntity player, Hand hand, ItemStack stack, MatrixStack m) {
        boolean empty = stack == null || stack.isEmpty();
        boolean shield = !empty && stack.isOf(Items.SHIELD);
        boolean hide = ModuleManager.RIPTIDEFIX.enabled && shield && player.isUsingRiptide();
        boolean low = ModuleManager.LOWSHIELD.enabled && shield;
        boolean scale = ModuleManager.ITEMSCALE.enabled && !empty && !stack.isOf(Items.FILLED_MAP);
        boolean custom = ModuleManager.HAND.enabled;
        if (!hide && !low && !scale && !custom) return false;

        m.push();
        if (hide) {
            // Riptide: the shield would cover the screen, so move it out of view.
            hit("riptidefix");
            m.translate(0.0, -3.0, 0.0);
            return true;
        }
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        double side = arm == Arm.RIGHT ? 1.0 : -1.0;
        if (custom) {
            Module h = ModuleManager.HAND;
            hit("customhand");
            m.translate(side * h.num("offX"), h.num("offY"), h.num("offZ"));
            scaleAbout(m, side, (float) h.num("scale"));
        }
        if (low) {
            hit("lowshield");
            m.translate(0.0, -ModuleManager.LOWSHIELD.num("drop"), 0.0);
        }
        if (scale) {
            hit("itemscale");
            scaleAbout(m, side, (float) ModuleManager.ITEMSCALE.num("scale"));
        }
        return true;
    }

    /** Scales around the point where vanilla places the held item/arm. */
    private static void scaleAbout(MatrixStack m, double side, float s) {
        if (s == 1.0f) return;
        double px = side * 0.56, py = -0.52, pz = -0.72;
        m.translate(px, py, pz);
        m.scale(s, s, s);
        m.translate(-px, -py, -pz);
    }

    // ---------- World Customizer ----------
    public static void tintFog(org.joml.Vector4f c) {
        Module m = ModuleManager.WORLDCUSTOM;
        if (!m.enabled || c == null) return;
        hit("worldcustomizer");
        float k = (float) (m.num("strength") / 100.0);
        int rgb = m.get("color").rgb();
        c.x = c.x * (1 - k) + ((rgb >> 16) & 255) / 255f * k;
        c.y = c.y * (1 - k) + ((rgb >> 8) & 255) / 255f * k;
        c.z = c.z * (1 - k) + (rgb & 255) / 255f * k;
    }

    // ---------- Zoom ----------
    private static float zoomCur = 1.0f;
    private static long zoomLast = System.nanoTime();

    /** Smoothed zoom multiplier (1 = no zoom). Called every frame by the FOV hook. */
    public static float zoomFactor() {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - zoomLast) / 1e9f);
        zoomLast = now;
        float target = ModuleManager.ZOOM.enabled ? (float) ModuleManager.ZOOM.num("factor") : 1.0f;
        zoomCur += (target - zoomCur) * Math.min(1f, dt * 12f);
        if (zoomCur > 1.001f) hit("zoom");
        return zoomCur;
    }

    // ---------- Hit Color ----------
    /** The 16x16 entity overlay texture (set by OverlayTextureMixin); rows 0-7 are the red "hurt" tint. */
    public static NativeImageBackedTexture overlayTexture;
    private static int lastHitKey = Integer.MIN_VALUE;

    public static void hitColorTick() {
        Module m = ModuleManager.HITCOLOR;
        int key = m.enabled ? ((int) m.get("color").value * 1000 + (int) m.num("opacity")) : -1;
        if (key == lastHitKey || overlayTexture == null) return;
        lastHitKey = key;
        NativeImage img = overlayTexture.getImage();
        if (img == null) return;
        int argb = -1291911168; // vanilla: semi-transparent red
        if (m.enabled) {
            int a = (int) (m.num("opacity") / 100.0 * 255);
            argb = (a << 24) | m.get("color").rgb();
            hit("hitcolor");
        }
        for (int y = 0; y < 8; y++)
            for (int x = 0; x < 16; x++) img.setColorArgb(x, y, argb);
        overlayTexture.upload();
    }

    // ---------- Fog ----------
    private static void far(FogData d) {
        float f = 1.0E6f;
        d.environmentalStart = f;
        d.environmentalEnd = f + 1000f;
        d.renderDistanceStart = f;
        d.renderDistanceEnd = f + 1000f;
        d.skyEnd = f + 1000f;
        d.cloudEnd = f + 1000f;
    }

    public static void fogTerrain(FogData d) {
        Module m = ModuleManager.FOG;
        if (!m.enabled) return;
        if (m.on("terrain")) {
            hit("fog-terrain");
            far(d);
            return;
        }
        float k = (float) m.num("distance");
        if (k != 1.0f) {
            hit("fog-distance");
            d.environmentalStart *= k;
            d.environmentalEnd *= k;
            d.renderDistanceStart *= k;
            d.renderDistanceEnd *= k;
            d.skyEnd *= k;
            d.cloudEnd *= k;
        }
    }

    public static void fogFluid(FogData d, String key) {
        Module m = ModuleManager.FOG;
        if (m.enabled && m.on(key)) {
            hit("fog-" + key);
            far(d);
        }
    }

    private Visuals() {}
}
