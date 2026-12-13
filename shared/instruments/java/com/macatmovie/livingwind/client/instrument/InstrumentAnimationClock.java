package com.macatmovie.livingwind.client.instrument;

/** Monotonic client-side visual time, in nominal 20 Hz ticks. Never drives gameplay. */
public final class InstrumentAnimationClock {
    private static final long ORIGIN = System.nanoTime();
    private InstrumentAnimationClock() {}
    public static double now() { return ticksSince(ORIGIN, System.nanoTime()); }
    static double ticksSince(long origin, long now) { return (now - origin) / 50_000_000.0; }
    /** Long gaps (offscreen / suspended) resume without an animation catch-up jump. */
    public static boolean discontinuity(double previous, double now) {
        return !Double.isFinite(previous) || now < previous || now - previous > 40.0;
    }
    public static float delta(double previous, double now) {
        return discontinuity(previous, now) ? 0f : (float)Math.min(2.0, now - previous);
    }
}
