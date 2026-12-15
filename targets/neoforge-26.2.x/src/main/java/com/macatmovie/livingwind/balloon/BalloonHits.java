package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.block.entity.BalloonBunchEntity;
import java.util.*;
import com.macatmovie.livingwind.config.WindConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.*;

/** Index loaded anchors only. Ordinary projectiles never enumerate chunks, mobs or block entities in the world. */
public final class BalloonHits {
    private static final Map<ServerLevel,Set<Object>> LEVELS=new WeakHashMap<>();
    public static void track(ServerLevel level,Object anchor) {
        LEVELS.computeIfAbsent(level,unused->Collections.newSetFromMap(new WeakHashMap<>())).add(anchor);
    }
    public static void remove(ServerLevel level,Object anchor) {
        var anchors=LEVELS.get(level);
        if(anchors!=null)anchors.remove(anchor);
    }
    public static void traveled(ServerLevel level,Projectile p,Vec3 from) {
        var anchors=LEVELS.get(level);
        if(anchors==null || anchors.isEmpty() || !WindConfig.POP_PROJECTILES.get())return;
        Vec3 to=p.position();
        double distance=from.distanceToSqr(to), min=WindConfig.MIN_SPEED.get();
        if(!Double.isFinite(distance) || distance<1e-8 || Math.max(distance,p.getDeltaMovement().lengthSqr())<min*min)return;
        if(WindConfig.GENTLE.get().contains(BuiltInRegistries.ENTITY_TYPE.getKey(p.getType()).toString()))return;
        AABB path=new AABB(from,to).inflate(BalloonIds.reach(BalloonIds.LIMIT));
        Hit best=null;
        for(var anchor:anchors)best=closest(level,anchor,path,from,to,best);
        if(best==null)return;
        pop(level,best);
        if(!WindConfig.PIERCE.get())p.discard();
    }

    private record Hit(Object anchor, int index, Vec3 point, double distance) {}
    static void strike(ServerLevel level, Object key, int index, Vec3 point) {
        pop(level, new Hit(key, index, point, 0));
    }

    private static void pop(ServerLevel level, Hit best) {
        int[] before = best.anchor instanceof BalloonBunchEntity block ? block.colors()
                : ((LooseBalloons)best.anchor).colors();
        if (best.index < 0 || best.index >= before.length) return;
        BalloonBurst.send(level, best.anchor, best.index, before[best.index], best.point);
        if (best.anchor instanceof BalloonBunchEntity bunch) bunch.removeBalloon(best.index);
        else if (best.anchor instanceof LooseBalloons loose) {
            var next = BalloonIds.without(loose.colors(), best.index,loose);
            if (next.length == 0) loose.discard(); else loose.colors(next);
        }
        level.playSound(null, best.point.x, best.point.y, best.point.z, BalloonTypes.POP.get(), SoundSource.BLOCKS, .98F, .95F + level.getRandom().nextFloat() * .10F);
    }

    public static int[] without(int[] values, int index) {
        return BalloonIds.without(values, index);
    }

    private static Hit closest(ServerLevel level, Object key, AABB path, Vec3 from, Vec3 to, Hit best) {
        Vec3 tie;
        long seed;
        int[] colors;
        if (key instanceof BalloonBunchEntity bunch) {
            if (bunch.isRemoved()) return best;
            tie = Vec3.atBottomCenterOf(bunch.getBlockPos()); seed = Mth.getSeed(bunch.getBlockPos()); colors = bunch.colors();
        } else if (key instanceof LooseBalloons loose) {
            if (loose.isRemoved()) return best;
            tie = loose.position(); seed = loose.getUUID().getLeastSignificantBits(); colors = loose.colors();
        } else return best;
        int count = colors.length;
        if (count == 0 || !path.contains(tie)) return best;
        Vec3 travel = to.subtract(from);
        double along = Math.clamp(tie.subtract(from).dot(travel) / travel.lengthSqr(), 0, 1);
        double reach = BalloonIds.reach(count);
        if (from.add(travel.scale(along)).distanceToSqr(tie) > reach * reach) return best;
        BlockPos pos = BlockPos.containing(tie);
        var wind = WindApi.getAt(level, pos);
        double strength = com.macatmovie.livingwind.wind.GameplayShelter.entityExposed(level, pos) ? wind.strength() : 0;
        double gust = strength / (.65 + Math.max(0, strength)), angle = Math.toRadians(wind.directionDegrees());
        double fx = -Math.sin(angle) * gust, fz = Math.cos(angle) * gust;
        for (int i = 0; i < count; i++) {
            Vec3 neck = tie.add(BalloonLayout.slot(count, i, colors[i] >>> 24, BalloonLayout.seed(seed)).windOffset(fx, fz));
            // Include the small client-only bob and permit a modest amount of spring lag.
            var box = new AABB(neck.x-.27, neck.y, neck.z-.27, neck.x+.27, neck.y+.60, neck.z+.27);
            var point = box.contains(from) ? from : box.clip(from, to).orElse(null);
            if (point == null) continue;
            double distance = point.distanceToSqr(from);
            if (best == null || distance < best.distance) best = new Hit(key, i, point, distance);
        }
        return best;
    }
}
