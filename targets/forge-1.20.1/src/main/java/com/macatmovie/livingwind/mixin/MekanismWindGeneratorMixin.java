package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.compat.MekanismWindMath;
import com.macatmovie.livingwind.config.WindConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Scale the native production multiplier once per Mekanism refresh, not per energy insertion. */
@Pseudo
@Mixin(targets = "mekanism.generators.common.tile.TileEntityWindGenerator", remap = false)
public abstract class MekanismWindGeneratorMixin {
    @Shadow(remap = false) private double angle;
    @Unique private double livingwind$previousAngle;

    // FloatingLong is a Mekanism API type, not a Minecraft class. Resolve once,
    // without linking to a mod that may not be installed.
    @Unique private static java.lang.reflect.Method livingwind$multiply;
    @Unique private static boolean livingwind$unsupported;

    @Inject(method = "getMultiplier()Lmekanism/api/math/FloatingLong;", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void livingwind$scaleGeneration(CallbackInfoReturnable<Object> cir) {
        if (!WindConfig.MEKANISM_WIND_ENABLED.get()) return;
        if (((BlockEntity)(Object)this).getLevel() instanceof ServerLevel level) {
            // Mekanism already scales by height; use dimension wind to avoid a second altitude bonus.
            // A native zero (obstructed/submerged) remains zero after multiplication.
            double factor = MekanismWindMath.factor(WindApi.get(level).strength(), WindConfig.MEKANISM_WIND_INFLUENCE.get());
            if (livingwind$unsupported) return;
            Object nativeValue = cir.getReturnValue();
            if (nativeValue == null || factor == 1.0) return;
            try {
                if (livingwind$multiply == null) livingwind$multiply = nativeValue.getClass().getMethod("multiply", double.class);
                cir.setReturnValue(livingwind$multiply.invoke(nativeValue, factor));
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                livingwind$unsupported = true;
                org.slf4j.LoggerFactory.getLogger("LivingWind").warn("Mekanism wind generation hook could not scale FloatingLong; retaining native generation", e);
            }
        }
    }

    @Inject(method = "onUpdateClient()V", at = @At("HEAD"), remap = false, require = 0)
    private void livingwind$rememberAngle(CallbackInfo ci) {
        livingwind$previousAngle = angle;
    }

    @Inject(method = "onUpdateClient()V", at = @At("RETURN"), remap = false, require = 0)
    private void livingwind$scaleAngle(CallbackInfo ci) {
        float factor = ClientWindState.mekanismWindFactor();
        if (factor < 0) return;
        angle = (double)MekanismWindMath.scaledAngle(livingwind$previousAngle, angle, factor);
    }
}
