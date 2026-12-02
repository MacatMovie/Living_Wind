package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.InteractiveFoliageShaderPatch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Preserve IF's own local-space wind on assembled Sable sublevels. */
@Pseudo
@Mixin(targets = "net.karto.mc2.mc2_interactivefoliage.gpu.SubLevelFoliageShader", remap = false)
public abstract class InteractiveFoliageSublevelShaderMixin {
    @Inject(method = "withSway(Ljava/lang/String;Z)Ljava/lang/String;", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private static void livingwind$preserveSublevel(String source, boolean shade, CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(InteractiveFoliageShaderPatch.preserveSublevel(cir.getReturnValue()));
    }
}
