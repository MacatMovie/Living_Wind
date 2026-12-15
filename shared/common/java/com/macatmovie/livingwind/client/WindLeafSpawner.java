package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.compat.SeasonalWindCompat;
import com.macatmovie.livingwind.registry.ModParticles;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

/**
 * Bounded native-particle vegetation emitter sampler.
 *
 * A global particle budget alone causes isolated flowers and cacti to act like particle
 * fountains: if most cached candidates are unreachable, one block can take the entire budget.
 * Here the global budget sets only an upper limit. Sources are visited in rotating order and
 * each physical emitter has its own cooldown. Sparse categories receive smaller shares, so a
 * single plant cannot absorb the budget that would otherwise have been spread over a meadow.
 *
 * This is an independent design; no Weather2 source or assets are incorporated.
 */
public final class WindLeafSpawner {
    private static final ArrayList<Emitter> CANOPY = new ArrayList<>();
    private static final ArrayList<Emitter> PLANTS = new ArrayList<>();
    private static final ArrayList<Emitter> GRASS = new ArrayList<>();
    private static final int CANOPY_CAP = 256;
    private static final int FAR_SOURCES = 80;
    private static int leafRadius, petalRadius, grassRadius;
    private static double travelX, travelZ;
    private static boolean ahead(BlockPos p, BlockPos center) {
        return (p.getX() - center.getX()) * travelX + (p.getZ() - center.getZ()) * travelZ > 0;
    }

    private static int range(Kind kind) {
        return kind == Kind.CANOPY ? leafRadius : kind == Kind.GRASS ? grassRadius : petalRadius;
    }

    private static int horizontalSq(BlockPos a, BlockPos b) {
        int dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
        // Keep teleport distances out of the integer square.
        if (dx < -64 || dx > 64 || dz < -64 || dz > 64) return Integer.MAX_VALUE;
        return dx * dx + dz * dz;
    }
    private static final int PLANT_CAP = 128;
    private static final int GRASS_CAP = 160;
    private static final Direction[] FACES = Direction.values();
    private static final int SEARCH_LIMIT = 24;
    private static ClientLevel previousLevel;
    private static int ticks;
    private static int canopyCursor;
    private static int plantCursor;
    private static int grassCursor;
    private static float spawnCredit;
    private static float currentRate;
    private static SeasonalWindCompat.Snapshot seasonalState;
    private static SeasonalWindCompat.Season previousSeason;
    private static BlockPos lastSurveyCenter;
    private static int neighborhoodSurveys;
    private static final Map<net.minecraft.world.level.block.Block, Profile> PROFILE_CACHE = new IdentityHashMap<>();

    private enum Kind { NONE, CANOPY, PLANT, GRASS }

    private enum Profile { NONE, CANOPY, GRASSLIKE, FLOWER, FOLIAGE }

    private static final class Emitter {
        final BlockPos pos;
        int nextEmissionTick;

        Emitter(BlockPos pos) {
            this.pos = pos.immutable();
        }
    }

    private WindLeafSpawner() {}

    public static void reset() {
        CANOPY.clear();
        PLANTS.clear();
        GRASS.clear();
        previousLevel = null;
        ticks = 0;
        canopyCursor = 0;
        plantCursor = 0;
        grassCursor = 0;
        spawnCredit = 0;
        currentRate = 0;
        seasonalState = null;
        previousSeason = null;
        lastSurveyCenter = null;
        neighborhoodSurveys = 0;
        PROFILE_CACHE.clear();
    }

    public static int debugSourceCount() { return CANOPY.size(); }
    public static int debugPlantSourceCount() { return PLANTS.size(); }
    public static int debugGrassSourceCount() { return GRASS.size(); }
    public static int debugReadyCanopyCount() { return readyCount(CANOPY); }
    public static int debugReadyPlantCount() { return readyCount(PLANTS); }
    public static int debugReadyGrassCount() { return readyCount(GRASS); }
    public static float debugEmissionRate() { return currentRate; }

