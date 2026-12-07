package com.smailmod.visual;

import com.smailmod.core.Module;
import com.smailmod.core.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.concurrent.ThreadLocalRandom;

/** Cosmetic, client-side only particle effects: Jump Circles, Trails and World Particles. */
public final class Effects {
    private static final ParticleEffect[] STYLES = {
            ParticleTypes.END_ROD, ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.GLOW,
            ParticleTypes.ELECTRIC_SPARK, ParticleTypes.HAPPY_VILLAGER, ParticleTypes.CRIT, ParticleTypes.ENCHANTED_HIT
    };
    private static final ParticleEffect[] WORLD = {
            ParticleTypes.SNOWFLAKE, ParticleTypes.ASH, ParticleTypes.WHITE_ASH,
            ParticleTypes.CHERRY_LEAVES, ParticleTypes.END_ROD, ParticleTypes.GLOW
    };

    private static boolean wasOnGround = true;

    public static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null || mc.currentScreen != null) return;
        ClientPlayerEntity p = mc.player;
        boolean ground = p.isOnGround();

        if (ModuleManager.JUMP.enabled && wasOnGround && !ground && p.getVelocity().y > 0.1) jumpRing(mc, p);
        wasOnGround = ground;

        if (ModuleManager.TRAILS.enabled) trail(mc, p);
        if (ModuleManager.WORLDPART.enabled) ambient(mc, p);
    }

    private static void jumpRing(MinecraftClient mc, ClientPlayerEntity p) {
        Module m = ModuleManager.JUMP;
        Visuals.hit("jumpcircles");
        ParticleEffect e = STYLES[m.get("style").index() % STYLES.length];
        double r = m.num("radius");
        int n = (int) m.num("count");
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            double cos = Math.cos(a), sin = Math.sin(a);
            mc.world.addParticleClient(e, p.getX() + cos * r, p.getY() + 0.05, p.getZ() + sin * r,
                    cos * 0.04, 0.01, sin * 0.04);
        }
    }

    private static void trail(MinecraftClient mc, ClientPlayerEntity p) {
        var v = p.getVelocity();
        if (v.x * v.x + v.z * v.z < 0.0004) return;
        Module m = ModuleManager.TRAILS;
        Visuals.hit("trails");
        ParticleEffect e = STYLES[m.get("style").index() % STYLES.length];
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int n = (int) m.num("density");
        for (int i = 0; i < n; i++) {
            mc.world.addParticleClient(e,
                    p.getX() + rnd.nextDouble(-0.25, 0.25), p.getY() + 0.1 + rnd.nextDouble(0.0, 0.2),
                    p.getZ() + rnd.nextDouble(-0.25, 0.25), 0.0, 0.01, 0.0);
        }
    }

    private static void ambient(MinecraftClient mc, ClientPlayerEntity p) {
        Module m = ModuleManager.WORLDPART;
        Visuals.hit("worldparticles");
        ParticleEffect e = WORLD[m.get("style").index() % WORLD.length];
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        double r = m.num("radius");
        int n = (int) m.num("density");
        for (int i = 0; i < n; i++) {
            mc.world.addParticleClient(e,
                    p.getX() + rnd.nextDouble(-r, r), p.getY() + rnd.nextDouble(-1.0, 6.0),
                    p.getZ() + rnd.nextDouble(-r, r),
                    rnd.nextDouble(-0.01, 0.01), -0.02, rnd.nextDouble(-0.01, 0.01));
        }
    }

    private Effects() {}
}
