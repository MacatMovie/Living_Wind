package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.InteractiveFoliageWindCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** IF 2.2.1 / 26.3 expands modern terrain and Sodium includes itself. */
@Pseudo
@Mixin(targets = {
    "net.karto.mc2.mc2_interactivefoliage.gpu.TerrainFoliageShader",
    "net.karto.mc2.mc2_interactivefoliage.gpu.SodiumFoliageShader"
}, remap = false)
public abstract class InteractiveFoliageIncludeReaderMixin {
    @Inject(method = "read(Ljava/lang/String;)Ljava/lang/String;", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private static void livingwind$patchInclude(String path, CallbackInfoReturnable<String> ci) {
        if ("mc2_interactivefoliage:shaders/include/sway.glsl".equals(path)) {
            ci.setReturnValue(InteractiveFoliageWindCompat.patchSway(ci.getReturnValue()));
        }
    }
}
