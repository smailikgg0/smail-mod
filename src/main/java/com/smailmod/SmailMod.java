package com.smailmod;

import com.smailmod.core.ConfigManager;
import com.smailmod.gui.SmailScreen;
import com.smailmod.hud.Hud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;

public class SmailMod implements ClientModInitializer {
    public static final String ID = "smailmod";
    private boolean wasDown;

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        Hud.register();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.getWindow() == null) return;
            boolean down = GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (down && !wasDown) {
                if (mc.currentScreen instanceof SmailScreen) mc.currentScreen.close();
                else if (mc.currentScreen == null && mc.player != null) mc.setScreen(new SmailScreen());
            }
            wasDown = down;
        });
    }
}
