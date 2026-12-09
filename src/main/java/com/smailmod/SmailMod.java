package com.smailmod;

import com.smailmod.core.ConfigManager;
import com.smailmod.core.Module;
import com.smailmod.core.ModuleManager;
import com.smailmod.hud.Notifications;
import com.smailmod.visual.Effects;
import com.smailmod.visual.Visuals;
import com.smailmod.gui.SmailScreen;
import com.smailmod.hud.Hud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.util.ActionResult;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;

public class SmailMod implements ClientModInitializer {
    public static final String ID = "smailmod";
    private boolean wasDown;
    private boolean[] prevBind;

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        Hud.register();
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) Effects.hitSound();
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.getWindow() == null) return;
            int menuKey = (int) ModuleManager.MENU.get("key").value;
            boolean down = menuKey > 0 && GLFW.glfwGetKey(mc.getWindow().getHandle(), menuKey) == GLFW.GLFW_PRESS;
            if (SmailScreen.isListening() || SmailScreen.consumeSuppress()) {
                wasDown = down; // do not toggle the menu while rebinding its key
            } else {
                if (down && !wasDown) {
                    if (mc.currentScreen instanceof SmailScreen) mc.currentScreen.close();
                    else if (mc.currentScreen == null && mc.player != null) mc.setScreen(new SmailScreen());
                }
                wasDown = down;
            }

            // module hotkeys
            if (prevBind == null || prevBind.length != ModuleManager.ALL.size())
                prevBind = new boolean[ModuleManager.ALL.size()];
            if (mc.currentScreen == null && mc.player != null) {
                for (int i = 0; i < ModuleManager.ALL.size(); i++) {
                    Module bm = ModuleManager.ALL.get(i);
                    if (bm.bind <= 0) { prevBind[i] = false; continue; }
                    boolean pressed = GLFW.glfwGetKey(mc.getWindow().getHandle(), bm.bind) == GLFW.GLFW_PRESS;
                    if (bm == ModuleManager.ZOOM && bm.on("hold")) { // hold to zoom: active only while the key is down
                        bm.enabled = pressed;
                        prevBind[i] = pressed;
                        continue;
                    }
                    if (pressed && !prevBind[i]) {
                        bm.enabled = !bm.enabled;
                        Notifications.toggled(bm);
                    }
                    prevBind[i] = pressed;
                }
            }

            Visuals.hitColorTick();
            Effects.tick(mc);

            // Time Changer: client-side visual time of day (the server time is not touched)
            if (ModuleManager.TIME.enabled && mc.world != null) {
                Visuals.hit("timechanger");
                mc.world.setTime(mc.world.getTime(), (long) ModuleManager.TIME.num("time"), false);
            }
        });
    }
}
