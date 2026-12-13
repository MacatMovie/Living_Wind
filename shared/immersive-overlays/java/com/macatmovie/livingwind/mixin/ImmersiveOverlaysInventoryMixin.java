package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.compat.ImmersiveOverlaysWind;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "cc.cassian.immersiveoverlays.overlay.OverlayHelpers", remap = false)
public abstract class ImmersiveOverlaysInventoryMixin {
    @Inject(method = "checkPlayerForOverlays", at = @At("HEAD"), require = 0, remap = false)
    private static void livingwind$start(CallbackInfo ci) { ImmersiveOverlaysWind.beginScan(false); }

    @Inject(method = "setOverlays", at = @At("HEAD"), require = 0, remap = false)
    private static void livingwind$all(boolean all, CallbackInfo ci) { ImmersiveOverlaysWind.beginScan(all); }

    @Inject(method = "isImportantItem", at = @At("HEAD"), require = 0, remap = false)
    private static void livingwind$item(ItemStack stack, CallbackInfo ci) { ImmersiveOverlaysWind.observeItem(stack); }

}
