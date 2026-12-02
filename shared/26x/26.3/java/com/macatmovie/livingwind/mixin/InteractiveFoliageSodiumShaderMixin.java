package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.InteractiveFoliageShaderPatch;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Repair only IF's adapted Sodium vertex source; never patch Sodium itself. */
@Pseudo
@Mixin(targets = "net.karto.mc2.mc2_interactivefoliage.gpu.SodiumFoliageShader", remap = false)
public abstract class InteractiveFoliageSodiumShaderMixin {
    @Unique
    private static final AtomicBoolean livingwind$reportedCameraRepair = new AtomicBoolean();

    @Inject(method = "vertex(Z)Ljava/lang/String;", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private static void livingwind$repairCameraOffset(boolean cutout, CallbackInfoReturnable<String> ci) {
        String original = ci.getReturnValue();
        String repaired = InteractiveFoliageShaderPatch.repairSodiumCameraOffset(original);
        if (repaired != original) {
            ci.setReturnValue(repaired);
            if (livingwind$reportedCameraRepair.compareAndSet(false, true)) {
                LoggerFactory.getLogger("Living Wind / Interactive Foliage")
                        .info("Interactive Foliage Sodium camera-offset shader workaround applied.");
            }
        }
    }
}
