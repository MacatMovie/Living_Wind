package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.compat.MekanismWindMath;
import com.macatmovie.livingwind.config.WindConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Scale the native production multiplier once per Mekanism refresh, not per energy insertion. */
@Pseudo
@Mixin(targets = "mekanism.generators.common.tile.TileEntityWindGenerator", remap = false)
public abstract class MekanismWindGeneratorMixin {
    @Inject(method = "getMultiplier()D", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void livingwind$scaleGeneration(CallbackInfoReturnable<Double> cir) {
        if (!WindConfig.MEKANISM_WIND_ENABLED.get()) return;
        if (((BlockEntity)(Object)this).getLevel() instanceof ServerLevel level) {
            // Mekanism already scales by height; use dimension wind to avoid a second altitude bonus.
            // A native zero (obstructed/submerged) remains zero after multiplication.
            double factor = MekanismWindMath.factor(WindApi.get(level).strength(), WindConfig.MEKANISM_WIND_INFLUENCE.get());
            double nativeValue = cir.getReturnValue();
            if (Double.isFinite(nativeValue) && nativeValue >= 0) cir.setReturnValue(nativeValue * factor);
        }
    }

    // This native method is used by both the client tick and partial-tick renderer.
    @Inject(method = "getHeightSpeedRatio()F", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void livingwind$scaleRotorSpeed(CallbackInfoReturnable<Float> cir) {
        var level = ((BlockEntity)(Object)this).getLevel();
        float factor = ClientWindState.mekanismWindFactor();
        if (level != null && level.isClientSide && factor >= 0) {
            cir.setReturnValue(cir.getReturnValue() * factor);
        }
    }
}
