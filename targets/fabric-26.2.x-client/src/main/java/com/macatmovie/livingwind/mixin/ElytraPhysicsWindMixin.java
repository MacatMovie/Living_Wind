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
    @Inject(method = "applyElytraTransformation(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
        at = @At("RETURN"), require = 0)
    private static void livingwind$foldedWings(PoseStack pose,
            net.minecraft.client.renderer.entity.state.AvatarRenderState state, CallbackInfo ci) {
        if (state.isFallFlying || state.isVisuallySwimming || !ClientWindApi.hasWindState()
                || !ClientWindConfig.ELYTRA_PHYSICS.get()) return;
        float scale = ClientWindConfig.ELYTRA_PHYSICS_SCALE.get().floatValue();
        var viewer = Minecraft.getInstance().player;
        if (viewer == null || scale <= 0 || viewer.distanceToSqr(state.x,state.y,state.z)>4096) return;
        float exposure = WindShelter.weatherExposureAt(state.x,state.y+1.5,state.z);
        if (exposure <= 0) return;
        float speed = ClientWindApi.strengthAt(state.x,state.y+1.5,state.z)*exposure;
        if (speed < 0.01f) return;
        float angle = ClientWindApi.directionDegrees();
        float x = WindMath.windX(speed,angle), z = WindMath.windZ(speed,angle);
        float yaw = state.bodyRot * 0.017453292f;
        float sin = Mth.sin(yaw), cos = Mth.cos(yaw);
        float time = (float)((System.nanoTime() % 628318530718L)*1e-9);
        float gain = scale * (1f + 0.16f * Mth.sin(time*5.8f) + 0.08f * Mth.sin(time*13.4f));
        float head = Mth.clamp((x*sin - z*cos) * gain, -0.5f, 2f);
        float side = Mth.clamp((x*cos + z*sin) * gain, -2f, 2f);
        pose.mulPose(new Quaternionf().rotationXYZ(-0.085f * head, 0.035f * side, 0.070f * side));
    }
}