    private static int readyCount(ArrayList<Emitter> emitters) {
        int ready = 0;
        for (Emitter emitter : emitters) if (emitter.nextEmissionTick <= ticks) ready++;
        return ready;
    }

    public static void tick(ClientLevel level, Player player) {
        if (previousLevel != level) {
            reset();
            previousLevel = level;
        }
        if (!ClientWindConfig.LEAF_PARTICLES_ENABLED.get()) {
            currentRate = 0;
            spawnCredit = 0;
            return;
        }

        RandomSource random = level.getRandom();
        leafRadius = ClientWindConfig.LEAF_PARTICLE_RADIUS.get();
        petalRadius = ClientWindConfig.PETAL_RADIUS.get();
        grassRadius = ClientWindConfig.GRASS_RADIUS.get();
        int radius = Math.max(leafRadius, Math.max(petalRadius, grassRadius));
        var motion = player.getDeltaMovement();
        boolean moving = motion.x * motion.x + motion.z * motion.z > .0001;
        travelX = moving ? motion.x : 0;
        travelZ = moving ? motion.z : 0;
        BlockPos center = player.blockPosition();
        // Random probing alone can discover one flower long before the rest of its meadow.
        // Spend a small one-time additional sampling budget as the player moves into new areas.
        boolean enteredNewArea = lastSurveyCenter == null
                || Math.abs(center.getX() - lastSurveyCenter.getX()) >= 4
                || Math.abs(center.getZ() - lastSurveyCenter.getZ()) >= 4
                || Math.abs(center.getY() - lastSurveyCenter.getY()) >= 4;
        if (enteredNewArea) lastSurveyCenter = center.immutable();
        neighborhoodSurveys = 0;
        int samples = enteredNewArea ? 17 : 7;
        for (int i = 0; i < samples; i++) {
            // Keep the same probe budget. Two out of seven favor the direction of travel.
            int slot = i % 7;
            boolean forward = moving && (slot == 0 || slot == 4);
            int reach = switch (slot) {
                case 0, 4 -> leafRadius;
                case 2 -> radius;
                case 6 -> Math.max(petalRadius, grassRadius);
                default -> Math.min(10, radius);
            };
            discover(level, center, reach, random, forward ? motion.x : 0, forward ? motion.z : 0);
        }
        ++ticks;
        if (ticks % 60 == 0) {
            prune(level, center, leafRadius, CANOPY, Kind.CANOPY, random);
            prune(level, center, petalRadius, PLANTS, Kind.PLANT, random);
            prune(level, center, grassRadius, GRASS, Kind.GRASS, random);
        }

        seasonalState = ClientWindConfig.SEASONAL_PARTICLES_ENABLED.get()
            ? SeasonalWindCompat.snapshot(level) : null;
        SeasonalWindCompat.Season currentSeason = seasonalState == null ? null : seasonalState.season();
        if (currentSeason != previousSeason) {
            previousSeason = currentSeason;
            // Seasonal texture replacements may select a different baked palette; tint
            // colors themselves are still sampled at every actual particle emission.
            WindFoliageColorCache.clear();
        }
        float wind = ClientWindState.altitudeStrength();
        float strength = Mth.clamp((wind - 0.10f) / 1.15f, 0, 1);
        float density = ClientWindConfig.LEAF_PARTICLE_DENSITY.get().floatValue();
        // Keep the same *maximum* total budget as v0.2.6, not an emission quota per block.
        currentRate = wind < 0.10f ? 0f : (0.09f + 1.65f * (float)Math.pow(strength, 1.55)) * density;
        if (seasonalState != null) currentRate *= Mth.clamp(
            0.35f + 0.65f * SeasonalWindCompat.particleMultiplier(seasonalState, "canopy",
                ClientWindConfig.SEASONAL_PARTICLES_INTENSITY.get()), 0.40f, 1.40f);
        ParticleStatus status = Minecraft.getInstance().options.particles().get();
        if (status == ParticleStatus.DECREASED) currentRate *= 0.55f;
        else if (status == ParticleStatus.MINIMAL) currentRate *= 0.22f;
        if (CANOPY.isEmpty() && PLANTS.isEmpty() && GRASS.isEmpty()) {
            spawnCredit = 0;
            return;
        }

        // A very sparse, fixed-rate still-air trickle in decorated rooms and caves.
        // It is independent of outdoor wind: increasing wind from 0 to 2 does NOT
        // increase enclosed foliage emission. Submerged emitters never produce
        // airborne leaves. At most one sheltered particle is attempted per 6 sec.
        if (ticks % 120 == 0) spawnOne(level, center, random, true);

        spawnCredit = Math.min(4.0f, spawnCredit + currentRate);
        int attempts = 0;
        while (spawnCredit >= 1.0f && attempts++ < 4) {
            spawnCredit -= 1.0f;
            // If every nearby source is on cooldown, *discard* that unit of budget.
            // Retrying it later would create a delayed burst from the first ready flower.
            spawnOne(level, center, random, false);
        }
    }

