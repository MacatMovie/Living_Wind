package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.WindConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.lang.reflect.Method;

/** Optional Immersive Aircraft bridge; no third-party classes at linkage time. */
public final class ImmersiveAircraftWindCompat {
    private ImmersiveAircraftWindCompat() {}

    // WIND is the aircraft's own upgrade-aware sensitivity. Reflection is resolved
    // once per concrete aircraft class, including subclasses supplied by addons.
    private record Access(Method properties, Method get, Object windStat) {}
    private static final ClassValue<java.util.Optional<Access>> ACCESS = new ClassValue<>() {
        @Override protected java.util.Optional<Access> computeValue(Class<?> type) {
            try {
                ClassLoader loader = type.getClassLoader();
                Class<?> stat = Class.forName("immersive_aircraft.item.upgrade.VehicleStat", false, loader);
                Method properties = type.getMethod("getProperties");
                Method get = properties.getReturnType().getMethod("get", stat);
                return java.util.Optional.of(new Access(properties, get, stat.getField("WIND").get(null)));
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                return java.util.Optional.empty();
            }
        }
    };

    /** Null means preserve the original mod's wind behavior exactly. */
    public record Sample(double x, double z, double response) {}

    public static Sample sample(Entity aircraft) {
        if (!aircraft.isAlive() || aircraft.onGround() || aircraft.isPassenger()) return null;
        double influence;
        if (aircraft.level() instanceof ServerLevel) {
            if (!WindConfig.IMMERSIVE_AIRCRAFT_WIND_ENABLED.get()) return null;
            influence = WindConfig.IMMERSIVE_AIRCRAFT_WIND_INFLUENCE.get();
        } else {
            // VehicleEntity's own updateVelocity call is gated by local movement
            // authority; the rider's client uses the server's synchronized settings.
            if (!ClientWindState.immersiveAircraftWindEnabled()) return null;
            influence = ClientWindState.immersiveAircraftWindInfluence();
        }
        if (!(influence > 0) || !Double.isFinite(influence)) return null;
        Access access = ACCESS.get(aircraft.getClass()).orElse(null);
        if (access == null) return null;
        double sensitivity;
        try {
            sensitivity = ((Number) access.get().invoke(access.properties().invoke(aircraft), access.windStat())).doubleValue();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return null;
        }
        if (!Double.isFinite(sensitivity)) return null;
        double response = ImmersiveAircraftWindMath.response(sensitivity, influence);
        // Shelter or a wind-disabled dimension replaces the native random wind
        // with calm air while the integration is enabled.
        if (aircraft.isInWater() || aircraft.isInLava()
                || !com.macatmovie.livingwind.wind.GameplayShelter.openSky(aircraft.level(), aircraft.blockPosition().above())) return new Sample(0, 0, response);
        double x, z;
        if (aircraft.level() instanceof ServerLevel level) {
            var wind = WindApi.getAt(level, aircraft.blockPosition());
            x = wind.windX(); z = wind.windZ();
        } else {
            x = ClientWindState.windXAt(aircraft.getX(), aircraft.getY(), aircraft.getZ());
            z = ClientWindState.windZAt(aircraft.getX(), aircraft.getY(), aircraft.getZ());
        }
        if (!Double.isFinite(x) || !Double.isFinite(z)) return new Sample(0, 0, response);
        return new Sample(x, z, response);
    }

    /** Called only inside the native airborne wind branch, before the native move. */
    public static Vector3f apply(Entity aircraft, Sample sample, Vector3f nativeNoise, float nativeStrength) {
        var drift = ImmersiveAircraftWindMath.drift(sample.x(), sample.z(), sample.response());
        if (drift.x() != 0 || drift.z() != 0) {
            Vec3 velocity = aircraft.getDeltaMovement();
            aircraft.setDeltaMovement(velocity.x + drift.x(), velocity.y, velocity.z + drift.z());
        }
        // Native noise drives pitch/yaw. Do not feed the prevailing wind direction
        // into this vector: a steady crosswind would otherwise cause constant yaw.
        // The native branch also adds a tiny 0.005x horizontal noise component.
        double magnitude = ImmersiveAircraftWindMath.turbulence(sample.x(), sample.z(), sample.response());
        if (!(nativeStrength > 0.000001f) || !Float.isFinite(nativeStrength)) return new Vector3f();
        return new Vector3f(
            ImmersiveAircraftWindMath.noise(nativeNoise.x, nativeStrength, magnitude), 0,
            ImmersiveAircraftWindMath.noise(nativeNoise.z, nativeStrength, magnitude));
    }
}
