package com.macatmovie.livingwind.client.instrument;

import java.util.Arrays;

/** Client-only tether animation. No world reference, entity queries or balloon-pair collision checks. */
final class BalloonMotion {
    private final double seed;
    private Bob[] bobs = new Bob[0];
    private double lastTime = Double.NaN;
    private double phase;
    private double spacing;
    private double remainder;
    private int[] contents;

    BalloonMotion(double seed) { this.seed = seed; }

    static final class Bob {
        final double azimuth, frequency, spring, response;
        double flowX, flowZ;
        net.minecraft.world.phys.AABB[] obstacles;
        boolean displaced;
        long lastTap = Long.MIN_VALUE;
        double restX, restY, restZ, altitude, restLength, length;
        boolean touching;
        int brushing;
        double x, y, z, oldX, oldY, oldZ, vx, vy, vz;

        Bob(double angle) {
            azimuth = angle;
            frequency = .086 + .016 * Math.sin(angle);
            response = .048 + .125 * (.5 + .5 * Math.sin(angle * 2.71));
            spring = .032 + .008 * Math.cos(angle);
        }
    }

    private void layout(int[] colors) {
        int count = colors.length;
        Bob[] previous = bobs;
        int[] oldColors = contents;
        boolean[] taken = new boolean[previous.length];
        boolean cold = contents == null;
        contents = colors;
        bobs = new Bob[count];
        for (int i = 0; i < count; i++) {
            int id = colors[i] >>> 24;
            var slot = com.macatmovie.livingwind.balloon.BalloonLayout.slot(count, i, id, seed, spacing);
            int match = -1;
            double distance = Double.POSITIVE_INFINITY;
            for (int k = 0; k < previous.length; k++) {
                if (taken[k] || oldColors[k] != colors[i]) continue;
                Bob old = previous[k];
                double dx = old.restX-slot.x(), dy = old.restY-slot.y(), dz = old.restZ-slot.z();
                double cost = dx*dx + dy*dy + dz*dz;
                if (cost < distance) { match = k; distance = cost; }
            }
            boolean added = match < 0;
            if (!added) taken[match] = true;
            Bob b = bobs[i] = added ? new Bob(slot.angle()) : previous[match];
            b.brushing = 0;
            b.altitude = slot.altitude();
            b.restX = slot.x(); b.restY = slot.y(); b.restZ = slot.z();
            b.restLength = Math.sqrt(b.restX * b.restX + b.restY * b.restY + b.restZ * b.restZ);
            if (added) {
                b.length = cold ? b.restLength : .9;
                b.oldX = b.x = cold ? b.restX : 0;
                b.oldY = b.y = cold ? b.restY : .9;
                b.oldZ = b.z = cold ? b.restZ : 0;
            }
        }
    }

    void advance(int[] colors, double time, boolean paused, double windX, double windZ) {
        double currentSpacing = com.macatmovie.livingwind.balloon.TetherSettings.scale(true);
        if (contents != colors || spacing != currentSpacing) {
            spacing = currentSpacing;
            layout(colors);
        }
        double elapsed = time - lastTime;
        lastTime = time;
        if (!Double.isFinite(elapsed)) { phase = seed * 17; return; }
        if (paused || elapsed <= 0) return;
        // Limit catch-up after an offscreen interval. Resume from the last visible pose.
        remainder += Math.min(4, elapsed);
        while (remainder >= 1) {
            remainder -= 1;
            phase++;
            step(windX, windZ);
        }
    }

    private void step(double windX, double windZ) {
        for (Bob b : bobs) {
            b.flowX += (windX - b.flowX) * b.response;
            b.flowZ += (windZ - b.flowZ) * b.response;
            double gust = Math.min(1, Math.hypot(b.flowX, b.flowZ));
            double slopeX = 1.95 * b.flowX, slopeZ = 1.95 * b.flowZ;
            double up = 1 / Math.sqrt(1 + slopeX * slopeX + slopeZ * slopeZ);
            double squeeze = 1 - .05 * gust;
            double wave = phase * b.frequency + b.azimuth;
            double wiggle = .023 + .065 * gust;
            double localX = squeeze * b.restX + wiggle * Math.sin(wave);
            double localZ = squeeze * b.restZ + wiggle * Math.cos(.87 * wave + b.azimuth);
            double height = b.restY + .15 * gust * b.altitude + wiggle * .45 * Math.sin(1.19 * wave);
            // Rotate the tether toward the wind. Short lower strings and long outer strings travel different arcs.
            double projection = localX * slopeX + localZ * slopeZ;
            double offset = height * up - up * up / (1 + up) * projection;
            double targetX = localX + slopeX * offset;
            double targetZ = localZ + slopeZ * offset;
            double targetY = (height - projection) * up;
            b.oldX = b.x; b.oldY = b.y; b.oldZ = b.z;
            b.vx = .76 * b.vx + b.spring * (targetX - b.x);
            b.vy = .76 * b.vy + b.spring * (targetY - b.y);
            b.vz = .76 * b.vz + b.spring * (targetZ - b.z);
            // Keep the string taut through a reversal. New layout lengths ease out as the cluster grows.
            b.length += .11 * (b.restLength - b.length);
            double x = b.x + b.vx, y = b.y + b.vy, z = b.z + b.vz;
            double scale = b.length / Math.max(.001, Math.sqrt(x * x + y * y + z * z));
            b.x = x * scale; b.y = y * scale; b.z = z * scale;
            if (b.obstacles != null) {
                for (var box : b.obstacles) {
                    if (!box.contains(b.x, b.y, b.z)) continue;
                    // Project to a side and allow the tether to stretch around a stationary body.
                    double left = b.x - box.minX, right = box.maxX - b.x;
                    double back = b.z - box.minZ, front = box.maxZ - b.z;
                    double top = box.maxY - b.y;
                    double nearest = Math.min(top, Math.min(Math.min(left,right),Math.min(back,front)));
                    if (nearest == top) b.y = box.maxY + .01;
                    else if (nearest == left) b.x = box.minX - .01;
                    else if (nearest == right) b.x = box.maxX + .01;
                    else if (nearest == back) b.z = box.minZ - .01;
                    else b.z = box.maxZ + .01;
                    b.displaced = true;
                }
            }
            b.vx = b.x - b.oldX; b.vy = b.y - b.oldY; b.vz = b.z - b.oldZ;
        }
    }

    Bob bob(int i) { return bobs[i]; }
    float interpolate(double previous, double current) { return (float)(previous + remainder * (current - previous)); }
}
