package com.smailmod.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.smailmod.visual.Visuals;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;

/** World Customizer: tints the sky/fog colour. getFogColor feeds both the clear colour and the fog shader. */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @WrapMethod(method = "getFogColor(Lnet/minecraft/client/render/Camera;FLnet/minecraft/client/world/ClientWorld;IF)Lorg/joml/Vector4f;")
    private Vector4f smail$fogColor(Camera camera, float tickProgress, ClientWorld world, int viewDistance,
                                    float skyDarkness, Operation<Vector4f> original) {
        Vector4f color = original.call(camera, tickProgress, world, viewDistance, skyDarkness);
        Visuals.tintFog(color);
        return color;
    }
}
