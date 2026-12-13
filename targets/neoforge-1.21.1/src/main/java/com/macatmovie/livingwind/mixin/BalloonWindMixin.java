package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.balloon.MobBalloons;
import com.macatmovie.livingwind.wind.EntityWindFilter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityWindFilter.class, remap = false)
public abstract class BalloonWindMixin {
    @Inject(method = "multiplier(Lnet/minecraft/world/entity/Entity;)D", at = @At("RETURN"), cancellable = true)
    private static void livingwind$balloonWind(Entity e, CallbackInfoReturnable<Double> result) {
        if (e instanceof Mob mob && !mob.level().isClientSide && result.getReturnValueD() > 0)
            result.setReturnValue(result.getReturnValueD() * (1 + Math.min(2, MobBalloons.liftRatio(mob))));
    }
}
