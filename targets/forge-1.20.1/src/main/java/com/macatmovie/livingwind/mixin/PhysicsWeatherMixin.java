package com.macatmovie.livingwind.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import com.macatmovie.livingwind.client.PhysicsWind;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.diebuddies.physics.wind.WeatherDomain", remap = false)
abstract class PhysicsWeatherMixin {
    @Inject(cancellable = true, method = "computeWindDirection(III)Lorg/joml/Vector3f;", at = @At("RETURN"), require = 0)
    private void livingwind$orient(int x, int y, int z, CallbackInfoReturnable<Vector3f> cir) {
        PhysicsWind.orient(cir.getReturnValue());
    }

    @Inject(cancellable = true, method = "getWindStrengthFast()F", at = @At("RETURN"), require = 0)
    private void livingwind$strength(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(PhysicsWind.strength(cir.getReturnValueF()));
    }
}
