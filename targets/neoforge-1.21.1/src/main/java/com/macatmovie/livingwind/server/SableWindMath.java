package com.macatmovie.livingwind.server;

/** Pure, bounded force calculations, with no Minecraft or Sable dependencies. */
public final class SableWindMath {
    private SableWindMath() {}

    public static double projectedArea(double hx, double hy, double hz, double dx, double dy, double dz) {
        return 4.0 * (hx * hy * Math.abs(dz) + hy * hz * Math.abs(dx) + hx * hz * Math.abs(dy));
    }

    /** Approximate projected silhouette from cached occupied columns along each axis. */
    public static double projectedSilhouette(double areaX, double areaY, double areaZ,
                                            double dx, double dy, double dz) {
        return areaX * Math.abs(dx) + areaY * Math.abs(dy) + areaZ * Math.abs(dz);
    }

    public static double pressure(double coefficient, double multiplier, double windStrength,
                                  double area, double catchRatio, double forceCap) {
        if (!(coefficient > 0) || !(multiplier > 0) || !(windStrength > 0)
                || !(area > 0) || !(catchRatio > 0) || !(forceCap > 0)) return 0;
        double result = coefficient * multiplier * windStrength * windStrength * area * catchRatio;
        return Double.isFinite(result) ? Math.min(result, forceCap) : forceCap;
    }

    /** Scale the legacy per-substep impulse calibrated at 40 physics Hz. */
    public static double legacyImpulseScale(double timeStepSeconds) {
        return Double.isFinite(timeStepSeconds) && timeStepSeconds > 0.0 && timeStepSeconds <= 0.05
                ? timeStepSeconds * 40.0 : 0.0;
    }

    /** Apparent wind in Living Wind strength units; body velocity is m/s. */
    public static double relativeWindComponent(double ambient, double bodyVelocity, double metresPerSecond) {
        return ambient - bodyVelocity / metresPerSecond;
    }

    public static double windX(double directionDegrees) {
        return -Math.sin(Math.toRadians(directionDegrees));
    }

    public static double windZ(double directionDegrees) {
        return Math.cos(Math.toRadians(directionDegrees));
    }
}
