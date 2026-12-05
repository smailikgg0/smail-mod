package com.smailmod.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.smailmod.core.ModuleManager;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.injection.At;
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

    /**
     * Boat Map Visibility: while paddling a boat the game lowers both hands (player.isRiding()),
     * which hides a held map. With this module on, the hands are not lowered while a map is held.
     */
    @WrapOperation(method = "updateHeldItems()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isRiding()Z"))
    private boolean smail$riding(ClientPlayerEntity player, Operation<Boolean> original) {
        boolean riding = original.call(player);
        if (riding && ModuleManager.BOATMAP.enabled
                && (player.getMainHandStack().isOf(Items.FILLED_MAP) || player.getOffHandStack().isOf(Items.FILLED_MAP))) {
            Visuals.hit("boatmap");
            return false;
        }
        return riding;
    }
}
