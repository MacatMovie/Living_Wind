package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.api.ClientWindApi;
import com.macatmovie.livingwind.wind.WindMath;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.ImJoshh.elytra_physics.ElytraPhysics", remap = false)
abstract class ElytraPhysicsWindMixin {
    @Inject(method = "applyMovementTransformation(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/LivingEntity;F)V",
        at = @At("RETURN"), require = 0)
    private static void livingwind$foldedWings(PoseStack pose, LivingEntity entity, float partial, CallbackInfo ci) {
        if (!(entity instanceof Player player) || player.isFallFlying() || player.isVisuallySwimming()
                || player.isUnderWater() || !ClientWindApi.hasWindState()
                || !ClientWindConfig.ELYTRA_PHYSICS.get()) return;
        float scale = ClientWindConfig.ELYTRA_PHYSICS_SCALE.get().floatValue();
        if (scale <= 0) return;
        float x, z;
        var viewer = Minecraft.getInstance().player;
        if (player == viewer) {
            x = ClientWindApi.localWindX();
            z = ClientWindApi.localWindZ();
        } else {
            if (viewer == null || viewer.distanceToSqr(player) > 4096) return;
            double px = player.getX(), py = player.getEyeY(), pz = player.getZ();
            float exposure = WindShelter.weatherExposureAt(px, py, pz);
            if (exposure <= 0) return;
            float speed = ClientWindApi.strengthAt(px, py, pz) * exposure;
            float angle = ClientWindApi.directionDegrees();
            x = WindMath.windX(speed, angle);
            z = WindMath.windZ(speed, angle);
        }
        if (x*x + z*z < 0.0001f) return;
        float yaw = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot) * 0.017453292f;
        float sin = Mth.sin(yaw), cos = Mth.cos(yaw);
        float time = (player.tickCount + partial) * 0.29f + player.getId() * 0.79f;
        float gain = scale * (1f + 0.16f * Mth.sin(time) + 0.08f * Mth.sin(time * 2.31f));
        float head = Mth.clamp((x*sin - z*cos) * gain, -0.5f, 2f);
        float side = Mth.clamp((x*cos + z*sin) * gain, -2f, 2f);
        pose.mulPose(new Quaternionf().rotationXYZ(-0.085f * head, 0.035f * side, 0.070f * side));
    }
}
