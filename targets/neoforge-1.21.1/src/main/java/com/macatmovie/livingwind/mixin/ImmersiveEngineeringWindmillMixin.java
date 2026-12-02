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

/** Scale IE's native actual turn speed, shared by dynamo output and the rotor animation. */
@Pseudo
@Mixin(targets = "blusunrize.immersiveengineering.common.blocks.wooden.WindmillBlockEntity", remap = false)
public abstract class ImmersiveEngineeringWindmillMixin {
    @Inject(method = "getActualTurnSpeed()D", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void livingwind$scaleWindmill(CallbackInfoReturnable<Double> cir) {
        double nativeSpeed = cir.getReturnValue();
        if (nativeSpeed == 0.0 || !Double.isFinite(nativeSpeed)) return;
        var level = ((BlockEntity)(Object)this).getLevel();
        if (level instanceof ServerLevel server) {
            if (!WindConfig.IE_WINDMILL_WIND_ENABLED.get()) return;
            // Native biome, weather, sail count and obstruction factors remain intact.
            cir.setReturnValue(nativeSpeed * MekanismWindMath.factor(WindApi.get(server).strength(), WindConfig.IE_WINDMILL_WIND_INFLUENCE.get()));
        } else if (level != null && level.isClientSide) {
            float factor = ClientWindState.ieWindmillFactor();
            if (factor >= 0.0f) cir.setReturnValue(nativeSpeed * factor);
        }
    }
}
