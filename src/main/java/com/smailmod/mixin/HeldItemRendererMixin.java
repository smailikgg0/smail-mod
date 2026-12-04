package com.smailmod.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.smailmod.visual.Visuals;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Low Shield, Item Scaling and Riptide + Shield Fix all wrap the first-person item renderer.
 * If the method signature differs in a game version, the hook is simply skipped (defaultRequire = 0).
 */
@Mixin(targets = "net.minecraft.client.render.item.HeldItemRenderer")
public abstract class HeldItemRendererMixin {
    @WrapMethod(method = "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V")
    private void smail$held(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                            float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                            OrderedRenderCommandQueue queue, int light, Operation<Void> original) {
        boolean pushed = Visuals.heldBegin(player, hand, item, matrices);
        try {
            original.call(player, tickProgress, pitch, hand, swingProgress, item, equipProgress, matrices, queue, light);
        } finally {
            if (pushed) matrices.pop();
        }
    }
}