    private static Kind classify(ClientLevel level, BlockPos pos, BlockState state) {
        return switch (profile(level, pos, state)) {
            case CANOPY -> ParticleWindFilter.shouldSpawnNativeLeaves() ? Kind.CANOPY : Kind.NONE;
            case GRASSLIKE -> Kind.GRASS;
            case FLOWER, FOLIAGE -> Kind.PLANT;
            default -> Kind.NONE;
        };
    }

    private static Profile profile(ClientLevel level, BlockPos pos, BlockState state) {
        var block = state.getBlock();
        Profile cached = PROFILE_CACHE.get(block);
        if (cached != null) return cached;
        Profile resolved = resolveProfile(level, pos, state);
        PROFILE_CACHE.put(block, resolved);
        return resolved;
    }

    private static Profile resolveProfile(ClientLevel level, BlockPos pos, BlockState state) {
        if (state.is(WindBlockTags.LEAF_EMITTERS) || state.is(BlockTags.LEAVES)
                || LeafParticleTypes.hasOverride(state) || state.getBlock() instanceof LeavesBlock) {
            return Profile.CANOPY;
        }
        if (!state.getFluidState().isEmpty()) return Profile.NONE;

        String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (isWaterPlantName(name)) return Profile.NONE;
        if (state.is(WindBlockTags.GRASS_EMITTERS) || isGrasslike(state, name)) return Profile.GRASSLIKE;
        if (state.is(BlockTags.FLOWERS) || state.is(BlockTags.SMALL_FLOWERS)
                || state.getBlock() instanceof TallFlowerBlock || isFlowerLike(state, name)) {
            return Profile.FLOWER;
        }
        if (state.getBlock() instanceof BushBlock || state.getBlock() instanceof DoublePlantBlock
                || state.getBlock() instanceof CropBlock || state.getMapColor(level, pos) == MapColor.PLANT
                || isGeneralFoliageName(name)) {
            return Profile.FOLIAGE;
        }
        return Profile.NONE;
    }

    private static boolean isWaterPlantName(String name) {
        return name.contains("kelp") || name.contains("seagrass") || name.contains("coral")
            || name.contains("sea_pickle") || name.contains("lily_pad") || name.contains("waterlily")
            || name.contains("mangrove_roots") || name.contains("waterleaf") || name.contains("duckweed");
    }

    private static boolean isGrasslike(BlockState state, String name) {
        if (state.getBlock() instanceof CropBlock) return true;
        return name.contains("grass") || name.contains("fern") || name.contains("reed")
            || name.contains("rush") || name.contains("sedge") || name.contains("cattail")
            || name.contains("bulrush") || name.contains("blade") || name.contains("pampas")
            || name.contains("wheat") || name.contains("barley") || name.contains("oat")
            || name.contains("rye") || name.contains("rice") || name.contains("corn")
            || name.contains("maize") || name.contains("sugar_cane") || name.contains("bamboo")
            || name.contains("crop") || name.contains("stalk");
    }

