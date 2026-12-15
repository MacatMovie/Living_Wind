package com.macatmovie.livingwind.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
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
    @WrapOperation(method = "update()V", at = @At(value = "INVOKE",
        target = "Lminecrafttransportsimulator/entities/instances/AEntityVehicleD_Moving;moveVehicle()V"),
        remap = false, require = 0)
    private void livingwind$move(@Coerce Object vehicle, Operation<Void> original) {
        if (livingwind$iv == null) livingwind$iv = new ImmersiveVehicleWind();
        livingwind$iv.begin(vehicle);
        try { original.call(vehicle); }
        finally { livingwind$iv.end(); }
    }
}
