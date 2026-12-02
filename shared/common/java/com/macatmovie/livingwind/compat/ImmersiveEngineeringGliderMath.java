package com.macatmovie.livingwind.compat;

/** Bounded horizontal impulse for vanilla-style gliding. Never modifies vertical lift. */
public final class ImmersiveEngineeringGliderMath {
    private ImmersiveEngineeringGliderMath() {}
    public record Impulse(double x, double z) {}
    private static final Impulse NONE = new Impulse(0, 0);
    private static final double SAFE_SPEED = 1.40; // IE starts extra wear above 1.5 blocks/tick.

    public static Impulse impulse(double vx, double vy, double vz, double wx, double wz, double influence) {
        double wind = Math.hypot(wx, wz);
        if (!(wind > 0.015) || !(influence > 0) || !Double.isFinite(wind) || !Double.isFinite(influence)) return NONE;
        double speedSq = vx * vx + vy * vy + vz * vz;
        if (!Double.isFinite(speedSq)) return NONE;
        double ux = wx / wind, uz = wz / wind;
        double along = vx * ux + vz * uz;
        // If already fast, headwinds may slow the player but wind must not further
        // increase speed. Otherwise allow a small impulse up to our safety bound.
        double allowanceSq = Math.max(0, SAFE_SPEED * SAFE_SPEED - speedSq);
        double maxImpulse = -along + Math.sqrt(along * along + allowanceSq);
        double amount = Math.min(Math.max(0, maxImpulse), Math.min(0.048, 0.016 * wind * influence));
        if (amount <= 0.000001) return NONE;
        return new Impulse(ux * amount, uz * amount);
    }
}
