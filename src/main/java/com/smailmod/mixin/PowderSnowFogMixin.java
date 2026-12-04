package com.smailmod.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.smailmod.visual.Visuals;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.PowderSnowFogModifier;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;

/** Fog Controls hook for PowderSnowFogModifier (runs after vanilla set the fog distances). */
@Mixin(PowderSnowFogModifier.class)
public abstract class PowderSnowFogMixin {
    @WrapMethod(method = "applyStartEndModifier(Lnet/minecraft/client/render/fog/FogData;Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/world/ClientWorld;FLnet/minecraft/client/render/RenderTickCounter;)V")
    private void smail$fog(FogData data, Camera camera, ClientWorld world, float f, RenderTickCounter tick, Operation<Void> original) {
        original.call(data, camera, world, f, tick);
        Visuals.fogFluid(data, "snow");
    }
}
