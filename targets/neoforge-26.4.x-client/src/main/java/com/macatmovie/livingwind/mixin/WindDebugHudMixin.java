package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.WindDebugHud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class WindDebugHudMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("TAIL"))
    private void livingwind$renderDebugHud(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        WindDebugHud.render(graphics);
    }
}
