package com.macatmovie.livingwind.mixin;
import com.macatmovie.livingwind.flag.FlagItem;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class FlagUntieMixin {
    @Inject(method="useWithoutItem",at=@At("HEAD"),cancellable=true)
    private void livingwind$untie(Level level, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> result) {
        if (com.macatmovie.livingwind.kite.KiteItem.retrieveFence(player,InteractionHand.MAIN_HAND,hit.getBlockPos()).consumesAction()) {
            result.setReturnValue(InteractionResult.SUCCESS);
            return;
        }
        if (player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty() && FlagItem.untie(level,player,hit.getBlockPos()))
            result.setReturnValue(InteractionResult.SUCCESS);
    }
    @Inject(method="useItemOn",at=@At("HEAD"),cancellable=true)
    private void livingwind$shear(net.minecraft.world.item.ItemStack stack, Level level, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> result) {
        var action=com.macatmovie.livingwind.balloon.BalloonTypes.shear(player,level,hand,hit.getBlockPos());
        if (action.consumesAction()) result.setReturnValue(action);
    }
}
