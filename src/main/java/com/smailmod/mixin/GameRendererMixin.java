package com.smailmod.mixin;

import com.smailmod.core.ModuleManager;
import com.smailmod.visual.Visuals;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Night Vision Cleanup: suppresses the brightness boost of the night vision effect. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getNightVisionStrength(Lnet/minecraft/entity/LivingEntity;F)F",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void smail$nv(LivingEntity entity, float tickProgress, CallbackInfoReturnable<Float> cir) {
        if (!ModuleManager.NIGHTVISION.enabled) return;
        Visuals.hit("nvcleanup");
        cir.setReturnValue(0.0f);
    }

    /** Small Totem Pop: optionally hides the full-screen totem animation. */
    @WrapMethod(method = "showFloatingItem(Lnet/minecraft/item/ItemStack;)V")
    private void smail$floating(ItemStack stack, Operation<Void> original) {
        if (ModuleManager.TOTEM.enabled && !ModuleManager.TOTEM.on("animation")
                && stack != null && stack.isOf(Items.TOTEM_OF_UNDYING)) {
            Visuals.hit("totem-animation");
            return;
        }
        original.call(stack);
    }

    /** Aspect Ratio: rescales the horizontal part of the world projection matrix. */
    @WrapMethod(method = "getBasicProjectionMatrix(F)Lorg/joml/Matrix4f;")
    private Matrix4f smail$aspect(float fov, Operation<Matrix4f> original) {
        Matrix4f m = original.call(fov);
        if (ModuleManager.ASPECT.enabled) {
            var w = MinecraftClient.getInstance().getWindow();
            float real = (float) w.getFramebufferWidth() / (float) Math.max(1, w.getFramebufferHeight());
            float wanted = (float) ModuleManager.ASPECT.num("ratio");
            if (wanted > 0.01f) {
                Visuals.hit("aspect");
                m.m00(m.m00() * real / wanted);
            }
        }
        return m;
    }

    /** Render Tweaks: no camera tilt when taking damage. */
    @WrapMethod(method = "tiltViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V")
    private void smail$hurtTilt(MatrixStack matrices, float tickProgress, Operation<Void> original) {
        if (ModuleManager.TWEAKS.enabled && ModuleManager.TWEAKS.on("noHurtTilt")) {
            Visuals.hit("no-hurt-tilt");
            return;
        }
        original.call(matrices, tickProgress);
    }

    /** Render Tweaks: no view bobbing while walking. */
    @WrapMethod(method = "bobView(Lnet/minecraft/client/util/math/MatrixStack;F)V")
    private void smail$bob(MatrixStack matrices, float tickProgress, Operation<Void> original) {
        if (ModuleManager.TWEAKS.enabled && ModuleManager.TWEAKS.on("noBob")) {
            Visuals.hit("no-bob");
            return;
        }
        original.call(matrices, tickProgress);
    }

    /** Zoom: divides the field of view by the (smoothed) zoom factor. */
    @WrapMethod(method = "getFov(Lnet/minecraft/client/render/Camera;FZ)F")
    private float smail$fov(Camera camera, float tickProgress, boolean changingFov, Operation<Float> original) {
        float fov = original.call(camera, tickProgress, changingFov);
        float z = Visuals.zoomFactor();
        return z > 1.001f ? fov / z : fov;
    }
}
