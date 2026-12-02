package com.macatmovie.livingwind.wind;

/** Dimension-wide cloud displacement; independent of camera, daylight time and shader settings. */
public final class CloudDrift {
    private static final double STEP = 1.0 / 20.0;
    private static final double ALPHA = 1.0 - Math.exp(-STEP * 0.35);
    private static final double MIN_STRENGTH = 0.05;
    private CloudDrift() {}

    public record Sample(double x, double z, double vx, double vz) {
        public static final Sample ZERO = new Sample(0.0, 0.0, 0.0, 0.0);
        public static Sample checked(double x, double z, double vx, double vz) {
            return Double.isFinite(x) && Double.isFinite(z) && Double.isFinite(vx) && Double.isFinite(vz)
                ? new Sample(x, z, vx, vz) : ZERO;
        }
        public Sample stationary() { return new Sample(x, z, 0.0, 0.0); }
    }

    /** Exactly one simulation tick. The calm floor is visual only, never added to wind strength. */
    public static Sample step(Sample previous, float strength, float degrees) {
        if (!Float.isFinite(strength) || !Float.isFinite(degrees)) return previous.stationary();
        double speed = 4.0 * Math.max(MIN_STRENGTH, strength);
        double angle = Math.toRadians(degrees);
        double vx = previous.vx() + (-Math.sin(angle) * speed - previous.vx()) * ALPHA;
        double vz = previous.vz() + ( Math.cos(angle) * speed - previous.vz()) * ALPHA;
        return Sample.checked(previous.x() + vx * STEP, previous.z() + vz * STEP, vx, vz);
    }

    /** Render-time prediction and correction of periodic authoritative samples. */
    public static final class Client {
        private Sample sample;
        private double age, errorX, errorZ, x, z;
        public void reset() { sample = null; age = errorX = errorZ = x = z = 0.0; }
        public void advance(Sample next, double dt) {
            if (next == null) { reset(); return; }
            if (sample != next) {
                // First packet sets the phase immediately; subsequent packets correct smoothly.
                errorX = sample == null ? 0.0 : x - next.x();
                errorZ = sample == null ? 0.0 : z - next.z();
                age = 0.0;
                sample = next;
            }
            dt = Math.max(0.0, Math.min(0.06, dt));
            // Max sync interval is 200 ticks. Never extrapolate indefinitely after a disconnect/stall.
            age = Math.min(10.0, age + dt);
            double decay = Math.exp(-dt * 2.0);
            errorX *= decay;
            errorZ *= decay;
            x = sample.x() + sample.vx() * age + errorX;
            z = sample.z() + sample.vz() * age + errorZ;
        }
        public double x() { return x; }
        public double z() { return z; }
    }
}
