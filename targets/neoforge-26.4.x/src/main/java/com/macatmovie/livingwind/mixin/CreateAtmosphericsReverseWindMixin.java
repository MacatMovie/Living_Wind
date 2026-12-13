package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.compat.CreateAtmosphericsWindCompat;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Prevent the optional Atmospherics-to-LW bridge from feeding our own wind back into itself. */
@Pseudo
@Mixin(targets = "com.enzonic.aeronauticswinds.compat.LivingWindCompat", remap = false)
public abstract class CreateAtmosphericsReverseWindMixin {
    @Inject(method = "steer(Ljava/lang/Object;Lnet/minecraft/server/level/ServerLevel;)V",
        at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void livingwind$preventWindFeedback(Object data, ServerLevel level, CallbackInfo ci) {
        if (CreateAtmosphericsWindCompat.suppressReverseWind(level)) ci.cancel();
    }
}
