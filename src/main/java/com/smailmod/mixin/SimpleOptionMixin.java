package com.smailmod.mixin;

import com.smailmod.core.Module;
import com.smailmod.core.ModuleManager;
import com.smailmod.visual.Visuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fullbright: overrides the gamma option value only while the module is enabled. */
@Mixin(SimpleOption.class)
public abstract class SimpleOptionMixin {
    @Inject(method = "getValue()Ljava/lang/Object;", at = @At("RETURN"), cancellable = true, require = 0)
    private void smail$gamma(CallbackInfoReturnable<Object> cir) {
        Module m = ModuleManager.FULLBRIGHT;
        if (!m.enabled || Visuals.savingOptions) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;
        if ((Object) this != mc.options.getGamma()) return;
        Object v = cir.getReturnValue();
        double base = v instanceof Double d ? d : 0.0;
        Visuals.hit("fullbright");
        cir.setReturnValue(Math.max(base, m.num("level")));
    }
}
