package com.smailmod.mixin;

import com.smailmod.core.ModuleManager;
import com.smailmod.visual.Visuals;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.render.GameRenderer;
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
}
