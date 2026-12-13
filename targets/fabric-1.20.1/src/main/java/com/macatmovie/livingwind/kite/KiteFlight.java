package com.macatmovie.livingwind.kite;

import net.minecraft.world.phys.Vec3;

final class KiteFlight {
    private KiteFlight() {}
    static Vec3 step(Vec3 offset, Vec3 velocity, Vec3 anchorStep, double windX, double windZ, double line) {
        double radius = Math.hypot(offset.x,offset.z);
        double nx = radius > .05 ? offset.x/radius : 0, nz = radius > .05 ? offset.z/radius : 0;
        // Moving away tensions the line. Moving toward the sail takes tension out of it.
        double run = -(anchorStep.x*nx + anchorStep.z*nz);
        double apparent = Math.max(0, Math.hypot(windX,windZ) + run);
        double lift = Math.min(.09, apparent*.53);
        Vec3 v = new Vec3(velocity.x*.90 + windX*.095, net.minecraft.util.Mth.clamp(velocity.y*.89 + lift - .026,-.23,.27),
            velocity.z*.90 + windZ*.095);
        Vec3 next = offset.add(v);
        if (next.lengthSqr() > line*line) v = next.normalize().scale(line).subtract(offset);
        return v;
    }
}
