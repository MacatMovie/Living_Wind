package com.macatmovie.livingwind.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.macatmovie.livingwind.client.PhysicsWind;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.diebuddies.physics.wind.WeatherDomain", remap = false)
abstract class PhysicsWeatherMixin {
    @ModifyReturnValue(method = "computeWindDirection(III)Lorg/joml/Vector3f;", at = @At("RETURN"), require = 0)
    private Vector3f livingwind$orient(Vector3f nativeWind) {
        return PhysicsWind.orient(nativeWind);
    }

    @ModifyReturnValue(method = "getWindStrengthFast()F", at = @At("RETURN"), require = 0)
    private float livingwind$strength(float nativeForce) {
        return PhysicsWind.strength(nativeForce);
    }
}
