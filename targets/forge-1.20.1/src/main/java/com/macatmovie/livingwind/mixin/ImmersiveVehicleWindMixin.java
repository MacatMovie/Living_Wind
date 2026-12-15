package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.compat.ImmersiveVehicleWind;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "minecrafttransportsimulator.entities.instances.AEntityVehicleD_Moving", remap = false)
abstract class ImmersiveVehicleWindMixin {
    @Unique private ImmersiveVehicleWind livingwind$iv;
    @org.spongepowered.asm.mixin.Shadow(remap = false)
    private void moveVehicle() { throw new AssertionError(); }
    @org.spongepowered.asm.mixin.injection.Redirect(method = "update()V", at = @At(value = "INVOKE",
        target = "Lminecrafttransportsimulator/entities/instances/AEntityVehicleD_Moving;moveVehicle()V"),
        remap = false, require = 0)
    private void livingwind$move(@Coerce Object vehicle) {
        if (livingwind$iv == null) livingwind$iv = new ImmersiveVehicleWind();
        livingwind$iv.begin(vehicle);
        try { moveVehicle(); }
        finally { livingwind$iv.end(); }
    }
}
