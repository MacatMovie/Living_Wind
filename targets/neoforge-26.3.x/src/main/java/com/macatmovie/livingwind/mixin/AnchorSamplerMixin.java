package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.shader.AnchorBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="net.irisshaders.iris.samplers.ProgramSamplers", remap=false)
public abstract class AnchorSamplerMixin implements AnchorBridge.Hook {
    @Inject(method="finish()V", at=@At("HEAD"), require=0, remap=false)
    private void livingwind$anchorSampler(CallbackInfo cir) {
        AnchorBridge.bind(this);
    }
}