    private static boolean isFlowerLike(BlockState state, String name) {
        return name.contains("flower") || name.contains("blossom") || name.contains("petal")
            || name.contains("poppy") || name.contains("rose") || name.contains("dandelion")
            || name.contains("sunflower") || name.contains("orchid") || name.contains("tulip")
            || name.contains("allium") || name.contains("peony") || name.contains("lilac")
            || name.contains("daisy") || name.contains("lavender") || name.contains("magnolia")
            || name.contains("camellia") || name.contains("bluebell") || name.contains("hibiscus")
            || name.contains("lotus") || name.contains("lily") || name.contains("azalea")
            || name.contains("cherry") || name.contains("bloom");
    }

    private static boolean isGeneralFoliageName(String name) {
        return name.contains("bush") || name.contains("shrub") || name.contains("hedge")
            || name.contains("ivy") || name.contains("vine") || name.contains("foliage")
            || name.contains("undergrowth") || name.contains("bramble") || name.contains("thicket")
            || name.contains("sprout") || name.contains("shoot") || name.contains("herb")
            || name.contains("plant") || name.contains("sapling") || name.contains("moss")
            || name.contains("leafy") || name.contains("frond");
    }

    private static ArrayList<Emitter> sources(Kind kind) {
        return switch (kind) {
            case CANOPY -> CANOPY;
            case PLANT -> PLANTS;
            case GRASS -> GRASS;
            default -> CANOPY;
        };
    }

    private static int sourceCap(Kind kind) {
        return switch (kind) {
            case CANOPY -> CANOPY_CAP;
            case PLANT -> PLANT_CAP;
            case GRASS -> GRASS_CAP;
            default -> 0;
        };
    }

    /** Treat stacked cactus / sugar cane blocks as one emitter instead of several. */
    private static BlockPos plantBase(ClientLevel level, BlockPos pos, BlockState state, Kind kind) {
        if (kind != Kind.PLANT) return pos;
        for (int n = 0; n < 8; n++) {
            BlockPos below = pos.below();
            if (level.isOutsideBuildHeight(below) || !level.hasChunkAt(below)
                    || level.getBlockState(below).getBlock() != state.getBlock()) break;
            pos = below;
        }
        return pos;
    }

    private static double distanceSquared(BlockPos a, BlockPos b) {
        long dx = (long) a.getX() - b.getX();
        long dy = (long) a.getY() - b.getY();
        long dz = (long) a.getZ() - b.getZ();
        return (double) dx * dx + (double) dy * dy + (double) dz * dz;
    }

    private static boolean addSource(ClientLevel level, BlockPos center, BlockPos pos,
                                     Kind kind, RandomSource random) {
        int limit = range(kind);
        int candidateSq = horizontalSq(pos, center);
        if (candidateSq > limit * limit) return false;
        ArrayList<Emitter> emitters = sources(kind);
        for (Emitter existing : emitters) if (existing.pos.equals(pos)) return false;
        if (exposedFace(level, pos, random) == null) return false;
        if (kind == Kind.CANOPY && emitters.size() >= CANOPY_CAP) {
            // Reserve the outer half of the radius a share, borrowing vacant slots in sparse forests.
            int split = limit * limit / 4;
            int forwardCount = 0, trailing = -1;
            int far = 0, farIndex = -1, nearIndex = -1, farSq = -1, nearSq = -1;
            for (int i = 0; i < emitters.size(); ++i) {
                int dist = horizontalSq(emitters.get(i).pos, center);
                if (dist > split) {
                    far++;
                    if (ahead(emitters.get(i).pos, center)) forwardCount++;
                    else trailing = i;
                    if (dist > farSq) { farIndex = i; farSq = dist; }
                } else if (dist > nearSq) { nearIndex = i; nearSq = dist; }
            }
            int replace;
            if (farSq > limit * limit) replace = farIndex;
            else if (candidateSq > split) {
                if (far < FAR_SOURCES) replace = nearIndex;
                else if (forwardCount < FAR_SOURCES / 2 && ahead(pos, center)) replace = trailing;
                else {
                    // Occasional turnover keeps the outer band distributed instead of
                    // converging on a tight ring immediately outside the near band.
                    if (random.nextInt(8) != 0) return false;
                    replace = random.nextInt(emitters.size());
                    if (horizontalSq(emitters.get(replace).pos, center) <= split) return false;
                }
            } else if (far > FAR_SOURCES) replace = farIndex;
            else {
                if (candidateSq + 25 >= nearSq) return false;
                replace = nearIndex;
            }
            emitters.remove(replace);
        } else if (emitters.size() >= sourceCap(kind)) {
            // Random eviction allowed a cached flower to be evicted and re-discovered
            // immediately, resetting its cooldown. Retain nearby emitters instead;
            // only replace a demonstrably more distant cached source.
            int farthestIndex = -1;
            double farthestDistance = -1;
            for (int i = 0; i < emitters.size(); i++) {
                BlockPos old = emitters.get(i).pos;
                double dist = distanceSquared(old, center);
                if (dist > farthestDistance) {
                    farthestDistance = dist;
                    farthestIndex = i;
                }
            }
            if (farthestIndex < 0 || distanceSquared(pos, center) + 25 >= farthestDistance) return false;
            emitters.remove(farthestIndex);
        }
        Emitter emitter = new Emitter(pos);
        // Stagger first emission so the first flower discovered is not instantly active.
        emitter.nextEmissionTick = ticks + switch (kind) {
            case CANOPY -> random.nextInt(10);
            case PLANT -> 12 + random.nextInt(35);
            case GRASS -> random.nextInt(24);
            default -> 0;
        };
        emitters.add(emitter);
        return true;
    }

