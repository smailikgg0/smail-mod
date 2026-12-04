package com.smailmod.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.smailmod.core.Module;
import com.smailmod.core.ModuleManager;
import com.smailmod.visual.Visuals;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;

/** Small Totem Pop: shortens (or removes) the totem particle emitter, which reduces the particle count. */
@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @WrapMethod(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V")
    private void smail$emitter(Entity entity, ParticleEffect effect, int maxAge, Operation<Void> original) {
        Module m = ModuleManager.TOTEM;
        if (m.enabled && effect.getType() == ParticleTypes.TOTEM_OF_UNDYING) {
            double factor = m.num("particles") / 100.0;
            Visuals.hit("totem-particles");
            if (factor <= 0.0) return;
            maxAge = Math.max(1, (int) Math.round(maxAge * factor));
        }
        original.call(entity, effect, maxAge);
    }
}
