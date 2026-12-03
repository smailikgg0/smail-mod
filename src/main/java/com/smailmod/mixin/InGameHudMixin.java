package com.smailmod.mixin;

import com.smailmod.core.ModuleManager;
import com.smailmod.visual.Visuals;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No Pumpkin Blur: skips only the carved pumpkin overlay (not powder snow etc.). */
@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "renderOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/util/Identifier;F)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void smail$pumpkin(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
        if (!ModuleManager.PUMPKIN.enabled) return;
        if (texture != null && texture.getPath().contains("pumpkinblur")) {
            Visuals.hit("nopumpkin");
            ci.cancel();
        }
    }
}
