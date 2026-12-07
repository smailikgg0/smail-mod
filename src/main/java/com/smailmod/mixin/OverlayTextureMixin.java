package com.smailmod.mixin;

import com.smailmod.visual.Visuals;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.texture.NativeImageBackedTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hit Color: remembers the 16x16 overlay texture so its red "hurt" rows can be recoloured. */
@Mixin(OverlayTexture.class)
public abstract class OverlayTextureMixin {
    @Shadow @Final private NativeImageBackedTexture texture;

    @Inject(method = "<init>()V", at = @At("RETURN"), require = 0)
    private void smail$grab(CallbackInfo ci) {
        Visuals.overlayTexture = this.texture;
    }
}
