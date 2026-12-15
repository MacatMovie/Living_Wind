package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.shader.AnchorAtlas;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class AnchorUpdatesMixin {
    @Inject(method="setBlocksDirty", at=@At("HEAD"), require=0)
    private void livingwind$changed(BlockPos pos, BlockState before, BlockState after, CallbackInfo ci) {
        if (before.getBlock()!=after.getBlock()) AnchorAtlas.changed(pos);
    }
}
