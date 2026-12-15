package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.block.entity.BalloonBunchEntity;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/** Index loaded anchors only. Ordinary projectiles never enumerate chunks, mobs or block entities in the world. */
public final class BalloonHits {
    private static final Map<ServerLevel, BalloonHits> LEVELS = new IdentityHashMap<>();
    private final Map<Long, Set<Object>> buckets = new HashMap<>();
    private final Map<Object, Long> membership = new IdentityHashMap<>();
    private final Set<Object> movingAnchors = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Map<Projectile, Long> lastPop = new WeakHashMap<>();

    public static void track(ServerLevel level, Object key, BlockPos pos) {
        var index = LEVELS.computeIfAbsent(level, ignored -> new BalloonHits());
        if (key instanceof BalloonBunchEntity && com.macatmovie.livingwind.compat.BalloonFrame.at(level,pos,1) != null)
            index.movingAnchors.add(key);
        long chunk = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
        Long previous = index.membership.get(key);
        if (previous != null && previous == chunk) return;
        if (previous != null) index.unlink(key, previous);
        index.membership.put(key, chunk);
        index.buckets.computeIfAbsent(chunk, ignored -> Collections.newSetFromMap(new IdentityHashMap<>())).add(key);
    }
    private void unlink(Object key, long chunk) {
        var bucket = buckets.get(chunk);
        if (bucket != null) { bucket.remove(key); if (bucket.isEmpty()) buckets.remove(chunk); }
    }
    public static void remove(ServerLevel level, Object key) {
        var index = LEVELS.get(level);
        if (index == null) return;
        index.movingAnchors.remove(key);
        var old = index.membership.remove(key);
        if (old != null) index.unlink(key, old);
        if (index.membership.isEmpty()) LEVELS.remove(level);
    }
    public static void unload(LevelEvent.Unload event) { if (event.getLevel() instanceof ServerLevel level) LEVELS.remove(level); }

    public static void traveled(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Projectile p && p.level() instanceof ServerLevel level && LEVELS.containsKey(level))
            sweep(level, p, new Vec3(p.xo, p.yo, p.zo), p.position());
    }
    public static void impact(ProjectileImpactEvent event) {
        var p = event.getProjectile();
        if (p.level() instanceof ServerLevel level && LEVELS.containsKey(level))
            if (sweep(level, p, p.position(), event.getRayTraceResult().getLocation())) event.setCanceled(true);
    }

    private record Hit(Object anchor, int index, Vec3 point, double distance) {}
    private static boolean sweep(ServerLevel level, Projectile p, Vec3 from, Vec3 to) {
        if (!BalloonSettings.projectilePopping.get() || !Double.isFinite(to.lengthSqr())) return false;
        double min = BalloonSettings.minSpeed.get();
        if (from.distanceToSqr(to) < 1e-8 || Math.max(p.getDeltaMovement().lengthSqr(), from.distanceToSqr(to)) < min * min) return false;
        var index = LEVELS.get(level);
        if (Objects.equals(index.lastPop.get(p), level.getGameTime())) return false;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(p.getType()).toString();
        if (BalloonSettings.gentleProjectiles.get().contains(id)) return false;
        AABB path = new AABB(from, to).inflate(BalloonIds.reach(BalloonIds.LIMIT));
        int x0 = Mth.floor(path.minX) >> 4, x1 = Mth.floor(path.maxX) >> 4;
        int z0 = Mth.floor(path.minZ) >> 4, z1 = Mth.floor(path.maxZ) >> 4;
        Hit best = null;
        if ((long)(x1 - x0 + 1) * (z1 - z0 + 1) > index.membership.size()) {
            for (var key : index.membership.keySet()) best = closest(level, key, path, from, to, best);
        } else {
            // Moving plots are indexed in storage coordinates; their visible chunks change as they sail.
            for (var key : index.movingAnchors) best = closest(level,key,path,from,to,best);
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
                var bucket = index.buckets.get(ChunkPos.asLong(x,z));
                if (bucket != null) for (var key : bucket) best = closest(level, key, path, from, to, best);
            }
        }
        if (best == null) return false;
        index.lastPop.put(p, level.getGameTime());
        pop(level, best);
        if (!BalloonSettings.piercing.get()) {
            p.discard();
            return true;
        }
        return false;
    }

    static void strike(ServerLevel level, Object key, int index, Vec3 point) {
        pop(level, new Hit(key, index, point, 0));
    }

    private static void pop(ServerLevel level, Hit best) {
        int[] before = best.anchor instanceof BalloonBunchEntity block ? block.colors()
                : best.anchor instanceof Mob target ? MobBalloons.colors(target)
                : ((LooseBalloons)best.anchor).colors();
        if (best.index < 0 || best.index >= before.length) return;
        BalloonBurst.send(level, best.anchor, best.index, before[best.index], best.point);
        if (best.anchor instanceof BalloonBunchEntity bunch) bunch.removeBalloon(best.index);
        else if (best.anchor instanceof Mob mob) MobBalloons.set(mob, BalloonIds.without(before, best.index, best.anchor));
        else if (best.anchor instanceof LooseBalloons loose) {
            var next = BalloonIds.without(before, best.index, best.anchor);
            if (next.length == 0) loose.discard(); else loose.colors(next);
        }
        level.playSound(null, best.point.x, best.point.y, best.point.z, BalloonTypes.POP.get(), SoundSource.BLOCKS, .98F, .95F + level.random.nextFloat() * .10F);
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
            tie = com.macatmovie.livingwind.compat.BalloonFrame.worldTie(level, bunch.getBlockPos()); seed = Mth.getSeed(bunch.getBlockPos()); colors = bunch.colors();
        } else if (key instanceof Mob mob) {
            if (!mob.isAlive()) return best;
            tie = MobBalloons.tie(mob); seed = mob.getUUID().getLeastSignificantBits(); colors = MobBalloons.colors(mob);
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
        double strength = key instanceof LooseBalloons bunchInAir ? wind.strength() * bunchInAir.windExposure()
            : (com.macatmovie.livingwind.wind.GameplayShelter.entityExposed(level, pos) ? wind.strength() : 0);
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
