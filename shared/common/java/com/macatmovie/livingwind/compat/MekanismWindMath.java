package com.macatmovie.livingwind.compat;

/** Dimension wind scales Mekanism's native height-based generation, not its energy storage. */
public final class MekanismWindMath {
    private MekanismWindMath() {}
    public static double factor(double strength, double influence) {
        if (influence < 0 || !Double.isFinite(influence)) return 1;
        if (!Double.isFinite(strength) || strength <= 0 || influence == 0) return 0;
        return Math.min(3.0, strength * 2.0 * influence);
    }

    /** Native angle increments are below 180 degrees per tick, including wraparound. */
    public static double scaledAngle(double before, double after, double factor) {
        if (factor == 1 || before == after) return after;
        double step = (after - before) % 360.0;
        if (step < -180) step += 360;
        if (step > 180) step -= 360;
        return (before + step * factor) % 360.0;
    }
}
