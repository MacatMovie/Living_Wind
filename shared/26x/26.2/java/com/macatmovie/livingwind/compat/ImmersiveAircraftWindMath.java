package com.macatmovie.livingwind.compat;

/** Pure bounded horizontal acceleration and angular turbulence for aircraft. */
public final class ImmersiveAircraftWindMath {
    private ImmersiveAircraftWindMath() {}
    private static final double BASE_ACCELERATION = 0.012;
    private static final double MAX_ACCELERATION = 0.025;
    public record Drift(double x, double z) {}
    public static double response(double sensitivity, double influence) {
        if (!Double.isFinite(sensitivity) || !Double.isFinite(influence)) return 0;
        return Math.max(0, Math.min(4, sensitivity / 0.05 * Math.max(0, influence)));
    }
    public static Drift drift(double x, double z, double response) {
        double length = Math.hypot(x, z);
        if (!(length > 0) || !Double.isFinite(length) || !(response > 0)) return new Drift(0, 0);
        double strength = Math.min(MAX_ACCELERATION, length * response * BASE_ACCELERATION);
        return new Drift(x / length * strength, z / length * strength);
    }
    public static double turbulence(double x, double z, double response) {
        double length = Math.hypot(x, z);
        if (!Double.isFinite(length) || !(response > 0)) return 0;
        return Math.min(0.65, length * response * 0.30);
    }
    public static float noise(float nativeNoise, float nativeStrength, double magnitude) {
        if (!Float.isFinite(nativeNoise) || !(nativeStrength > 0) || !Float.isFinite(nativeStrength)) return 0;
        return (float) (Math.max(-1, Math.min(1, nativeNoise / nativeStrength)) * magnitude);
    }
}
