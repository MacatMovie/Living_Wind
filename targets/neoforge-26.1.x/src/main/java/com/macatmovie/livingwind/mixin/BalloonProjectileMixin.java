package com.macatmovie.livingwind.mixin;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ServerLevel.class)
public abstract class BalloonProjectileMixin {
    @Inject(method="tickNonPassenger",at=@At("TAIL"))
    private void livingwind$projectile(Entity entity,CallbackInfo info) {
        if (entity instanceof Projectile p)
            com.macatmovie.livingwind.balloon.BalloonHits.traveled((ServerLevel)(Object)this,p,new Vec3(p.xo,p.yo,p.zo));
    }
}
