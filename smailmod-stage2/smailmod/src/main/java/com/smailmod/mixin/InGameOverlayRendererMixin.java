package com.smailmod.mixin;

import com.smailmod.visual.Visuals;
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
}
