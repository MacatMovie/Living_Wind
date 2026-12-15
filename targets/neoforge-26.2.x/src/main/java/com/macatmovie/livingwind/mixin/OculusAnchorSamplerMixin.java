package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.shader.AnchorAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="net.coderbot.iris.gl.program.ProgramSamplers$Builder", remap=false)
public abstract class OculusAnchorSamplerMixin {
    @Inject(method="build()Lnet/coderbot/iris/gl/program/ProgramSamplers;", at=@At("HEAD"), require=0, remap=false)
    private void livingwind$anchorSampler(CallbackInfoReturnable<?> cir) {
        AnchorAtlas.bind(this);
    }
}
