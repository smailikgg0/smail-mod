package com.smailmod.mixin;

import com.smailmod.visual.Visuals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marks the time while options.txt is written, so the Fullbright override never gets saved. */
@Mixin(targets = "net.minecraft.client.option.GameOptions")
public abstract class GameOptionsMixin {
    @Inject(method = "write()V", at = @At("HEAD"), require = 0)
    private void smail$writeHead(CallbackInfo ci) { Visuals.savingOptions = true; }

    @Inject(method = "write()V", at = @At("RETURN"), require = 0)
    private void smail$writeTail(CallbackInfo ci) { Visuals.savingOptions = false; }
}
