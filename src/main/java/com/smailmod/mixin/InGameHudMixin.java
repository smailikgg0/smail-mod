package com.smailmod.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.smailmod.core.ModuleManager;
import com.smailmod.visual.Visuals;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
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
}
