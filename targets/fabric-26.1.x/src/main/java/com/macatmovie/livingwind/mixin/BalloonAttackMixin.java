package com.macatmovie.livingwind.mixin;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Minecraft.class)
public abstract class BalloonAttackMixin {
    @org.spongepowered.asm.mixin.Shadow private int rightClickDelay;
    @Inject(method="startUseItem",at=@At("HEAD"),cancellable=true)
    private void livingwind$pickup(org.spongepowered.asm.mixin.injection.callback.CallbackInfo info) {
        if (com.macatmovie.livingwind.client.instrument.BalloonRenderer.interact(true)) {
            rightClickDelay = 4;
            info.cancel();
        }
    }
    @Inject(method="startAttack",at=@At("HEAD"),cancellable=true)
    private void livingwind$pop(CallbackInfoReturnable<Boolean> result) {
        if (com.macatmovie.livingwind.client.instrument.BalloonRenderer.interact(false)) result.setReturnValue(true);
    }
}
