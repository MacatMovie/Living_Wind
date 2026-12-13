package com.macatmovie.livingwind.client.windmill;

import com.macatmovie.livingwind.block.entity.WindmillBlockEntity;
import com.macatmovie.livingwind.compat.InstrumentSpatialContext;
import com.macatmovie.livingwind.client.instrument.InstrumentAnimationClock;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.util.Mth;

/** Client-only two-axis animation. Uses already-synchronized wind and the existing shelter cache. */
public final class WindmillMotion {
    private WindmillMotion() {}

    public static void update(WindmillBlockEntity mill, float partialTick) {
        double tick = InstrumentAnimationClock.now();
        double previous = mill.getLastRenderTick();
        mill.setLastRenderTick(tick);
        if (!ClientWindState.hasServerState() || net.minecraft.client.Minecraft.getInstance().isPaused()) return;

        var frame = InstrumentSpatialContext.at(mill.getLevel(), mill.getBlockPos(), partialTick);
        // Counter-rotate the directional head with the parent craft, rather than
        // waiting for its wind spring to catch up to a turning airship.
        if (frame.moving()) {
            float reference = frame.localBearing(0.0f);
            if (mill.hasSubLevelReference()) {
                float turn = WindMath.shortestDeltaDegrees(mill.getLastSubLevelReference(), reference);
                mill.setYaw(WindMath.normalizeDegrees(mill.getYaw() - turn));
            }
            mill.recordSubLevelReference(reference);
        } else {
            mill.clearSubLevelReference();
        }

        float exposure = frame.moving() ? WindShelter.exposureAt(frame.worldPosition())
                                        : WindShelter.exposureForStaticAnimation(frame.worldPosition());
        var windPos = frame.worldPosition();
        float strength = Math.clamp(ClientWindState.strengthAt(windPos.getX(), windPos.getY(), windPos.getZ())
            * exposure, 0.0f, 2.0f);
        // The rotor is on the -X side of the unrotated model, opposite its tail.
        // Aim the rotor INTO the incoming wind (180 degrees from the air's travel
        // direction), leaving the tail downwind like a traditional farm windpump.
        // Do not change WindVaneMotion: weather vanes have their own model orientation.
        float targetYaw = WindMath.normalizeDegrees(270.0f - frame.localBearing(ClientWindState.directionDegrees())
            + (com.macatmovie.livingwind.config.ClientWindConfig.WINDMILL_POINTS_DOWNWIND.get() ? 180.0f : 0.0f));
        long seed = mill.getBlockPos().asLong();
        double phase = ((seed ^ (seed >>> 17)) & 1023L) * (Math.PI * 2.0 / 1024);
        if (strength > 0.025f) {
            float sway = (0.4f + 1.8f * strength / 2f) * (float)(
                .75 * Math.sin(tick * .028 + phase) + .25 * Math.sin(tick * .011 + phase * 1.5));
            targetYaw = WindMath.normalizeDegrees(targetYaw + sway);
        }
        if (!mill.isInitialized()) {
            mill.setInitialized(true);
            mill.setYaw(targetYaw);
            mill.setYawVelocity(0);
            return;
        }
        if (InstrumentAnimationClock.discontinuity(previous, tick)) mill.setYawVelocity(0f);
        float dt = InstrumentAnimationClock.delta(previous, tick);
        if (dt <= 0.0f) return;

        // Damped spring for the directional head; no snap, with gentle inertial overshoot.
        if (strength > 0.025f) {
            float omega = 0.095f + 0.047f * strength / 2.0f;
            float delta = WindMath.shortestDeltaDegrees(mill.getYaw(), targetYaw);
            float velocity = mill.getYawVelocity();
            velocity = Math.clamp(velocity + (omega * omega * delta - 1.8f * omega * velocity) * dt, -6f, 6f);
            mill.setYawVelocity(velocity);
            mill.setYaw(WindMath.normalizeDegrees(mill.getYaw() + velocity * dt));
        } else {
            mill.setYawVelocity(0);
        }

        // Rotor target RPM grows continuously with wind strength, and coasts to a stop in calm.
        // Conversion: 1 RPM = 0.3 degrees per Minecraft tick (20 ticks/sec).
        float rpm = strength <= 0.012f ? 0f : 2f + 44f * strength; // up to 90 RPM
        float wanted = rpm * 0.3f;
        float alpha = 1.0f - (float)Math.exp(-dt / (wanted > mill.getRotorSpeed() ? 15.0f : 28.0f));
        float rate = Mth.lerp(alpha, mill.getRotorSpeed(), wanted);
        mill.setRotorSpeed(rate);
        mill.setRotorAngle(WindMath.normalizeDegrees(mill.getRotorAngle() + rate * dt));
    }
}