    private static void discover(ClientLevel level, BlockPos center, int radius, RandomSource random,
                                 double forwardX, double forwardZ) {
        int dx = random.nextInt(radius * 2 + 1) - radius;
        int dz = random.nextInt(radius * 2 + 1) - radius;
        if (dx * dx + dz * dz > radius * radius) {
            dx /= 2;
            dz /= 2;
        }
        if (dx * forwardX + dz * forwardZ < 0) { dx = -dx; dz = -dz; }
        int x = center.getX() + dx;
        int z = center.getZ() + dz;
        if (!level.hasChunkAt(new BlockPos(x, center.getY(), z))) return;
        int y;
        float roll = random.nextFloat();
        if (roll < 0.60f) {
            y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        } else if (roll < 0.86f) {
            y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1 - random.nextInt(6);
        } else {
            y = center.getY() + random.nextInt(25) - 8;
        }
        if (Math.abs(y - center.getY()) > 24 || level.isOutsideBuildHeight(new BlockPos(x, y, z))) return;
        BlockPos pos = new BlockPos(x, y, z);
        for (int j = 0; j < 3; j++) {
            BlockPos test = j == 0 ? pos : pos.offset(random.nextInt(5) - 2,
                    random.nextInt(5) - 2, random.nextInt(5) - 2);
            if (level.isOutsideBuildHeight(test) || !level.hasChunkAt(test)) continue;
            BlockState state = level.getBlockState(test);
            Kind kind = classify(level, test, state);
            if (kind == Kind.NONE) continue;
            test = plantBase(level, test, state, kind);
            boolean newlyAdded = addSource(level, center, test, kind, random);
            // A discovered flower patch should populate several emitters, not just the first
            // lucky flower hit by a sparse random terrain probe. Only run on a NEW plant.
            if (newlyAdded && kind == Kind.PLANT && neighborhoodSurveys++ < 2)
                discoverPlantNeighbors(level, center, petalRadius, test, random);
            break;
        }
    }

