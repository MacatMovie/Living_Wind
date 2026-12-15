package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.api.ParticleWindApi;
import com.macatmovie.livingwind.client.access.WindParticleAccess;
import com.macatmovie.livingwind.client.ScorchfulDustCompat;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public final class ParticleWindFilter {
    private static final Identifier AMBIENT_PIXEL_ID = LivingWind.id("ambient_pixel");
    private static final Identifier WIND_LEAF_ID = LivingWind.id("wind_leaf");
    private static final Identifier WIND_STREAK_ID = LivingWind.id("wind_streak");
    private static final Identifier WIND_NEEDLES_ID = LivingWind.id("wind_needles");
    private static final Identifier WIND_GRASS_ID = LivingWind.id("wind_grass");
    private static final Identifier WIND_PETAL_ID = LivingWind.id("wind_petal");
    private static final Identifier VANILLA_BLOCK_FRAGMENT_ID = Identifier.fromNamespaceAndPath("minecraft", "block");
    private static final TagKey<net.minecraft.core.particles.ParticleType<?>> WIND_IMMUNE_TAG =
        TagKey.create(Registries.PARTICLE_TYPE, LivingWind.id("wind_immune"));
    private static final Identifier ATMOSPHERICS_STREAK_ID = Identifier.fromNamespaceAndPath("atmospherics", "wind_streak");
    private static final Identifier ATMOSPHERICS_STRONG_STREAK_ID = Identifier.fromNamespaceAndPath("atmospherics", "strong_wind_streak");
    private static final Identifier PRETTY_RAIN_RAIN_ID = Identifier.fromNamespaceAndPath("particlerain", "rain");
    private static final Identifier PRETTY_RAIN_DUST_ID = Identifier.fromNamespaceAndPath("particlerain", "dust");
    private static final Identifier PRETTY_RAIN_DUST_MOTE_ID = Identifier.fromNamespaceAndPath("particlerain", "dust_mote");
    private static final Identifier PRETTY_RAIN_SHRUB_ID = Identifier.fromNamespaceAndPath("particlerain", "shrub");

    private static volatile Set<Identifier> ids = Set.of();
    private static volatile Map<Identifier, Float> responseMultipliers = Map.of();
    private static volatile boolean enabled = true;
    private static volatile float force = 0.12f;
    private static volatile boolean prettyRainCompat = true;
    private static volatile boolean particleRainCompat = true;
    private static volatile boolean biomeParticleWeatherCompat = true;
    private static volatile boolean scorchfulDustCompat = true;
    private static volatile float scorchfulDustMultiplier = 1.0f;
    private static volatile float biomeParticleWeatherMultiplier = 1.0f;
    private static volatile float particleRainWindMultiplier = 0.55f;
    private static volatile float prettyRainWindMultiplier = 0.55f;
    private static final Identifier PARTICULAR_LEAVES_MARKER = Identifier.fromNamespaceAndPath("particular", "oak_leaf");
    private static final Identifier FALLING_LEAVES_PLUS_MARKER = Identifier.fromNamespaceAndPath("fallingleavesplus", "falling_leaves");
    private static volatile boolean fallingLeavesPlusInstalled;
    private static volatile boolean eclipticLeavesInstalled;
    private static volatile boolean particularInstalled;
    private static volatile boolean particularLeavesCompat = true;
    private static volatile float particularLeafMinDensity = 0.15f;
    private static volatile float particularLeafMaxDensity = 3.0f;
    private static volatile float particularLeafFullWind = 1.20f;
    private static volatile float ambientWindResponseScale = 2.0f;
    private static volatile float ambientLiftMultiplier = 1.0f;
    private static volatile float ambientSwayMultiplier = 1.0f;

    /** UI scale 1.0 is calibrated to the old user-tuned 3.0 value; current default is 2.0. */
    private static final float AMBIENT_RESPONSE_BASELINE = 3.0f;

    private ParticleWindFilter() {}

    /**
     * One-time cleanup: the previous multiplier editor could persist untouched 0.3x
     * Streams Reflowing defaults as if they were deliberate user overrides.
     * Migrate those exact stale values once, preserving all other custom values.
     * After migration users can explicitly select 0.3x again if they wish.
     */
    public static void migrateLegacyStreamsDefaults() {
        if (ClientWindConfig.STREAMS_REFLOWING_DEFAULTS_MIGRATED.get()) return;
        List<String> kept = new ArrayList<>();
        boolean changed = false;
        for (String raw : ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.get()) {
            int eq = raw.lastIndexOf('=');
            if (eq > 0 && BuiltinParticleResponseMultipliers.isLegacyStreamsDefault(
                    raw.substring(0, eq).trim(), raw.substring(eq + 1).trim())) {
                changed = true;
            } else {
                kept.add(raw);
            }
        }
        if (changed) {
            ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.set(kept);
            ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.save();
        }
        ClientWindConfig.STREAMS_REFLOWING_DEFAULTS_MIGRATED.set(true);
        ClientWindConfig.STREAMS_REFLOWING_DEFAULTS_MIGRATED.save();
    }

    // Called only on the normal client thread. The particle hook sees immutable published snapshots.
    public static void refresh() {
        migrateLegacyStreamsDefaults();
        enabled = ClientWindConfig.AFFECT_EXISTING_PARTICLES.get();
        force = ClientWindConfig.PARTICLE_WIND_FORCE.get().floatValue();
        prettyRainCompat = ClientWindConfig.PRETTY_RAIN_COMPAT.get();
        particleRainCompat = ClientWindConfig.PARTICLE_RAIN_COMPAT.get();
        biomeParticleWeatherCompat = ClientWindConfig.BIOME_PARTICLE_WEATHER_COMPAT.get();
        scorchfulDustCompat = ClientWindConfig.SCORCHFUL_DUST_COMPAT.get();
        scorchfulDustMultiplier = ClientWindConfig.SCORCHFUL_DUST_MULTIPLIER.get().floatValue();
        biomeParticleWeatherMultiplier = ClientWindConfig.BIOME_PARTICLE_WEATHER_MULTIPLIER.get().floatValue();
        particleRainWindMultiplier = ClientWindConfig.PARTICLE_RAIN_WIND_MULTIPLIER.get().floatValue();
        prettyRainWindMultiplier = ClientWindConfig.PRETTY_RAIN_WIND_MULTIPLIER.get().floatValue();
        fallingLeavesPlusInstalled = BuiltInRegistries.PARTICLE_TYPE.containsKey(FALLING_LEAVES_PLUS_MARKER);
        eclipticLeavesInstalled = BuiltInRegistries.PARTICLE_TYPE.containsKey(Identifier.parse("eclipticseasons:fallen_leaves"));
        // Avoid repeated registry lookups while sampling canopy emitters each tick.
        particularInstalled = BuiltInRegistries.PARTICLE_TYPE.containsKey(PARTICULAR_LEAVES_MARKER);
        particularLeavesCompat = ClientWindConfig.PARTICULAR_FALLING_LEAVES_COMPAT.get();
        particularLeafMinDensity = ClientWindConfig.PARTICULAR_LEAF_MIN_DENSITY.get().floatValue();
        particularLeafMaxDensity = ClientWindConfig.PARTICULAR_LEAF_MAX_DENSITY.get().floatValue();
        particularLeafFullWind = ClientWindConfig.PARTICULAR_LEAF_FULL_WIND_STRENGTH.get().floatValue();
        ambientWindResponseScale = ClientWindConfig.AMBIENT_WIND_RESPONSE_SCALE.get().floatValue();
        ambientLiftMultiplier = ClientWindConfig.AMBIENT_LIFT_MULTIPLIER.get().floatValue();
        ambientSwayMultiplier = ClientWindConfig.AMBIENT_SWAY_MULTIPLIER.get().floatValue();

        Set<Identifier> next = new HashSet<>();
        for (String raw : ClientWindConfig.PARTICLE_FILTER.get()) {
            Identifier id = Identifier.tryParse(raw);
            if (id != null) next.add(id);
        }
        // Built-ins and user additions always form a blacklist. This is cached once
        // on config refresh, never per particle tick.
        {
            Set<String> exceptions = new HashSet<>(ClientWindConfig.BUILTIN_BLACKLIST_EXCEPTIONS.get());
            for (String raw : BuiltinParticleBlacklist.installedIds()) {
                if (exceptions.contains(raw)) continue;
                Identifier id = Identifier.tryParse(raw);
                if (id != null) next.add(id);
            }
        }
        ids = Set.copyOf(next);

        // Publish immutable built-ins plus user overrides. The built-in fallback also
        // covers worlds with a pre-existing config that predates these defaults.
        Map<Identifier, Float> nextResponses = new HashMap<>(BuiltinParticleResponseMultipliers.DEFAULTS);
        for (String raw : ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.get()) {
            int eq = raw.lastIndexOf('=');
            if (eq <= 0 || eq >= raw.length() - 1) continue;
            Identifier id = Identifier.tryParse(raw.substring(0, eq).trim());
            if (id == null) continue;
            try {
                float multiplier = Float.parseFloat(raw.substring(eq + 1).trim());
                if (Float.isFinite(multiplier)) {
                    nextResponses.put(id, Math.clamp(multiplier, 0.0f, 10.0f));
                }
            } catch (NumberFormatException ignored) {
            }
        }
        responseMultipliers = Map.copyOf(nextResponses);
    }

    /**
     * Lets Living Wind supply the ONLY particle wind when Dynamic Surroundings is installed.
     * Disabling Living Wind's generic particle wind restores DS's own wind normally.
     * This is separate from the user's Dynamic Surroundings *audio* selection.
     */
    public static boolean controlsDynamicSurroundingsParticleWind() {
        return enabled && ClientWindState.hasServerState();
    }

    /** Respect user particle filters, immune registrations and disabled particle wind. */
    public static boolean allowsJneSteering(@Nullable Identifier id, @Nullable Particle particle) {
        if (!enabled || !JadensNetherExpansionParticleCompat.isJneAtmosphericParticle(id)
                || BuiltinParticleClassBlacklist.contains(particle)
                || ParticleWindApi.isRuntimeImmune(id) || ParticleWindApi.isRuntimeImmune(particle)
                || isTaggedImmune(id)) return false;
        return passesConfiguredFilter(id);
    }

    /** Optional Atmospherics dust steering honors the same blacklist, API and tags. */
    public static boolean allowsAtmosphericsDustSteering(@Nullable Identifier id, @Nullable Particle particle) {
        return enabled && AtmosphericsDustCompat.isDustParticle(id)
            && !BuiltinParticleClassBlacklist.contains(particle)
            && !ParticleWindApi.isRuntimeImmune(id) && !ParticleWindApi.isRuntimeImmune(particle)
            && !isTaggedImmune(id) && passesConfiguredFilter(id);
    }

    /** Dedicated BPW movement replaces its horizontal argument instead of stacking generic wind. */
    public static boolean allowsBiomeParticleWeatherSteering(@Nullable Identifier id, @Nullable Particle particle) {
        return enabled && biomeParticleWeatherCompat && ClientWindState.hasServerState()
            && !ClientWindState.dimensionWindDisabled()
            && BiomeParticleWeatherWindCompat.isWeatherParticle(id)
            && particle != null
            && !BuiltinParticleClassBlacklist.contains(particle)
            && !ParticleWindApi.isRuntimeImmune(id) && !ParticleWindApi.isRuntimeImmune(particle)
            && !isTaggedImmune(id) && passesConfiguredFilter(id);
    }

    /** Scorchful's scale-10 storm dust, not its scale-1 Heat Vision burst. */
    public static boolean isScorchfulStormParticleOptions(
            net.minecraft.core.particles.ParticleOptions options, @Nullable Identifier id) {
        return ScorchfulDustCompat.isSandstormDust(id)
            && options instanceof net.minecraft.core.particles.ScalableParticleOptionsBase dust
            && dust.getScale() >= 2.5f;
    }

    /** Scorchful sandstorm dust receives a single, optional wind source. */
    public static boolean allowsScorchfulDustSteering(@Nullable Identifier id, @Nullable Particle particle) {
        return enabled && scorchfulDustCompat && ClientWindState.hasServerState()
            && !ClientWindState.dimensionWindDisabled()
            && ScorchfulDustCompat.isSandstormDust(id)
            && particle != null && !BuiltinParticleClassBlacklist.contains(particle)
            && !ParticleWindApi.isRuntimeImmune(id) && !ParticleWindApi.isRuntimeImmune(particle)
            && !isTaggedImmune(id) && passesConfiguredFilter(id);
    }

    public static float scorchfulDustMultiplier() {
        return scorchfulDustMultiplier;
    }

    public static float biomeParticleWeatherMultiplier() {
        return biomeParticleWeatherMultiplier;
    }

    /** Honor entries in the existing particle wind response multiplier editor. */
    public static float biomeParticleWeatherParticleResponse(@Nullable Identifier id) {
        return customResponse(id);
    }

    /** Shared response map, including user overrides, for capped SkyLands clouds. */
    public static float skylandsParticleResponse(@Nullable Identifier id) {
        return customResponse(id);
    }

    /** The Beyond's custom wind streak is handled directly at the end of its move(). */
    public static boolean allowsBeyondWindSteering(@Nullable Particle particle) {
        Identifier id = Identifier.fromNamespaceAndPath("the_beyond", "wind");
        return enabled && ClientWindState.hasServerState()
            && !BuiltinParticleClassBlacklist.contains(particle)
            && !ParticleWindApi.isRuntimeImmune(id) && !ParticleWindApi.isRuntimeImmune(particle)
            && !isTaggedImmune(id) && passesConfiguredFilter(id);
    }

    public static boolean shouldAffect(@Nullable Identifier id, @Nullable Particle particle) {
        if (!enabled) return false;
        if (particle instanceof WindParticleAccess access && access.livingwind$isSkylandsSourceAnchored()) return false;
        // Dedicated BPW directional movement is applied in Particle.move. Even when
        // disabled, never superimpose generic Living Wind on its hardcoded weather motion.
        if (BiomeParticleWeatherWindCompat.isWeatherParticle(id)) return false;
        // Scorchful dust uses its own fixed native X-axis drift. A dedicated
        // optional hook replaces that drift; generic wind would double it.
        if (ScorchfulDustCompat.isSandstormDust(id)) return false;
        // The Beyond wind sprite is steered at its own velocity routine. Never
        // add the generic movement force as a second wind source.
        if (id != null && "the_beyond".equals(id.getNamespace()) && "wind".equals(id.getPath())) return false;
        // JNE's self-propelled glacier particles have a replacement movement path.
        // Never add generic wind on top, even when the user excludes that special path.
        if (JadensNetherExpansionParticleCompat.isJneAtmosphericParticle(id)) return false;
        // Atmospherics dust already has wind velocity; its special movement path
        // replaces it instead of accumulating a second wind push.
        if (AtmosphericsDustCompat.isDustParticle(id)) return false;
        // A few visual-effect mods (including Visuality 3.x) use their own particle
        // registry or directly add particle instances, so an ID blacklist alone
        // cannot catch them. Uses a class-name cache; no optional mod is loaded.
        if (BuiltinParticleClassBlacklist.contains(particle)) return false;
        // Grassier Grass creates its own detached grass blade particles directly,
        // without an ID. Their direction and glide already come from the shared
        // shader wind. Never add generic particle drift on top (even if the
        // Grassier Grass integration is switched off).
        if (particle != null && particle.getClass().getName().equals(
                "com.leonardoinc22.shortgrass.client.render.GrassBladeParticle")) return false;
        // Official Particle Rain 4.x drives its weather particles through its own wind manager.
        // Never apply a second generic push, whether the optional integration is on or off.
        // Most of its v4 effects are directly constructed, so their particle IDs are unavailable.
        if (particle != null && particle.getClass().getName().startsWith("pigcart.particlerain.particle.")) return false;
        // ParticleEngine#createParticle normally supplies an ID via our mixin. However,
        // Minecraft creates some hit/breaking block fragments as TerrainParticle directly,
        // bypassing that method. Treat those untyped fragments as minecraft:block so the
        // normal blacklist (including built-ins and user additions) applies to them.
        // This is a cheap class check, not a block/world lookup.
        if (id == null && particle instanceof TerrainParticle) id = VANILLA_BLOCK_FRAGMENT_ID;
        if (ParticleWindApi.isRuntimeImmune(id) || ParticleWindApi.isRuntimeImmune(particle) || isTaggedImmune(id)) return false;
        // Living Wind's own mote continuously steers itself; applying this generic hook as well
        // would double the force. Pretty Rain rain/sand have dedicated velocity compatibility,
        // while its rolling shrub/tumbleweed keeps its own speed and only borrows wind direction.
        // Every native foliage particle steers itself, including the new
        // conifer needles. Generic wind here would add a SECOND full-strength
        // push on top of the specially tuned needle movement.
        if (isAtmosphericsStreak(id)) return false;
        if (WIND_STREAK_ID.equals(id) || AMBIENT_PIXEL_ID.equals(id) || WIND_LEAF_ID.equals(id) || WIND_NEEDLES_ID.equals(id) || WIND_GRASS_ID.equals(id) || WIND_PETAL_ID.equals(id) || usesPrettyRainVelocityCompat(id) || usesPrettyRainDirectionOnlyCompat(id)) return false;
        return passesConfiguredFilter(id);
    }

    /** Both regular and storm-strength streaks use the same self-steering particle class. */
    public static boolean isAtmosphericsStreak(@Nullable Identifier id) {
        return ATMOSPHERICS_STREAK_ID.equals(id) || ATMOSPHERICS_STRONG_STREAK_ID.equals(id);
    }

    /** Route a specific streak through direction-only compatibility, respecting its filter entry. */
    public static boolean usesAtmosphericsStreakCompat(@Nullable Identifier id) {
        return enabled && isAtmosphericsStreak(id) && passesConfiguredFilter(id);
    }

    public static boolean usesPrettyRainVelocityCompat(@Nullable Identifier id) {
        if (!enabled || !prettyRainCompat || id == null || !passesConfiguredFilter(id)) return false;
        return PRETTY_RAIN_RAIN_ID.equals(id) || PRETTY_RAIN_DUST_ID.equals(id) || PRETTY_RAIN_DUST_MOTE_ID.equals(id);
    }

    /**
     * Particle Rain 3.x snow initializes a fixed +X/+Z velocity and never
     * queries its successor's WindManager (which exists only in v4.x).
     * The type AND concrete class ensure we do not compete with v4 wind.
     */
    public static boolean usesLegacyParticleRainSnowCompat(@Nullable Identifier id, @Nullable Particle particle) {
        return enabled && particleRainCompat && ClientWindState.hasServerState()
            && !ClientWindState.dimensionWindDisabled()
            && id != null && "particlerain".equals(id.getNamespace())
            && "snow".equals(id.getPath())
            && particle != null && "pigcart.particlerain.particle.SnowParticle".equals(particle.getClass().getName())
            && !BuiltinParticleClassBlacklist.contains(particle)
            && !ParticleWindApi.isRuntimeImmune(id) && !ParticleWindApi.isRuntimeImmune(particle)
            && !isTaggedImmune(id) && passesConfiguredFilter(id);
    }

    /** Original Particle Rain snow uses constant horizontal velocity, not cumulative acceleration. */
    public static double legacyParticleRainSnowVelocityX(double x, double y, double z) {
        float strength = ClientWindState.strengthAt(x, y, z);
        float exposure = ParticleWaterProtection.isSubmerged(x, y, z) ? 0.0f : WindShelter.weatherExposureAt(x, y, z);
        double drift = WindMath.windX(strength, ClientWindState.directionDegrees())
            * 0.15 * particleRainWindMultiplier * exposure;
        return cardinalSafe(drift, ClientWindState.directionDegrees(), true);
    }

    public static double legacyParticleRainSnowVelocityZ(double x, double y, double z) {
        float strength = ClientWindState.strengthAt(x, y, z);
        float exposure = ParticleWaterProtection.isSubmerged(x, y, z) ? 0.0f : WindShelter.weatherExposureAt(x, y, z);
        double drift = WindMath.windZ(strength, ClientWindState.directionDegrees())
            * 0.15 * particleRainWindMultiplier * exposure;
        return cardinalSafe(drift, ClientWindState.directionDegrees(), false);
    }

    public static boolean isPrettyRainSand(@Nullable Identifier id) {
        return PRETTY_RAIN_DUST_ID.equals(id) || PRETTY_RAIN_DUST_MOTE_ID.equals(id);
    }

    public static boolean usesPrettyRainDirectionOnlyCompat(@Nullable Identifier id) {
        if (!enabled || !prettyRainCompat || id == null || !passesConfiguredFilter(id)) return false;
        return PRETTY_RAIN_SHRUB_ID.equals(id);
    }

    /**
     * Reorients a Pretty Rain shrub/tumbleweed to Living Wind while preserving the particle's
     * existing horizontal speed. This deliberately ignores wind strength: Pretty Rain remains
     * responsible for how fast the shrub rolls, bounces and slows; Living Wind only supplies
     * the horizontal direction.
     */
    public static void orientPrettyRainDirectionOnly(WindParticleAccess access) {
        if (ParticleWaterProtection.isSubmerged(access.livingwind$getPositionX(),
                access.livingwind$getPositionY(), access.livingwind$getPositionZ())
            || WindShelter.weatherExposureAt(access.livingwind$getPositionX(),
                access.livingwind$getPositionY(), access.livingwind$getPositionZ()) <= 0.01f) return;
        double originalX = access.livingwind$getVelocityX();
        double originalZ = access.livingwind$getVelocityZ();
        double speed = Math.hypot(originalX, originalZ);
        if (speed < 1.0e-7) return;

        double radians = Math.toRadians(ClientWindState.directionDegrees());
        double x = -Math.sin(radians) * speed;
        double z =  Math.cos(radians) * speed;

        // Pretty Rain's shrub currently removes itself if either horizontal coordinate does not
        // change for a tick. Avoid exact zero at cardinal directions without perceptibly changing
        // its direction or total speed.
        final double minComponent = Math.min(1.0e-4, speed * 0.001);
        if (Math.abs(x) < minComponent) x = Math.copySign(minComponent, x == 0.0 ? 1.0 : x);
        if (Math.abs(z) < minComponent) z = Math.copySign(minComponent, z == 0.0 ? 1.0 : z);

        double adjusted = Math.hypot(x, z);
        if (adjusted > 1.0e-7) {
            double scale = speed / adjusted;
            x *= scale;
            z *= scale;
        }
        access.livingwind$setHorizontalVelocity(x, z);
    }

    private static boolean isTaggedImmune(@Nullable Identifier id) {
        if (id == null) return false;
        var type = BuiltInRegistries.PARTICLE_TYPE.get(id);
        return type.map(holder -> holder.is(WIND_IMMUNE_TAG)).orElse(false);
    }

    private static boolean passesConfiguredFilter(@Nullable Identifier id) {
        return id == null || !ids.contains(id);
    }

    /** Internal movement multiplier. UI scale 1.0 intentionally equals the previous hand-tuned 3.0. */
    public static float ambientWindResponseMultiplier() {
        return AMBIENT_RESPONSE_BASELINE * ambientWindResponseScale;
    }

    /** User-facing ambient response scale shown in config/debug. */
    public static float ambientWindResponseScale() {
        return ambientWindResponseScale;
    }

    public static float ambientLiftMultiplier() {
        return ambientLiftMultiplier;
    }

    public static float ambientSwayMultiplier() {
        return ambientSwayMultiplier;
    }

    /**
     * Official Particle Rain 4.x uses *cumulative* wind acceleration, not Pretty Rain's
     * direct per-tick horizontal velocity. Feed its WindManager a small force vector
     * matching the newer integration's physical units; never reuse the 0.55 velocity.
     * Called from Particle Rain's optional getWind hook, including async particle workers.
     */
    public static boolean drivesOfficialParticleRain() {
        return enabled && particleRainCompat && ClientWindState.hasServerState();
    }

    public static org.joml.Vector3f officialParticleRainWind(double x, double y, double z) {
        // The same cache-only shelter and water lookups used by the generic particle path.
        if (ParticleWaterProtection.isSubmerged(x, y, z)) return new org.joml.Vector3f();
        final float exposure = WindShelter.weatherExposureAt(x, y, z);
        // Particle Rain v4's built-in getWind peaks around 0.06 at default settings.
        // It is integrated over particle lifetime by the mod's own WindManager.
        final float scale = 0.03f * (particleRainWindMultiplier / 0.55f) * exposure;
        return new org.joml.Vector3f(
            ClientWindState.altitudeWindX() * scale,
            0.0f,
            ClientWindState.altitudeWindZ() * scale
        );
    }

    public static double prettyRainVelocityX(double x, double y, double z) {
        float exposure = WindShelter.weatherExposureAt(x, y, z);
        if (exposure <= 0.0f) return 0.0; // No fake cardinal-axis motion in sheltered caves.
        return cardinalSafe(ClientWindState.altitudeWindX() * exposure * prettyRainWindMultiplier, ClientWindState.directionDegrees(), true);
    }

    public static double prettyRainVelocityZ(double x, double y, double z) {
        float exposure = WindShelter.weatherExposureAt(x, y, z);
        if (exposure <= 0.0f) return 0.0;
        return cardinalSafe(ClientWindState.altitudeWindZ() * exposure * prettyRainWindMultiplier, ClientWindState.directionDegrees(), false);
    }

    private static double cardinalSafe(double velocity, float direction, boolean xAxis) {
        // Pretty Rain currently treats an exactly unchanged X or Z coordinate as an obstruction.
        // Avoid exact zero at cardinal wind angles while keeping the visual result indistinguishable.
        if (Math.abs(velocity) >= 0.0001) return velocity;
        double radians = Math.toRadians(direction);
        double signSource = xAxis ? -Math.sin(radians) : Math.cos(radians);
        return Math.copySign(0.0001, signSource == 0.0 ? 1.0 : signSource);
    }

    public static float offsetX(@Nullable Identifier id, @Nullable Particle particle) {
        id = StreamsReflowingParticleIds.resolve(id, particle);
        float localStrength = particle instanceof WindParticleAccess access
            ? ClientWindState.particleStrengthAt(access.livingwind$getPositionX(), access.livingwind$getPositionZ())
            : ClientWindState.altitudeStrength();
        if (!shouldAffect(id, particle) || localStrength < 0.001f
                || isSubmerged(particle)) return 0.0f;
        float localExposure = exposure(particle, id);
        return WindMath.windX(localStrength, ClientWindState.directionDegrees()) * localExposure * force
            * response(id) * customResponse(id) * highWindVisualMultiplier(localStrength)
            * (id == null && particle instanceof com.macatmovie.livingwind.client.instrument.ConfettiParticle paper ? paper.windResponse() : 1F);
    }

    public static float offsetZ(@Nullable Identifier id, @Nullable Particle particle) {
        id = StreamsReflowingParticleIds.resolve(id, particle);
        float localStrength = particle instanceof WindParticleAccess access
            ? ClientWindState.particleStrengthAt(access.livingwind$getPositionX(), access.livingwind$getPositionZ())
            : ClientWindState.altitudeStrength();
        if (!shouldAffect(id, particle) || localStrength < 0.001f
                || isSubmerged(particle)) return 0.0f;
        return WindMath.windZ(localStrength, ClientWindState.directionDegrees()) * exposure(particle, id) * force
            * response(id) * customResponse(id) * highWindVisualMultiplier(localStrength)
            * (id == null && particle instanceof com.macatmovie.livingwind.client.instrument.ConfettiParticle paper ? paper.windResponse() : 1F);
    }

    private static boolean isSubmerged(@Nullable Particle particle) {
        if (!(particle instanceof WindParticleAccess access)) return false;
        return ParticleWaterProtection.isSubmerged(
            access.livingwind$getPositionX(), access.livingwind$getPositionY(), access.livingwind$getPositionZ());
    }

    /**
     * A linear force made the old defaults too visually similar across moderate and storm wind.
     * This curve keeps light wind restrained but lets the upper end become progressively obvious.
     */
    private static float exposure(@Nullable Particle particle, @Nullable Identifier id) {
        if (!(particle instanceof WindParticleAccess access)) return 1.0f;
        final double x = access.livingwind$getPositionX();
        final double y = access.livingwind$getPositionY();
        final double z = access.livingwind$getPositionZ();
        final int now = WindShelter.shelterTick();
        float memo = access.livingwind$cachedExposure(now, x, y, z);
        if (!Float.isNaN(memo)) return memo;
        // A cache MISS is not evidence of wind. Keep a particle's last CONFIRMED
        // sheltered state through a tiny gap as it crosses exact-block cache cells.
        // Direct measurements of full outdoor exposure always take effect immediately.
        final float measured = WindShelter.trackedParticleExposureAt(x, y, z);
        final int bx = Mth.floor(x), by = Mth.floor(y), bz = Mth.floor(z);
        if (measured >= 0.0f && measured < 0.20f) {
            access.livingwind$rememberSheltered(now, bx, by, bz);
        }
        float effective = ParticleShelterContinuity.resolve(
            measured, now, access.livingwind$getLastShelteredTick(),
            bx, by, bz,
            access.livingwind$getLastShelteredX(),
            access.livingwind$getLastShelteredY(),
            access.livingwind$getLastShelteredZ());
        // Exact shelter measurements remain unchanged, but an airborne particle
        // gradually loses/regains wind movement as it crosses a wall or overhang.
        float visualExposure = access.livingwind$easeExposure(effective, now);
        access.livingwind$storeExposure(now, x, y, z, visualExposure);
        return visualExposure;
    }

    private static float highWindVisualMultiplier(float localStrength) {
        float strength = Math.clamp(localStrength, 0.0f, 1.6f);
        return (0.55f + strength * 0.95f) * WindMath.visualDriftBoost(localStrength);
    }

    private static float response(@Nullable Identifier id) {
        if (id == null) return 0.70f;
        String p = id.getPath();
        if (p.contains("smoke") || p.contains("ash") || p.contains("spore") ||
            p.contains("flame") || p.contains("snow") || p.contains("cherry")) return 1.25f;
        if (p.equals("block") || p.contains("dust") || p.contains("falling")) return 0.95f;
        return 0.70f;
    }

    private static float customResponse(@Nullable Identifier id) {
        if (id == null) return 1.0f;
        return responseMultipliers.getOrDefault(id, 1.0f);
    }

    private static boolean replacesCanopyLeaves() {
        return ClientWindState.hasServerState() && !ClientWindState.dimensionWindDisabled()
            && ClientWindConfig.LEAF_PARTICLES_ENABLED.get();
    }

    public static boolean isFallingLeavesPlusClass(@Nullable Particle particle) {
        if (particle == null) return false;
        String name = particle.getClass().getName();
        return name.equals("fuzs.fallingleavesplus.common.client.particle.CustomFallingLeavesParticle")
            || name.equals("fuzs.fallingleavesplus.common.client.particle.TerrainFallingLeavesParticle");
    }

    public static boolean shouldSpawnParticularLeaves() {
        return !replacesCanopyLeaves() || ClientWindConfig.FALLING_LEAVES_SOURCE.get() != ClientWindConfig.FallingLeavesSource.LIVING_WIND;
    }

    /** These are the three dedicated particle types used for leaves, debris and winter snowflakes. */
    public static boolean isFallingLeavesPlusParticle(@Nullable Identifier id) {
        if (id == null || !"fallingleavesplus".equals(id.getNamespace())) return false;
        return switch (id.getPath()) {
            case "falling_leaves", "terrain_leaves", "falling_snowflake" -> true;
            default -> false;
        };
    }

    public static boolean shouldSpawnFallingLeavesPlusLeaves() {
        // Callers already know that this is a Falling Leaves Plus particle/emitter.
        // Do not let the cached registry-presence check accidentally override the chosen source.
        return !replacesCanopyLeaves()
            || ClientWindConfig.FALLING_LEAVES_PLUS_SOURCE.get() != ClientWindConfig.FallingLeavesPlusSource.LIVING_WIND;
    }

    /** Do not suppress the other mod's wind unless we can actually substitute our own. */
    public static boolean controlsFallingLeavesPlusWind(@Nullable Identifier id, @Nullable Particle particle) {
        return ClientWindConfig.FALLING_LEAVES_PLUS_WIND_COMPAT.get() && ClientWindState.hasServerState()
            && !ClientWindState.dimensionWindDisabled()
            && isFallingLeavesPlusParticle(id) && shouldAffect(id, particle);
    }

    public static boolean shouldSpawnEclipticLeaves() {
        return !replacesCanopyLeaves() || ClientWindConfig.ECLIPTIC_LEAVES_SOURCE.get() != ClientWindConfig.EclipticLeavesSource.LIVING_WIND;
    }

    /** Vanilla falling foliage IDs only; never block ordinary block fragments or spore particles. */
    public static boolean isVanillaLeaf(@Nullable Identifier id) {
        if (id == null || !"minecraft".equals(id.getNamespace())) return false;
        return switch (id.getPath()) {
            case "cherry_leaves", "pale_oak_leaves", "tinted_leaves",
                 "red_poplar_leaves", "orange_poplar_leaves", "yellow_poplar_leaves" -> true;
            default -> false;
        };
    }

    public static boolean shouldSpawnVanillaLeaves() {
        return !replacesCanopyLeaves()
            || ClientWindConfig.VANILLA_LEAVES_SOURCE.get() != ClientWindConfig.VanillaLeavesSource.LIVING_WIND;
    }

    /** Blend into a bounded horizontal wind velocity, rather than stacking a full offset on every move. */
    public static double steerVanillaLeaf(@Nullable Identifier id, Particle particle,
            double movement, boolean xAxis, int moves) {
        if (!ClientWindConfig.VANILLA_LEAVES_WIND_COMPAT.get()
                || !ClientWindState.hasServerState() || ClientWindState.dimensionWindDisabled()) return movement;
        double wx = offsetX(id, particle);
        double wz = offsetZ(id, particle);
        double magnitude = Math.hypot(wx, wz);
        if (magnitude < 0.00001 || !Double.isFinite(magnitude)) return movement;
        // Avoid a large horizontal shove while a particle is still emerging from its canopy.
        double ramp = Math.min(1.0, moves / 12.0);
        double scale = Math.min(1.0, 0.10 / magnitude);
        double blend = 0.24 * ramp * Math.min(1.0, magnitude / 0.025);
        double target = (xAxis ? wx : wz) * scale;
        return movement + (target - movement) * blend;
    }

    public static boolean shouldSpawnNativeLeaves() {
        // Each provider can independently select its own falling leaves. If a selected
        // optional provider is missing, keep native leaves as a safe fallback.
        boolean particularAllowsNative = ClientWindConfig.FALLING_LEAVES_SOURCE.get() != ClientWindConfig.FallingLeavesSource.PARTICULAR || !particularInstalled;
        boolean eclipticAllowsNative = ClientWindConfig.ECLIPTIC_LEAVES_SOURCE.get() != ClientWindConfig.EclipticLeavesSource.ECLIPTIC_SEASONS || !eclipticLeavesInstalled;
        boolean fallingLeavesPlusAllowsNative = ClientWindConfig.FALLING_LEAVES_PLUS_SOURCE.get() != ClientWindConfig.FallingLeavesPlusSource.FALLING_LEAVES_PLUS || !fallingLeavesPlusInstalled;
        return ClientWindConfig.VANILLA_LEAVES_SOURCE.get() != ClientWindConfig.VanillaLeavesSource.VANILLA
            && particularAllowsNative && eclipticAllowsNative && fallingLeavesPlusAllowsNative;
    }

    /** Particular Reforged currently registers all falling-leaf particle IDs under particular:*_leaf. */
    public static boolean isParticularLeaf(@Nullable Identifier id) {
        return id != null && "particular".equals(id.getNamespace()) && id.getPath().endsWith("_leaf");
    }

    /**
     * Expected Particular leaf count per original Particular spawn attempt. The curve is deliberately
     * below 1 in weak air and rises non-linearly toward the configured maximum in gusty/strong wind.
     * Altitude-adjusted atmospheric wind is used rather than player shelter, because leaves outdoors
     * should still shed while the player watches from under cover.
     */
    public static float particularLeafSpawnMultiplier(@Nullable Identifier id) {
        if (!isParticularLeaf(id)) return 1.0f;
        return particularLeafSpawnMultiplier();
    }

    public static float particularLeafSpawnMultiplier() {
        if (!shouldSpawnParticularLeaves()) return 0.0f;
        // Disabling Affect Existing Particles also disables Living Wind's density edits.
        // The leaf-source selector above remains independent.
        if (!enabled || !particularLeavesCompat || !ClientWindState.hasServerState()
                || ClientWindState.dimensionWindDisabled()) return 1.0f;
        float full = Math.max(0.10f, particularLeafFullWind);
        float normalized = Math.clamp(ClientWindState.altitudeStrength() / full, 0.0f, 1.0f);
        float curved = (float) Math.pow(normalized, 1.35);
        float min = Math.max(0.0f, particularLeafMinDensity);
        float max = Math.max(min, particularLeafMaxDensity);
        return Mth.lerp(curved, min, max);
    }
}
