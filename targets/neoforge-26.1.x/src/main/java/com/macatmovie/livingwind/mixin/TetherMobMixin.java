package com.macatmovie.livingwind.mixin;
import net.minecraft.world.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Mob.class)
public abstract class TetherMobMixin {
    @Inject(method="interact",at=@At("HEAD"),cancellable=true)
    private void livingwind$tether(Player player,InteractionHand hand,net.minecraft.world.phys.Vec3 hit,CallbackInfoReturnable<InteractionResult> result) {
        var action=com.macatmovie.livingwind.kite.KiteItem.interact(player,hand,(Mob)(Object)this);
        if (action.consumesAction()) result.setReturnValue(action);
    }
}
