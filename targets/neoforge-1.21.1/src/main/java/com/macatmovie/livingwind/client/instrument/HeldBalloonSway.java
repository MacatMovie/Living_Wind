package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.client.ClientWindState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** First-person tilt about the grip. GUI and third-person display transforms stay authored by the model. */
public final class HeldBalloonSway implements IClientItemExtensions {
    private double last = Double.NaN, side, fore;
    @Override public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                                    float partialTick, float equip, float swing) {
        double now = InstrumentAnimationClock.now();
        double dt = InstrumentAnimationClock.delta(last, now);
        last = now;
        if (!Minecraft.getInstance().isPaused()) {
            double yaw = Math.toRadians(player.getViewYRot(partialTick));
            double dx = ClientWindState.localWindX() - 3 * (player.getX() - player.xo);
            double dz = ClientWindState.localWindZ() - 3 * (player.getZ() - player.zo);
            double k = -Math.expm1(-dt / 5);
            side += k * (Math.tanh(dx*Math.cos(yaw) + dz*Math.sin(yaw)) - side);
            fore += k * (Math.tanh(dz*Math.cos(yaw) - dx*Math.sin(yaw)) - fore);
        }
        float grip = arm == HumanoidArm.RIGHT ? .55F : -.55F;
        pose.translate(grip, -.5F, -.7F);
        pose.mulPose(Axis.ZP.rotationDegrees((float)(side * -17)));
        pose.mulPose(Axis.XP.rotationDegrees((float)(fore * -14)));
        pose.translate(-grip, .5F, .7F);
        return false;
    }
}
