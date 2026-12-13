package com.macatmovie.livingwind.balloon;

/** Stable tether slots shared by the visual springs and the server's projectile hit approximation. */
public record BalloonLayout(double x, double y, double z, double altitude, double angle) {
    public static double seed(long id) { return (id & 65535) * .001; }
    public static BalloonLayout slot(int count, int i, int id, double seed) {
        return slot(count,i,id,seed,TetherSettings.scale(false));
    }
    public static BalloonLayout slot(int count, int i, int id, double seed, double scale) {
        if (count == 1) return new BalloonLayout(0, 1.02, 0, 0, seed);
        double radius = .32 * Math.sqrt(count) * scale;
        double layer = 1;
        // Interleave inside and outside slots so mixed-color bunches fill as they grow.
        // Each inner layer has fewer balloons and shares the same envelope center.
        while (count >= 8) {
            if (count < 24) {
                if (i == count / 2) { count = 1; i = 0; }
                else { if (i > count / 2) i--; count--; }
                break;
            }
            int inside = count / 3;
            if (i % 3 != 2) {
                i -= i / 3;
                count -= inside;
                break;
            }
            i /= 3;
            count = inside;
            layer *= .57;
            seed += 1.7;
        }
        double latitude = 1 - 2 * (i + .5) / count;
        if (count == 1) layer = 0;
        double height = .5 + .5 * layer * latitude;
        double angle = seed + i * Math.PI * (3 - Math.sqrt(5));
        double ring = radius * layer * Math.sqrt(1 - latitude * latitude) * (.84 + .26 * height);
        return new BalloonLayout(ring * Math.cos(angle), 1.02 + 2 * radius * height,
            ring * Math.sin(angle), height, angle);
    }

    public net.minecraft.world.phys.Vec3 windOffset(double fx, double fz) {
        double gust = Math.min(1, Math.hypot(fx, fz)), sx = 1.95 * fx, sz = 1.95 * fz;
        double up = 1 / Math.sqrt(1 + sx * sx + sz * sz);
        double lx = x * (1 - .05 * gust), lz = z * (1 - .05 * gust), h = y + .15 * gust * altitude;
        double projection = lx * sx + lz * sz;
        double offset = h * up - up * up / (1 + up) * projection;
        return new net.minecraft.world.phys.Vec3(lx + sx * offset, (h - projection) * up, lz + sz * offset)
            .normalize().scale(Math.sqrt(x*x + y*y + z*z));
    }
}