    private static void discoverPlantNeighbors(ClientLevel level, BlockPos center, int radius,
                                               BlockPos origin, RandomSource random) {
        // A 5x5 horizontal neighborhood picks up scattered flower beds (not just adjacent
        // blocks). At most two such surveys are run per tick to cap worst-case work.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx == 0 && dz == 0) continue;
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos test = origin.offset(dx, dy, dz);
                    if (Math.abs(test.getY() - center.getY()) > 24
                            || Math.hypot(test.getX() - center.getX(), test.getZ() - center.getZ()) > radius + 2
                            || level.isOutsideBuildHeight(test) || !level.hasChunkAt(test)) continue;
                    BlockState state = level.getBlockState(test);
                    if (classify(level, test, state) != Kind.PLANT) continue;
                    addSource(level, center, plantBase(level, test, state, Kind.PLANT), Kind.PLANT, random);
                    break;
                }
            }
        }
    }

    private static void prune(ClientLevel level, BlockPos center, int radius, ArrayList<Emitter> found,
                              Kind expected, RandomSource random) {
        found.removeIf(emitter -> {
            BlockPos pos = emitter.pos;
            return horizontalSq(pos, center) > radius * radius
                || Math.abs(pos.getY() - center.getY()) > 26
                || !level.hasChunkAt(pos)
                || classify(level, pos, level.getBlockState(pos)) != expected
                || exposedFace(level, pos, random) == null;
        });
    }

    private static Direction exposedFace(ClientLevel level, BlockPos pos, RandomSource random) {
        int start = random.nextInt(FACES.length);
        for (int i = 0; i < FACES.length; i++) {
            Direction side = FACES[(start + i) % FACES.length];
            BlockPos outside = pos.relative(side);
            if (!level.hasChunkAt(outside)) continue;
            BlockState state = level.getBlockState(outside);
            if (state.isAir() || state.getCollisionShape(level, outside).isEmpty()) return side;
        }
        return null;
    }

    private static float availableWeight(Kind kind) {
        // A category with only one cached flower should not consume the full meadow budget.
        // Full weights are restored when the player is around a healthy source population.
        return switch (kind) {
            case CANOPY -> ParticleWindFilter.shouldSpawnNativeLeaves()
                ? 0.52f * Math.min(1.0f, CANOPY.size() / 18.0f) : 0.0f;
            case PLANT -> 0.25f * Math.min(1.0f, PLANTS.size() / 18.0f);
            case GRASS -> 0.23f * Math.min(1.0f, GRASS.size() / 32.0f);
            default -> 0;
        };
    }

    private static float seasonalFactor(String kind) {
        return seasonalState == null ? 1.0f : SeasonalWindCompat.particleMultiplier(
            seasonalState, kind, ClientWindConfig.SEASONAL_PARTICLES_INTENSITY.get());
    }

    private static void spawnOne(ClientLevel level, BlockPos center,
                                 RandomSource random, boolean sheltered) {
        float wc = availableWeight(Kind.CANOPY) * seasonalFactor("canopy");
        float wp = availableWeight(Kind.PLANT) * seasonalFactor("petal");
        float wg = availableWeight(Kind.GRASS) * seasonalFactor("grass");
        float total = wc + wp + wg;
        if (total <= 0) return;
        float roll = random.nextFloat() * total;
        Kind first = roll < wc ? Kind.CANOPY : roll < wc + wp ? Kind.PLANT : Kind.GRASS;
        // Fallback to other categories when the selected category has no ready source.
        // Never fall back to the same source a second time during this budget attempt.
        if (trySpawn(level, center, first, random, sheltered)) return;
        Kind second = first == Kind.CANOPY
                ? (random.nextFloat() * (wp + wg) < wp ? Kind.PLANT : Kind.GRASS)
                : first == Kind.PLANT
                ? (random.nextFloat() * (wc + wg) < wc ? Kind.CANOPY : Kind.GRASS)
                : (random.nextFloat() * (wc + wp) < wc ? Kind.CANOPY : Kind.PLANT);
        if (trySpawn(level, center, second, random, sheltered)) return;
        Kind third = first != Kind.CANOPY && second != Kind.CANOPY ? Kind.CANOPY
                : first != Kind.PLANT && second != Kind.PLANT ? Kind.PLANT : Kind.GRASS;
        trySpawn(level, center, third, random, sheltered);
    }

    private static int getCursor(Kind kind) {
        return switch (kind) {
            case CANOPY -> canopyCursor;
            case PLANT -> plantCursor;
            case GRASS -> grassCursor;
            default -> 0;
        };
    }

    private static void setCursor(Kind kind, int cursor) {
        switch (kind) {
            case CANOPY -> canopyCursor = cursor;
            case PLANT -> plantCursor = cursor;
            case GRASS -> grassCursor = cursor;
            default -> { }
        }
    }

    private static boolean trySpawn(ClientLevel level, BlockPos center,
                                    Kind kind, RandomSource random, boolean sheltered) {
        if (kind == Kind.CANOPY && !ParticleWindFilter.shouldSpawnNativeLeaves()) return false;
        ArrayList<Emitter> found = sources(kind);
        int count = found.size();
        if (count == 0) return false;
        int cursor = Math.floorMod(getCursor(kind), count);
        int scan = Math.min(SEARCH_LIMIT, count);
        for (int n = 0; n < scan; n++) {
            int index = (cursor + n) % count;
            Emitter emitter = found.get(index);
            if (emitter.nextEmissionTick > ticks) continue;
            BlockPos source = emitter.pos;
            if (horizontalSq(source, center) > range(kind) * range(kind)
                    || !level.hasChunkAt(source)) continue;
            BlockState foliage = level.getBlockState(source);
            if (classify(level, source, foliage) != kind) continue;
            BlockPos emissionPos = source;
            if (kind == Kind.PLANT) {
                // Emit from different segments of a tall plant, while counting the entire
                // cactus/sugar cane column as one physical source with a single cooldown.
                int rise = random.nextInt(4);
                for (int step = 0; step < rise; step++) {
                    BlockPos above = emissionPos.above();
                    if (level.isOutsideBuildHeight(above) || !level.hasChunkAt(above)
                            || level.getBlockState(above).getBlock() != foliage.getBlock()) break;
                    emissionPos = above;
                }
            }
            Direction face = exposedFace(level, emissionPos, random);
            if (face == null && !emissionPos.equals(source)) {
                emissionPos = source;
                face = exposedFace(level, source, random);
            }
            if (face == null) continue;
            double x = emissionPos.getX() + 0.5 + face.getStepX() * 0.58;
            double y = emissionPos.getY() + 0.5 + face.getStepY() * 0.58;
            double z = emissionPos.getZ() + 0.5 + face.getStepZ() * 0.58;
            double a = (random.nextDouble() - 0.5) * 0.78;
            double b = (random.nextDouble() - 0.5) * 0.78;
            if (face.getStepX() != 0) { y += a; z += b; }
            else if (face.getStepY() != 0) { x += a; z += b; }
            else { x += a; y += b; }

            // Query the particle's ACTUAL spawn position, not the center of the
            // source block. Unknown cells (-1) must not be treated as outdoors.
            // This reuses the existing protected shelter cache/queue and budget.
            float exposure = WindShelter.nativeEmitterExposureAt(level, x, y, z);
            if (exposure < 0.0f || (exposure < 0.20f) != sheltered) continue;
            // Only final emission candidates perform a real-world fluid check.
            // The ordinary worker-safe water lookup can initially miss newly
            // submerged blocks, so it isn't safe as an emitter admission test.
            if (ParticleWaterProtection.isSubmergedAtEmitter(level, x, y, z)) continue;

            // Advance fairness cursor and cooldown only for real emissions.
            setCursor(kind, (index + 1) % count);
            int cooldown = switch (kind) {
                case CANOPY -> 12 + random.nextInt(19);
                case PLANT -> 45 + random.nextInt(46);
                case GRASS -> 20 + random.nextInt(25);
                default -> 50;
            };
            float seasonalEmission = seasonalFactor(kind == Kind.CANOPY ? "canopy"
                : kind == Kind.GRASS ? "grass" : "petal");
            // Winter leaf shedding is minimal for deciduous trees; evergreens keep
            // a restrained needle trickle. Never leave sources at zero cooldown.
            if (kind == Kind.CANOPY && LeafParticleTypes.resolve(foliage) == LeafParticleTypes.Type.CONIFER)
                seasonalEmission = Math.max(0.65f, seasonalEmission);
            emitter.nextEmissionTick = ticks + Math.max(6, Math.round(cooldown / seasonalEmission));
            Profile profile = profile(level, emissionPos, foliage);
            int color = emitterColor(level, emissionPos, foliage, kind, profile, random);
            float shade = 0.84f + random.nextFloat() * 0.22f;
            double red = Mth.clamp(((color >> 16) & 255) / 255f * shade, 0.06f, 1f);
            double green = Mth.clamp(((color >> 8) & 255) / 255f * shade, 0.06f, 1f);
            double blue = Mth.clamp((color & 255) / 255f * shade, 0.06f, 1f);
            if (kind == Kind.CANOPY && LeafParticleTypes.resolve(foliage) == LeafParticleTypes.Type.CONIFER) {
                // Evergreen needle shedding is a gentler visual accent. Consume the
                // existing bounded particle slot instead of reallocating it to other sources.
                if (random.nextFloat() < ClientWindConfig.CONIFER_SPAWN_MULTIPLIER.get()) {
                    level.addParticle(ModParticles.WIND_NEEDLES.get(), x, y, z, red, green, blue);
                }
            } else if (kind == Kind.GRASS) {
                level.addParticle(ModParticles.WIND_GRASS.get(), x, y, z, red, green, blue);
            } else if (profile == Profile.FLOWER) {
                if (random.nextFloat() < 0.82f) {
                    level.addParticle(ModParticles.WIND_PETAL.get(), x, y, z, red, green, blue);
                } else {
                    level.addParticle(ModParticles.WIND_GRASS.get(), x, y, z, red * 0.82, green * 1.02, blue * 0.82);
                }
            } else {
                if (random.nextFloat() < 0.62f) {
                    level.addParticle(ModParticles.WIND_GRASS.get(), x, y, z, red, green, blue);
                } else {
                    level.addParticle(ModParticles.WIND_PETAL.get(), x, y, z, red, green, blue);
                }
            }
            return true;
        }
        // A saturated or unreachable group is not retried from the same first few entries.
        setCursor(kind, (cursor + scan) % count);
        return false;
    }

    /** Block tint stays authoritative; untinted foliage uses the cached texture palette. */
    private static int emitterColor(ClientLevel level, BlockPos pos, BlockState state,
                                    Kind kind, Profile profile, RandomSource random) {
        if (kind == Kind.CANOPY) {
            return WindFoliageColorCache.leafColor(state, level, pos, random,
                ClientWindConfig.LEAF_TEXTURE_COLORS.get());
        }
        int color = Minecraft.getInstance().getBlockColors().getColor(state, level, pos, 0);
        if (color != -1) return color & 0xFFFFFF;
        if (ClientWindConfig.LEAF_TEXTURE_COLORS.get()) {
            int textureColor = WindFoliageColorCache.colorFor(state, level, pos, random,
                profile == Profile.FLOWER || profile == Profile.FOLIAGE);
            if (textureColor != -1) return textureColor;
        }
        if (profile == Profile.FLOWER || profile == Profile.FOLIAGE) {
            String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
            if (name.contains("poppy") || name.contains("rose") || name.contains("red_") || name.contains("crimson")) return 0xDF414A;
            if (name.contains("dandelion") || name.contains("sunflower") || name.contains("yellow")) return 0xF0C44D;
            if (name.contains("orange") || name.contains("torchflower")) return 0xEC914D;
            if (name.contains("cornflower") || name.contains("blue_orchid") || name.contains("blue_")) return 0x548DDB;
            if (name.contains("allium") || name.contains("lilac") || name.contains("purple") || name.contains("lavender")) return 0xB17AD0;
            if (name.contains("pink") || name.contains("peony") || name.contains("cherry")) return 0xECA0BB;
            if (name.contains("white") || name.contains("oxeye") || name.contains("lily_of_the_valley")) return 0xEAEDE0;
        }
        return state.getMapColor(level, pos).col & 0xFFFFFF;
    }
}
