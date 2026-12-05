package com.smailmod.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smailmod.core.ModuleManager;
import com.smailmod.visual.Visuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Low Fire. The exact signature of renderFireOverlay differs between game versions,
 * so two candidate signatures are listed; the ones that do not exist are skipped (require = 0).
 */
@Mixin(targets = "net.minecraft.client.gui.hud.InGameOverlayRenderer")
public abstract class InGameOverlayRendererMixin {
    private static final String A = "renderFireOverlay(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V";
    private static final String B = "renderFireOverlay(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/texture/Sprite;)V";

    @Inject(method = A, at = @At("HEAD"), require = 0)
    private static void smail$fireHeadA(MatrixStack m, VertexConsumerProvider v, CallbackInfo ci) { Visuals.fireBegin(m); }

    @Inject(method = A, at = @At("RETURN"), require = 0)
    private static void smail$fireTailA(MatrixStack m, VertexConsumerProvider v, CallbackInfo ci) { Visuals.fireEnd(m); }

    @Inject(method = B, at = @At("HEAD"), require = 0)
    private static void smail$fireHeadB(MatrixStack m, VertexConsumerProvider v, Sprite s, CallbackInfo ci) { Visuals.fireBegin(m); }

    @Inject(method = B, at = @At("RETURN"), require = 0)
    private static void smail$fireTailB(MatrixStack m, VertexConsumerProvider v, Sprite s, CallbackInfo ci) { Visuals.fireEnd(m); }

    /** Small Totem Pop: scales the floating totem (the game scales it by 0.8 inside renderFloatingItem). */
    @WrapOperation(method = "renderFloatingItem(Lnet/minecraft/client/util/math/MatrixStack;FLnet/minecraft/client/render/command/OrderedRenderCommandQueue;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"))
    private void smail$totemScale(MatrixStack matrices, float x, float y, float z, Operation<Void> original) {
        if (ModuleManager.TOTEM.enabled) {
            float k = (float) (ModuleManager.TOTEM.num("size") / 100.0);
            Visuals.hit("totem-size");
            original.call(matrices, x * k, y * k, z * k);
        } else {
            original.call(matrices, x, y, z);
        }
    }

    /** Fog Controls: optionally removes the blue underwater screen overlay. */
    @WrapMethod(method = "renderUnderwaterOverlay(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V")
    private static void smail$underwater(MinecraftClient client, MatrixStack matrices, VertexConsumerProvider consumers, Operation<Void> original) {
        if (ModuleManager.FOG.enabled && ModuleManager.FOG.on("overlay")) {
            Visuals.hit("fog-overlay");
            return;
        }
        original.call(client, matrices, consumers);
    }
}
