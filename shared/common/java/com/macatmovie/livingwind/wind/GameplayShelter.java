package com.macatmovie.livingwind.wind;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.*;

/** Default heightmap gate remains O(1). Explicit rules enable a cached, bounded column check. */
public final class GameplayShelter {
    private GameplayShelter() {}
    private record Entry(long tick, boolean open) {}
    private static final class Cache {
        Map<?, ?> rules;
        final Map<Long, Entry> values = new HashMap<>();
    }
    private static final Map<Level, Cache> CACHES = new WeakHashMap<>();
    private static final Map<Level, Cache> ENTITY_CACHES = new WeakHashMap<>();
    /** Some dimensions lack usable skylight, even when their terrain is exposed. */
    public static boolean usesDimensionShelter(Level level) {
        return level.dimension() == Level.NETHER || level.dimension() == Level.END
            || !level.dimensionType().hasSkyLight() || level.dimensionType().hasCeiling();
    }
    /** Entity-only gate; leave other integrations' existing sky checks unchanged. */
    public static boolean entityExposed(Level level, BlockPos pos) {
        if (!usesDimensionShelter(level)) return openSky(level, pos);
        if (level.isOutsideBuildHeight(pos)) return false;
        if (!level.hasChunkAt(pos)) return false;
        boolean ceiling = level.dimension() == Level.NETHER || level.dimensionType().hasCeiling();
        // The End has no natural roof. A column height check works without skylight.
        boolean openColumn = !ceiling && level.getHeight(Heightmap.Types.MOTION_BLOCKING,
            pos.getX(), pos.getZ()) <= pos.getY();
        var rules = level.isClientSide() ? ShelterRules.clientRules() : ShelterRules.serverRules();
        if (!ceiling && rules.isEmpty()) return openColumn;
        synchronized (ENTITY_CACHES) {
            Cache cache = ENTITY_CACHES.computeIfAbsent(level, key -> new Cache());
            if (cache.rules != rules || cache.values.size() >= 4096) { cache.values.clear(); cache.rules = rules; }
            long tick = level.getGameTime();
            long key = pos.asLong();
            Entry previous = cache.values.get(key);
            if (previous != null && tick >= previous.tick() && tick - previous.tick() < 10) return previous.open();
            boolean open = ceiling ? localOpen(level, pos, rules) : scan(level, pos, rules, openColumn);
            cache.values.put(key, new Entry(tick, open));
            return open;
        }
    }
    /** Bounded ceiling-dimension survey. Ignore distant natural ceilings;
     * a nearby roof plus blocked horizontal exits indicates enclosure. */
    private static boolean localOpen(Level level, BlockPos pos, Map<net.minecraft.resources.ResourceLocation, ShelterRules.Mode> rules) {
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
        boolean roof = false;
        for (int dy = 0; dy <= 8; dy++) {
            probe.set(pos.getX(), pos.getY() + dy, pos.getZ());
            if (level.isOutsideBuildHeight(probe)) return true;
            if (blocks(level, probe, rules)) { roof = true; break; }
        }
        if (!roof) return true;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            probe.set(pos);
            boolean open = true;
            for (int step = 1; step <= 6; step++) {
                probe.move(direction);
                if (!level.hasChunkAt(probe) || level.isOutsideBuildHeight(probe) || blocks(level, probe, rules)) {
                    open = false;
                    break;
                }
            }
            if (open) return true;
        }
        return false;
    }
    private static boolean blocks(Level level, BlockPos pos, Map<net.minecraft.resources.ResourceLocation, ShelterRules.Mode> rules) {
        var state = level.getBlockState(pos);
        var mode = ShelterRules.mode(rules, state);
        if (mode != null) return mode == ShelterRules.Mode.BLOCKING;
        return !state.getCollisionShape(level, pos).isEmpty() || state.canOcclude() || !state.getFluidState().isEmpty();
    }
    public static boolean openSky(Level level, BlockPos pos) {
        boolean vanilla = level.canSeeSky(pos) && level.getHeight(Heightmap.Types.MOTION_BLOCKING,
            pos.getX(), pos.getZ()) <= pos.getY();
        var rules = level.isClientSide() ? ShelterRules.clientRules() : ShelterRules.serverRules();
        if (rules.isEmpty() || !level.hasChunkAt(pos)) return vanilla;
        synchronized (CACHES) {
            Cache cache = CACHES.computeIfAbsent(level, key -> new Cache());
            if (cache.rules != rules || cache.values.size() >= 4096) { cache.values.clear(); cache.rules = rules; }
            long tick = level.getGameTime();
            long key = pos.asLong();
            Entry previous = cache.values.get(key);
            if (previous != null && tick >= previous.tick() && tick - previous.tick() < 10) return previous.open();
            boolean open = scan(level, pos, rules, vanilla);
            cache.values.put(key, new Entry(tick, open));
            return open;
        }
    }
    private static boolean scan(Level level, BlockPos pos, Map<net.minecraft.resources.ResourceLocation, ShelterRules.Mode> rules, boolean vanilla) {
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
        // Never open a tall roof/tower whose full column was not inspected.
        if (top - pos.getY() > 128) return vanilla;
        boolean explicitPermeable = false;
        boolean ordinaryBarrier = false;
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
        for (int y = pos.getY(); y < top; y++) {
            probe.set(pos.getX(), y, pos.getZ());
            var state = level.getBlockState(probe);
            var mode = ShelterRules.mode(rules, state);
            if (mode == ShelterRules.Mode.BLOCKING) return false;
            if (mode == ShelterRules.Mode.PERMEABLE) { explicitPermeable = true; continue; }
            if (!state.getCollisionShape(level, probe).isEmpty() || state.canOcclude() || !state.getFluidState().isEmpty()) ordinaryBarrier = true;
        }
        return vanilla || (explicitPermeable && !ordinaryBarrier);
    }
}
