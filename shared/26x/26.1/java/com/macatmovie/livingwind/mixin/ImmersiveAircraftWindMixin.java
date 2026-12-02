package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.compat.ImmersiveAircraftWindCompat;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The same unmapped Immersive Aircraft method exists on all eight supported targets. */
@Pseudo
@Mixin(targets = "immersive_aircraft.entity.AircraftEntity", remap = false)
public abstract class ImmersiveAircraftWindMixin {
    @Shadow(remap = false) public abstract Vector3f getWindEffect();
    @Shadow(remap = false) public abstract float getWindStrength();

    @Redirect(method = "updateVelocity()V", at = @At(value = "INVOKE",
        target = "Limmersive_aircraft/entity/AircraftEntity;getWindEffect()Lorg/joml/Vector3f;",
        remap = false), remap = false, require = 0)
    private Vector3f livingwind$directionalWind(@Coerce Object receiver) {
        var sample = ImmersiveAircraftWindCompat.sample((Entity) receiver);
        Vector3f original = getWindEffect();
        if (sample == null) return original;
        return ImmersiveAircraftWindCompat.apply((Entity) receiver, sample, original, getWindStrength());
    }
}
