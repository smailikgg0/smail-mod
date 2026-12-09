package com.smailmod.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.smailmod.core.ModuleManager;
import com.smailmod.visual.Visuals;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;

/** Third Person: changes how far the camera is placed behind the player (vanilla distance is 4). */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @WrapMethod(method = "clipToSpace(F)F")
    private float smail$distance(float distance, Operation<Float> original) {
        if (ModuleManager.THIRDPERSON.enabled) {
            Visuals.hit("thirdperson");
            return original.call((float) (distance * ModuleManager.THIRDPERSON.num("distance") / 4.0));
        }
        return original.call(distance);
    }
}
