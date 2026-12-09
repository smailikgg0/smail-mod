package com.smailmod.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.smailmod.core.ModuleManager;
import com.smailmod.hud.CrosshairRenderer;
import com.smailmod.visual.Visuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;

/**
 * No Pumpkin Blur: skips only the carved pumpkin overlay (not powder snow etc.).
 * Uses MixinExtras @WrapMethod instead of CallbackInfo.cancel(): in 1.21.11 the
 * CallbackInfo handed to the handler was null and crashed the game.
 */
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @WrapMethod(method = "renderOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/util/Identifier;F)V")
    private void smail$pumpkin(DrawContext context, Identifier texture, float opacity, Operation<Void> original) {
        if (ModuleManager.PUMPKIN.enabled && texture != null && texture.getPath().contains("pumpkinblur")) {
            Visuals.hit("nopumpkin");
            return;
        }
        original.call(context, texture, opacity);
    }

    /** Crosshair: replaces the vanilla crosshair (and its attack indicator) with a custom one. */
    @WrapMethod(method = "renderCrosshair(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V")
    private void smail$crosshair(DrawContext context, RenderTickCounter tickCounter, Operation<Void> original) {
        if (ModuleManager.CROSSHAIR.enabled) {
            Visuals.hit("crosshair");
            if (MinecraftClient.getInstance().currentScreen == null) CrosshairRenderer.draw(context);
            return;
        }
        original.call(context, tickCounter);
    }
}
