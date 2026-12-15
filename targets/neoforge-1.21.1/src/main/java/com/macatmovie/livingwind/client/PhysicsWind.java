package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.config.ClientWindConfig;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Vector3f;

/** Only the client tick reads game state. Physics workers see immutable samples. */
public final class PhysicsWind {
    private PhysicsWind() {}
    private record Sample(float x, float z, float force, boolean turbulence) {}
    private static volatile Sample current;

    public static void tick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().level == null || !ClientWindState.hasServerState()
                || !ClientWindConfig.PHYSICS_MOD_ENABLED.get()) {
            current = null;
            return;
        }
        // WeatherDomain applies its own height mask. Avoid applying player shelter twice.
        float speed = ClientWindState.dimensionWindDisabled() ? 0 : ClientWindState.altitudeStrength();
        double angle = Math.toRadians(ClientWindState.directionDegrees());
        // Physics Mod defaults to 0.1 in clear weather. Bound extreme storm forces.
        float force = (float)Math.clamp(speed * .25 * ClientWindConfig.PHYSICS_MOD_STRENGTH.get(), 0.0, 2.0);
        current = new Sample((float)-Math.sin(angle), (float)Math.cos(angle), force,
                ClientWindConfig.PHYSICS_MOD_TURBULENCE.get());
    }

    public static float strength(float original) {
        Sample sample = current;
        return sample == null ? original : sample.force;
    }

    public static Vector3f orient(Vector3f vector) {
        Sample sample = current;
        if (sample == null || vector == null) return vector;
        // computeWindDirection creates a fresh vector before the domain caches it.
        float amplitude = sample.turbulence ? (float)Math.sqrt(vector.x * vector.x + vector.z * vector.z) : 1f;
        return vector.set(sample.x * amplitude, sample.turbulence ? vector.y : 0f, sample.z * amplitude);
    }
}
