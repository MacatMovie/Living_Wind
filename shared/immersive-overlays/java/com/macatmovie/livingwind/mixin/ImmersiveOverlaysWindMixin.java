package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.ImmersiveOverlaysWind;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "cc.cassian.immersiveoverlays.overlay.WindOverlay", remap = false)
public abstract class ImmersiveOverlaysWindMixin {
    @Shadow(remap = false) public static boolean showWind;
    @Unique private static boolean livingwind$originalVisibility;
    @Unique private static int livingwind$activeMask;

    @Inject(method = "renderGameOverlayEvent", at = @At("HEAD"), require = 0, remap = false)
    private static void livingwind$start(CallbackInfo ci) {
        livingwind$originalVisibility = showWind;
        livingwind$activeMask = ImmersiveOverlaysWind.activeMask();
        if (livingwind$activeMask != 0) showWind = true;
    }

    @Inject(method = "getWind", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private static void livingwind$reading(CallbackInfoReturnable<Object> cir) {
        if (livingwind$activeMask == 0) return;
        Object old = cir.getReturnValue();
        Object replacement = ImmersiveOverlaysWind.replacePair(old, livingwind$activeMask);
        if (replacement != old) cir.setReturnValue(replacement);
    }

    @Inject(method = "renderGameOverlayEvent", at = @At("RETURN"), require = 0, remap = false)
    private static void livingwind$end(CallbackInfo ci) {
        showWind = livingwind$originalVisibility;
        livingwind$activeMask = 0;
    }
}
