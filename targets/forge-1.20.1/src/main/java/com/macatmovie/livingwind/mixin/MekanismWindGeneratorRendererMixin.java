package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ClientWindState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Scale only the partial-tick rotor increment, matching the tile's scaled tick angle. */
@Pseudo
@Mixin(targets = "mekanism.generators.client.render.RenderWindGenerator", remap = false)
public abstract class MekanismWindGeneratorRendererMixin {
    @ModifyVariable(method = "renderTranslated", at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false, require = 0)
    private float livingwind$scalePartialTick(float partialTick) {
        float factor = ClientWindState.mekanismWindFactor();
        return factor < 0 ? partialTick : partialTick * factor;
    }
}
