package com.macatmovie.livingwind.config;

import com.macatmovie.livingwind.client.AmbientEmitterBlocks;
import java.util.List;
import com.macatmovie.livingwind.client.LeafParticleTypes;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientWindConfig {
    /** Falling tree-leaf particle source relative to vanilla Minecraft. */
    public enum VanillaLeavesSource { LIVING_WIND, VANILLA, BOTH }
    /** Falling tree-leaf particle source when Particular is installed. Flowers and grass stay independent. */
    public enum FallingLeavesSource { LIVING_WIND, PARTICULAR, BOTH }
    /** Falling tree-leaf source when Ecliptic Seasons is installed. */
    public enum EclipticLeavesSource { LIVING_WIND, ECLIPTIC_SEASONS, BOTH }
    /** Foliage source independently selected for Falling Leaves Plus on Minecraft 1.21.1. */
    public enum FallingLeavesPlusSource { LIVING_WIND, FALLING_LEAVES_PLUS, BOTH }
    public enum DebugHudMode { OFF, SIMPLE, ALL, PARTICLES, AUDIO }
    /** Diagnostic-only isolation of Living Wind's stereo and spatial wind audio. */
    public enum WindAudioDebugMode { NORMAL, STEREO_ONLY, DIRECTIONAL_ONLY }
    /** Which mod should supply the general wind soundscape when AmbientSounds is installed. */
    public enum WindAudioMode { LIVING_WIND, AMBIENT_SOUNDS, BOTH }
    /** Optional Dynamic Surroundings ambient wind source, independent of Ambient Sounds. */
    public enum DynamicSurroundingsWindMode { LIVING_WIND, DYNAMIC_SURROUNDINGS, BOTH }
    /** Optional AmbiMod wind loop, independent of Ambient Sounds and Dynamic Surroundings. */
    public enum AmbiWindMode { LIVING_WIND, AMBI, BOTH }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue AFFECT_EXISTING_PARTICLES;
    public static final ModConfigSpec.DoubleValue PARTICLE_WIND_FORCE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PARTICLE_FILTER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BUILTIN_BLACKLIST_EXCEPTIONS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PARTICLE_RESPONSE_MULTIPLIERS;
    public static final ModConfigSpec.BooleanValue STREAMS_REFLOWING_DEFAULTS_MIGRATED;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> AMBIENT_BLOCK_EMITTER_OVERRIDES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SHELTER_BLOCK_OVERRIDES;
    public static final ModConfigSpec.BooleanValue AMBIENT_PARTICLES;
    public static final ModConfigSpec.IntValue AMBIENT_SAMPLES_PER_TICK;
    public static final ModConfigSpec.IntValue AMBIENT_RADIUS;
    public static final ModConfigSpec.DoubleValue AMBIENT_MIN_WIND;
    public static final ModConfigSpec.DoubleValue AMBIENT_DENSITY_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue AMBIENT_WIND_RESPONSE_SCALE;
    public static final ModConfigSpec.DoubleValue AMBIENT_LIFT_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue AMBIENT_SWAY_MULTIPLIER;
    public static final ModConfigSpec.IntValue AMBIENT_LIFETIME_MIN_TICKS;
    public static final ModConfigSpec.IntValue AMBIENT_LIFETIME_MAX_TICKS;
    public static final ModConfigSpec.BooleanValue WIND_STREAKS_ENABLED;
    public static final ModConfigSpec.DoubleValue WIND_STREAKS_DENSITY;
    public static final ModConfigSpec.DoubleValue WIND_STREAKS_MIN_STRENGTH;
    public static final ModConfigSpec.IntValue WIND_STREAKS_MAX_ACTIVE;
    public enum FoliageResolution { DEFAULT_8X8, VANILLA_6X6, ORIGINAL_16X16 }
    public static final ModConfigSpec.EnumValue<FoliageResolution> FOLIAGE_RESOLUTION;
    public static final ModConfigSpec.BooleanValue PIXEL_PETALS;
    public static final ModConfigSpec.BooleanValue WEATHER_GLASS;
    public static final ModConfigSpec.DoubleValue WEATHER_GLASS_SCALE;
    public static final ModConfigSpec.BooleanValue ELYTRA_PHYSICS;
    public static final ModConfigSpec.DoubleValue ELYTRA_PHYSICS_SCALE;
    public static final ModConfigSpec.BooleanValue PHYSICS_MOD_ENABLED;
    public static final ModConfigSpec.DoubleValue PHYSICS_MOD_STRENGTH;
    public static final ModConfigSpec.BooleanValue PHYSICS_MOD_TURBULENCE;
    public static final ModConfigSpec.BooleanValue LEAF_PARTICLES_ENABLED;
    public static final ModConfigSpec.EnumValue<VanillaLeavesSource> VANILLA_LEAVES_SOURCE;
    public static final ModConfigSpec.BooleanValue VANILLA_LEAVES_WIND_COMPAT;
    public static final ModConfigSpec.DoubleValue LEAF_PARTICLE_DENSITY;
    public static final ModConfigSpec.BooleanValue LEAF_TEXTURE_COLORS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LEAF_TYPE_OVERRIDES;
    public static final ModConfigSpec.DoubleValue CONIFER_SPAWN_MULTIPLIER;
    public static final ModConfigSpec.IntValue LEAF_PARTICLE_RADIUS;
    public static final ModConfigSpec.IntValue PETAL_RADIUS, GRASS_RADIUS;
    public static final ModConfigSpec.DoubleValue LEAF_SIZE, PETAL_SIZE, GRASS_SIZE;
    public static final ModConfigSpec.DoubleValue LEAF_PARTICLE_WIND_RESPONSE;
    public static final ModConfigSpec.BooleanValue SEASONAL_PARTICLES_ENABLED;
    public static final ModConfigSpec.DoubleValue SEASONAL_PARTICLES_INTENSITY;
    public static final ModConfigSpec.BooleanValue SEASONAL_SNOW_ENABLED;
    public static final ModConfigSpec.EnumValue<EclipticLeavesSource> ECLIPTIC_LEAVES_SOURCE;
    public static final ModConfigSpec.BooleanValue PRETTY_RAIN_COMPAT;
    public static final ModConfigSpec.BooleanValue PARTICLE_RAIN_COMPAT;
    public static final ModConfigSpec.BooleanValue BIOME_PARTICLE_WEATHER_COMPAT;
    public static final ModConfigSpec.DoubleValue BIOME_PARTICLE_WEATHER_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue SCORCHFUL_DUST_COMPAT;
    public static final ModConfigSpec.DoubleValue SCORCHFUL_DUST_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue ADVANCED_CHIMNEYS_WIND_COMPAT;
    public static final ModConfigSpec.DoubleValue PARTICLE_RAIN_WIND_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue PRETTY_RAIN_WIND_MULTIPLIER;
    public static final ModConfigSpec.EnumValue<FallingLeavesSource> FALLING_LEAVES_SOURCE;
    public static final ModConfigSpec.EnumValue<FallingLeavesPlusSource> FALLING_LEAVES_PLUS_SOURCE;
    public static final ModConfigSpec.BooleanValue FALLING_LEAVES_PLUS_WIND_COMPAT;
    public static final ModConfigSpec.BooleanValue PARTICULAR_FALLING_LEAVES_COMPAT;
    public static final ModConfigSpec.DoubleValue PARTICULAR_LEAF_MIN_DENSITY;
    public static final ModConfigSpec.DoubleValue PARTICULAR_LEAF_MAX_DENSITY;
    public static final ModConfigSpec.DoubleValue PARTICULAR_LEAF_FULL_WIND_STRENGTH;
    public static final ModConfigSpec.BooleanValue WIND_AUDIO_ENABLED;
    public static final ModConfigSpec.DoubleValue WIND_AUDIO_VOLUME;
    public static final ModConfigSpec.BooleanValue WIND_AUDIO_GUSTS;
    public static final ModConfigSpec.BooleanValue WIND_AUDIO_DIRECTIONAL_ENABLED;
    public static final ModConfigSpec.DoubleValue WIND_AUDIO_DIRECTIONAL_VOLUME;
    public static final ModConfigSpec.EnumValue<WindAudioDebugMode> WIND_AUDIO_DEBUG_MODE;
    public static final ModConfigSpec.BooleanValue WIND_AUDIO_ENVIRONMENTAL;
    public static final ModConfigSpec.EnumValue<WindAudioMode> WIND_AUDIO_MODE;
    public static final ModConfigSpec.EnumValue<DynamicSurroundingsWindMode> DYNAMIC_SURROUNDINGS_WIND_MODE;
    public static final ModConfigSpec.EnumValue<AmbiWindMode> AMBI_WIND_MODE;
    public static final ModConfigSpec.BooleanValue REDUCE_WIND_INDOORS;
    public static final ModConfigSpec.BooleanValue WIND_VANE_POINTS_DOWNWIND;
    public static final ModConfigSpec.BooleanValue WIND_POINTER_POINTS_DOWNWIND;
    public static final ModConfigSpec.BooleanValue PINWHEEL_RANDOM_TILT;
    public static final ModConfigSpec.BooleanValue WINDMILL_POINTS_DOWNWIND;
    public static final ModConfigSpec.DoubleValue SHELTER_EFFECTIVENESS;
    public static final ModConfigSpec.DoubleValue INDOOR_AUDIO_ATTENUATION;
    public static final ModConfigSpec.BooleanValue SHELTER_LOW_COST;
    public static final ModConfigSpec.BooleanValue SABLE_SUBLEVEL_SHELTER;
    public static final ModConfigSpec.BooleanValue SWINGING_SIGNS_COMPAT;
    public static final ModConfigSpec.DoubleValue SWINGING_SIGNS_WIND_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue AMENDMENTS_WIND_COMPAT;
    public static final ModConfigSpec.DoubleValue AMENDMENTS_WIND_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue SWINGING_LANTERNS_COMPAT;
    public static final ModConfigSpec.DoubleValue SWINGING_LANTERNS_WIND_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue FWA_WIND_COMPAT;
    public static final ModConfigSpec.BooleanValue CHIMES_WIND_COMPAT;
    public static final ModConfigSpec.DoubleValue CHIMES_ANIMATION_WIND_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue CHIMES_SOUND_WIND_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue SUPPLEMENTARIES_WIND_VANE_COMPAT;
    public static final ModConfigSpec.BooleanValue WINDBLOWN_WIND_COMPAT, WINDBLOWN_WATER_WAVES;
    public static final ModConfigSpec.DoubleValue WINDBLOWN_WIND_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue INTERACTIVE_FOLIAGE_WIND_COMPAT;
    public static final ModConfigSpec.BooleanValue BEYOND_WIND_PARTICLE_COMPAT;
    public static final ModConfigSpec.BooleanValue GRASSIER_GRASS_WIND_COMPAT;
    public static final ModConfigSpec.DoubleValue GRASSIER_GRASS_WIND_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue GRASSIER_GRASS_WAVE_SPEED_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue FWA_WIND_IMPACT;
    public static final ModConfigSpec.DoubleValue FWA_CHAIN_INTENSITY;
    public static final ModConfigSpec.DoubleValue FWA_LANTERN_INTENSITY;
    public static final ModConfigSpec.BooleanValue DEBUG_HUD; // Legacy showHud value, retained for config migration.
    public static final ModConfigSpec.EnumValue<DebugHudMode> DEBUG_HUD_MODE;
    public static final ModConfigSpec.BooleanValue SHADER_CLOUD_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue SHADER_CLOUD_WIND_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue SHADER_BRIDGE_ENABLED;
    public static final ModConfigSpec.BooleanValue SHADER_AUTO_PATCH;
    public static final ModConfigSpec.DoubleValue EP_FOLIAGE;
    public static final ModConfigSpec.DoubleValue EP_LEAVES;
    public static final ModConfigSpec.DoubleValue EP_VINES;
    public static final ModConfigSpec.DoubleValue EP_FIRE;
    public static final ModConfigSpec.DoubleValue EP_LILIES;
    public static final ModConfigSpec.DoubleValue EP_STALKS;
    public enum SpatialDistance {
        SHORT_16(16), MEDIUM_32(32), HIGH_48(48), FAR_64(64), ULTRA_96(96);
        public final int blocks;
        SpatialDistance(int blocks) { this.blocks=blocks; }
    }
    public enum SpatialBudget {
        LOW(2,350), BALANCED(4,600), FAST(8,1000);
        public final int sections, micros;
        SpatialBudget(int sections,int micros) { this.sections=sections; this.micros=micros; }
    }
    public static final ModConfigSpec.EnumValue<SpatialDistance> SPATIAL_DISTANCE;
    public static final ModConfigSpec.EnumValue<SpatialBudget> SPATIAL_BUDGET;
    public static final ModConfigSpec.IntValue SPATIAL_FADE;
    public static final ModConfigSpec.BooleanValue SPATIAL_TRAVEL;
    public enum EpSpatialMode { SPATIAL, LEGACY, OFF }
    public static final ModConfigSpec.EnumValue<EpSpatialMode> EP_SPATIAL_MODE;
    public enum EpLanternMode { AUTOMATIC, ENABLED, DISABLED }
    public static final ModConfigSpec.EnumValue<EpLanternMode> EP_LANTERN_MODE;
    public static final ModConfigSpec.BooleanValue EP_MATCH_WALL_VINES;
    public static final ModConfigSpec.DoubleValue EP_LANTERNS;
    public static final ModConfigSpec.DoubleValue EP_WEATHER;
    public static final ModConfigSpec.BooleanValue EXTENDED_EUPHORIA;
    public static final ModConfigSpec.DoubleValue SHADER_WAVING_MULTIPLIER;

    // These presets now live in BuiltinParticleResponseMultipliers, not in user overrides.
    private static final List<String> DEFAULT_PARTICLE_RESPONSES = List.of();

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("How synchronized wind pushes existing vanilla and modded particles.")
            .translation("livingwind.config.section.particleWind")
            .push("particleWind");
        AFFECT_EXISTING_PARTICLES = b.comment("Allow Living Wind to push eligible existing particles.")
            .translation("livingwind.config.affectExistingParticles")
            .define("affectExistingParticles", true);
        PARTICLE_WIND_FORCE = b.comment(
                "Horizontal drift added to eligible particles. High wind is intentionally amplified",
                "more strongly than light wind so storms and gusts are visually distinct."
            )
            .translation("livingwind.config.particleWindForce")
            .defineInRange("particleWindForce", 0.12, 0.0, 0.25);
        PARTICLE_FILTER = b.comment("Your extra particle blacklist IDs.", "Living Wind maintains built-in blacklist defaults separately; future updates never replace your custom entries.")
            .translation("livingwind.config.filter")
            .defineListAllowEmpty(
                "filter",
                List.of(),
                () -> "minecraft:particle_id",
                o -> o instanceof String s && Identifier.tryParse(s) != null
            );
        BUILTIN_BLACKLIST_EXCEPTIONS = b.comment(
                "Optional built-in blacklist exclusions explicitly unlocked by the user in the particle filter editor.",
                "Empty by default. The ordinary built-in protection stays active unless a user opts out."
            )
            .defineListAllowEmpty("builtinBlacklistExceptions", List.of(), () -> "minecraft:particle_id",
                o -> o instanceof String id && Identifier.tryParse(id) != null);
        PARTICLE_RESPONSE_MULTIPLIERS = b.comment(
                "Optional per-particle wind response multipliers, stored as modid:particle=multiplier.",
                "1.0 keeps normal Living Wind response; values above 1 make a particle lighter/more wind-responsive;",
                "values between 0 and 1 reduce response. Particular leaves default to 2.5x and SkyLands clouds to 0.25x.",
                "Built-in mod defaults still apply to older configs; an explicit entry here overrides them."
            )
            .translation("livingwind.config.responseMultipliers")
            .defineListAllowEmpty(
                "responseMultipliers",
                DEFAULT_PARTICLE_RESPONSES,
                () -> "minecraft:particle=1.0",
                ClientWindConfig::isResponseEntry
            );
        STREAMS_REFLOWING_DEFAULTS_MIGRATED = b.comment(
                "Internal one-time upgrade marker for earlier Streams Reflowing 0.3x defaults."
            ).define("streamsReflowingDefaultsMigrated", false);
        b.pop();

        b.comment("Tiny world particles emitted by exposed blocks when wind is present.")
            .translation("livingwind.config.section.ambientParticles")
            .push("ambientParticles");
        AMBIENT_BLOCK_EMITTER_OVERRIDES = b.comment(
                "Override ambient 1x1 pixel particle emitters per block as modid:block=TYPE.",
                "Types: GRASS, DUST, SAND, SNOW, LEAF, NETHER_DUST, NONE (disable).",
                "Built-in vanilla tag and mod compatibility defaults are used unless overridden.",
                "Choose blocks in the Ambient Pixel Block Emitters editor; missing mods are harmless."
            )
            .translation("livingwind.config.ambientBlockEmitterOverrides")
            .defineListAllowEmpty("blockEmitterOverrides", List.of(), () -> "minecraft:grass_block=GRASS", AmbientEmitterBlocks::validEntry);
        AMBIENT_PARTICLES = b.comment("Enable ambient wind particles emitted by nearby blocks.")
            .translation("livingwind.config.ambientEnabled")
            .define("enabled", true);
        AMBIENT_SAMPLES_PER_TICK = b.comment(
                "Random nearby block samples per client tick. The system deliberately avoids cubic area scans."
            )
            .translation("livingwind.config.samplesPerTick")
            .defineInRange("samplesPerTick", 8, 0, 32);
        AMBIENT_RADIUS = b.comment("Horizontal radius used for randomized ambient emitter samples.")
            .translation("livingwind.config.sampleRadius")
            .defineInRange("sampleRadius", 18, 4, 48);
        AMBIENT_MIN_WIND = b.comment(
                "Minimum local wind strength before ambient wind pixels can spawn.",
                "Below this threshold no ambient wind particles are emitted."
            )
            .translation("livingwind.config.minimumWindStrength")
            .defineInRange("minimumWindStrength", 0.12, 0.0, 1.5);
        AMBIENT_DENSITY_MULTIPLIER = b.comment(
                "Multiplier for ambient-particle spawn chance without increasing terrain sample count.",
                "1.30 means roughly 30% more ambient particles for the same wind and sampling workload."
            )
            .translation("livingwind.config.ambientDensityMultiplier")
            .defineInRange("densityMultiplier", 1.30, 0.0, 4.0);
        AMBIENT_WIND_RESPONSE_SCALE = b.comment(
                "User-facing scale for how strongly Living Wind's tiny ambient debris follows the wind.",
                "The 1.0 scale is calibrated to the old 3.0 setting; the new default is 2.0 for stronger wind response.",
                "Use values below/above 2.0 to reduce/increase the new default response."
            )
            .translation("livingwind.config.ambientWindResponseMultiplier")
            .defineInRange("windResponseScale", 2.0, 0.0, 4.0);
        AMBIENT_LIFT_MULTIPLIER = b.comment(
                "Controls the subtle upward lift of tiny ambient debris, especially in stronger wind.",
                "This is deliberately gentle; higher values make motes rise more noticeably."
            )
            .translation("livingwind.config.ambientLiftMultiplier")
            .defineInRange("liftMultiplier", 1.0, 0.0, 4.0);
        AMBIENT_SWAY_MULTIPLIER = b.comment(
                "Controls smooth cross-wind meandering of ambient debris.",
                "This adds low-frequency turbulence without changing the main wind direction."
            )
            .translation("livingwind.config.ambientSwayMultiplier")
            .defineInRange("swayMultiplier", 1.0, 0.0, 4.0);
        AMBIENT_LIFETIME_MIN_TICKS = b.comment(
                "Minimum lifetime of an ambient wind pixel in ticks. 20 ticks = 1 second."
            )
            .translation("livingwind.config.ambientLifetimeMin")
            .defineInRange("minimumLifetimeTicks", 100, 20, 600);
        AMBIENT_LIFETIME_MAX_TICKS = b.comment(
                "Maximum lifetime of an ambient wind pixel in ticks. 20 ticks = 1 second."
            )
            .translation("livingwind.config.ambientLifetimeMax")
            .defineInRange("maximumLifetimeTicks", 180, 20, 600);
        b.pop();

        // A self-contained native rendering effect, independent of mod compatibility.
        b.comment("Subtle Breath-of-the-Wild-inspired visual wind lines; fully client-side.")
            .translation("livingwind.config.section.windStreaks")
            .push("windStreaks");
        WIND_STREAKS_ENABLED = b.comment("Draw soft, slightly curved wind streaks without any entities or trail particles.")
            .translation("livingwind.config.windStreaksEnabled")
            .define("enabled", true);
        WIND_STREAKS_DENSITY = b.comment("Wind streak spawn density. 0 disables spawns without disabling other wind effects.")
            .translation("livingwind.config.windStreaksDensity")
            .defineInRange("density", 1.0, 0.0, 4.0);
        WIND_STREAKS_MIN_STRENGTH = b.comment("Minimum local wind strength before wind streaks start appearing.")
            .translation("livingwind.config.windStreaksMinStrength")
            .defineInRange("minimumWindStrength", 0.40, 0.0, 2.5);
        WIND_STREAKS_MAX_ACTIVE = b.comment("Hard limit on simultaneously active native wind streaks (8 vertices each).")
            .translation("livingwind.config.windStreaksMaxActive")
            .defineInRange("maxActive", 24, 0, 80);
        b.pop();

        b.comment("Canopy-born, visibly tumbling native Minecraft leaf particles.")
            .translation("livingwind.config.section.windLeaves")
            .push("windLeaves");
        FOLIAGE_RESOLUTION = b.comment("Particle textures for newly spawned leaves, needles, grass and petals.")
            .translation("livingwind.config.foliageResolution").defineEnum("foliageResolution", FoliageResolution.DEFAULT_8X8);
        PIXEL_PETALS = b.comment("Replace flower petals with small colored pixels.")
            .translation("livingwind.config.pixelPetals").define("pixelPetals", false);
        LEAF_PARTICLES_ENABLED = b.comment("Generate native, tumbling leaves/petals/grass blades from exposed foliage and plants, independently of the tiny ambient particles.")
            .translation("livingwind.config.windLeavesEnabled")
            .define("enabled", true);
        VANILLA_LEAVES_SOURCE = b.comment(
                "Choose falling canopy leaves: Living Wind (default), vanilla Minecraft, or both.",
                "Disabling Living Wind leaf effects or wind in the dimension restores vanilla leaves.",
                "Living Wind grass and flower particles are unaffected by this selector. Other mod leaf-source settings still apply.",
                "Falling Leaves Plus may independently replace vanilla particles for blocks in its configured leaf list.")
            .translation("livingwind.config.vanillaLeavesSource")
            .defineEnum("vanillaLeavesSource", VanillaLeavesSource.LIVING_WIND);
        VANILLA_LEAVES_WIND_COMPAT = b.comment(
                "Gently steer vanilla falling leaf particles with Living Wind, preserving vanilla gravity and collisions.",
                "Respects the existing particle wind filter, response multipliers, shelter and water protection.")
            .translation("livingwind.config.vanillaLeavesWindCompat")
            .define("vanillaLeavesWindCompat", true);
        LEAF_PARTICLE_DENSITY = b.comment("Amount of windblown foliage and grass blades near trees, flowers and meadows; scales with wind strength and Minecraft particle settings.")
            .translation("livingwind.config.windLeavesDensity")
            .defineInRange("density", 1.0, 0.0, 4.0);
        LEAF_TEXTURE_COLORS = b.comment(
                "Derive flower/petal particle colors from loaded modded block textures.",
                "Colors are sampled only once per block state, cached, and refreshed on resource-pack reload.",
                "Disable to revert to biome tint, flower-name fallback, and map color only."
            )
            .translation("livingwind.config.windLeavesTextureColors")
            .define("textureDerivedColors", true);
        LEAF_TYPE_OVERRIDES = b.comment(
                "Custom per-block leaf particle types: modid:block=CONIFER or modid:block=BROADLEAF.",
                "Overrides take priority over block tags (including Vanilla Backport tags) and built-in species defaults.",
                "Leave this list empty to use the automatically detected categories."
            )
            .translation("livingwind.config.windLeavesTypes")
            .defineListAllowEmpty("leafTypeOverrides", List.of(),
                () -> "minecraft:spruce_leaves=CONIFER", LeafParticleTypes::validEntry);
        CONIFER_SPAWN_MULTIPLIER = b.comment(
                "Needle emission chance relative to normal broadleaf particles. 0.85 means 85% as many; 0 disables needles.",
                "Applies only to Living Wind's native canopy particles; particle motion and shared spawn budget remain unchanged."
            )
            .translation("livingwind.config.windLeavesConiferDensity")
            .defineInRange("coniferSpawnMultiplier", 0.85, 0.0, 1.0);
        LEAF_PARTICLE_RADIUS = b.comment("Horizontal leaf and needle source radius in blocks.")
            .translation("livingwind.config.windLeavesRadius")
            .defineInRange("radius", 32, 8, 48);
        LEAF_SIZE = b.comment("Size of newly spawned leaves and needles.")
            .translation("livingwind.config.leafSize").defineInRange("leafSize", 1.0, 0.25, 3.0);
        PETAL_RADIUS = b.comment("Horizontal petal source radius in blocks.")
            .translation("livingwind.config.petalRadius").defineInRange("petalRadius", 22, 8, 48);
        PETAL_SIZE = b.comment("Size of new petals, including pixel petals. 1.0 uses the smaller default.")
            .translation("livingwind.config.petalSize").defineInRange("petalSize", 1.0, 0.25, 3.0);
        GRASS_RADIUS = b.comment("Horizontal grass blade source radius in blocks.")
            .translation("livingwind.config.grassRadius").defineInRange("grassRadius", 22, 8, 48);
        GRASS_SIZE = b.comment("Size of newly spawned grass blades.")
            .translation("livingwind.config.grassSize").defineInRange("grassSize", 1.0, 0.25, 3.0);
        LEAF_PARTICLE_WIND_RESPONSE = b.comment("How strongly the dedicated leaf particles follow Living Wind. Independent of generic particle wind force.")
            .translation("livingwind.config.windLeavesWindResponse")
            .defineInRange("windResponse", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Optional integrations with other mods.")
            .translation("livingwind.config.section.compatibility")
            .push("compatibility");
        b.comment("Serene Seasons / Ecliptic Seasons seasonal foliage and snow effects. Uses the existing particle budgets and the current world season.")
            .translation("livingwind.config.section.seasonalCompatibility")
            .push("seasonalCompatibility");
        SEASONAL_PARTICLES_ENABLED = b.comment("Make native leaf, petal, grass and ambient particles react to the current season. Respects normal leaf-source selection and emitter limits.")
            .translation("livingwind.config.seasonalParticlesEnabled")
            .define("seasonalParticlesEnabled", true);
        SEASONAL_PARTICLES_INTENSITY = b.comment("Seasonal foliage/snow variation: 0 = unchanged, 1 = normal seasons, 2 = exaggerated seasonal particles. Native particle limits stay in effect.")
            .translation("livingwind.config.seasonalParticlesIntensity")
            .defineInRange("seasonalParticlesIntensity", 1.0, 0.0, 2.0);
        SEASONAL_SNOW_ENABLED = b.comment("Boost blowing snow above real snow-covered ground during winter. No snow is generated just from the calendar season.")
            .translation("livingwind.config.seasonalSnowEnabled")
            .define("seasonalSnowEnabled", true);
        ECLIPTIC_LEAVES_SOURCE = b.comment(
                "Choose falling tree-leaf particles when Ecliptic Seasons is installed.",
                "LIVING_WIND (default): Living Wind only. ECLIPTIC_SEASONS: Ecliptic Seasons only. BOTH: both.",
                "Flowers, flying blooms, grass and other seasonal effects are not changed.",
                "Living Wind's leaves remain enabled if Ecliptic Seasons is not installed.",
                "If Particular Reforged is also installed, its separate leaf-source option still applies."
            )
            .translation("livingwind.config.eclipticLeavesSource")
            .defineEnum("eclipticLeavesSource", EclipticLeavesSource.LIVING_WIND);
        b.pop();
        b.comment("Pretty Rain integration.").translation("livingwind.config.section.prettyRain")
            .push("prettyRain");
        PRETTY_RAIN_COMPAT = b.comment(
                "Make Pretty Rain's rain and desert dust use Living Wind's synchronized direction and strength.",
                "Rolling shrubs/tumbleweeds use Living Wind direction only and keep Pretty Rain's own speed.",
                "The compatibility code is inert when Pretty Rain is not installed."
            )
            .translation("livingwind.config.prettyRainCompat")
            .define("prettyRainWind", true);
        PRETTY_RAIN_WIND_MULTIPLIER = b.comment(
                "Horizontal Pretty Rain rain/dust velocity per unit of Living Wind strength.",
                "Higher values create a steeper wind-driven rain angle during strong wind.",
                "This multiplier does not change rolling shrub/tumbleweed speed."
            )
            .translation("livingwind.config.prettyRainWindMultiplier")
            .defineInRange("prettyRainWindMultiplier", 0.55, 0.0, 2.0);
        b.pop();
        b.comment("Particle Rain integration.").translation("livingwind.config.section.particleRain")
            .push("particleRain");
        PARTICLE_RAIN_COMPAT = b.comment(
                "Use Living Wind's direction and strength in the official Particle Rain 4.x wind system.",
                "Controls rain, snow, dust and other weather particles; Particle Rain retains its own physics.",
                "Requires Particle Rain 4.x and has no effect when it is absent. Independent of Pretty Rain."
            )
            .translation("livingwind.config.particleRainCompat")
            .define("particleRainWind", true);
        PARTICLE_RAIN_WIND_MULTIPLIER = b.comment(
                "Strength of Living Wind sent into the official Particle Rain 4.x wind simulation.",
                "The default (0.55) is calibrated for Particle Rain's cumulative wind physics.",
                "Adjust the tilt and drift without changing Particle Rain's particle density or gravity."
            )
            .translation("livingwind.config.particleRainWindMultiplier")
            .defineInRange("particleRainWindMultiplier", 0.55, 0.0, 2.0);
        b.pop();
        b.comment("Biome Particle Weather (Impactful Weather) integration.")
            .translation("livingwind.config.section.biomeParticleWeather")
            .push("biomeParticleWeather");
        BIOME_PARTICLE_WEATHER_COMPAT = b.comment(
                "Steer Biome Particle Weather's rain, snow, blizzards, sandstorms and tumblebushes with Living Wind.",
                "Respects particle blacklists and exposure; splashes, ripples, fireflies and stationary particles are unaffected.",
                "Client-only optional compatibility. No dependency is required."
            )
            .translation("livingwind.config.biomeParticleWeatherCompat")
            .define("biomeParticleWeatherWind", true);
        BIOME_PARTICLE_WEATHER_MULTIPLIER = b.comment(
                "Horizontal speed of Biome Particle Weather particles in Living Wind. 0 disables wind drift.",
                "Leaves the mod's vertical physics, rendering, spawning and collision untouched."
            )
            .translation("livingwind.config.biomeParticleWeatherMultiplier")
            .defineInRange("biomeParticleWeatherMultiplier", 1.0, 0.0, 3.0);
        b.pop();
        b.comment("Scorchful sandstorm dust wind (Fabric 1.20.1/1.21.1, NeoForge 1.21.1).")
            .translation("livingwind.config.section.scorchful")
            .push("scorchful");
        SCORCHFUL_DUST_COMPAT = b.comment(
                "Make Scorchful sandstorm dust follow Living Wind's synchronized direction and strength.",
                "Disabling restores Scorchful's own horizontal dust motion. Does not affect sandstorm mechanics or fog.",
                "Optional and client-only; no Scorchful dependency is required."
            )
            .translation("livingwind.config.scorchfulDustCompat")
            .define("windDrivenSandstormDust", true);
        SCORCHFUL_DUST_MULTIPLIER = b.comment(
                "Horizontal Scorchful sandstorm dust movement multiplier. 0 removes wind drift.",
                "Scorchful retains its own dust speed setting, vertical physics, spawning and rendering."
            )
            .translation("livingwind.config.scorchfulDustMultiplier")
            .defineInRange("dustWindMultiplier", 1.0, 0.0, 3.0);
        b.pop();
        b.comment("Advanced Chimneys integration.").translation("livingwind.config.section.advancedChimneys")
            .push("advancedChimneys");
        ADVANCED_CHIMNEYS_WIND_COMPAT = b.comment(
                "Replace only Advanced Chimneys' outdoor smoke wind with Living Wind direction and strength.",
                "Keeps the mod's original pipes, vents, pumps, chimney movement, collision and buoyancy.",
                "The compatibility code is inactive when Advanced Chimneys is not installed."
            )
            .translation("livingwind.config.advancedChimneysWindCompat")
            .define("advancedChimneysOutdoorSmokeWind", true);
        b.pop();
        b.comment("Falling Leaves Plus integration (Minecraft 1.21.1).")
            .translation("livingwind.config.section.fallingLeavesPlus")
            .push("fallingLeavesPlus");
        FALLING_LEAVES_PLUS_SOURCE = b.comment(
                "Choose the source of falling tree-leaf particles when Falling Leaves Plus is installed.",
                "LIVING_WIND (default): Living Wind only. FALLING_LEAVES_PLUS: Falling Leaves Plus only. BOTH: both.",
                "Includes Falling Leaves Plus branches, acorns, cones and snowy-leaf snowflakes.",
                "Living Wind's flowers and grass are unaffected; native leaves remain as a fallback when the other mod is absent.",
                "Particular and Ecliptic Seasons keep their separate source choices."
            )
            .translation("livingwind.config.fallingLeavesPlusSource")
            .defineEnum("fallingLeavesPlusSource", FallingLeavesPlusSource.LIVING_WIND);
        FALLING_LEAVES_PLUS_WIND_COMPAT = b.comment(
                "Replace Falling Leaves Plus's built-in horizontal leaf wind with synchronized Living Wind movement.",
                "Applies to leaf/debris and snowflake particles, including visual-shape collision mode.",
                "Preserves gravity, swirl animation, collisions, landing decay and particle textures.",
                "When disabled, or before synchronized wind is available, Falling Leaves Plus keeps its original wind.",
                "Honors Living Wind's particle wind toggle, blacklist and no-wind dimensions."
            )
            .translation("livingwind.config.fallingLeavesPlusWindCompat")
            .define("fallingLeavesPlusWindCompat", true);
        b.pop();
        b.comment("Particular integration.").translation("livingwind.config.section.particular")
            .push("particular");
        FALLING_LEAVES_SOURCE = b.comment(
                "Choose which mod generates falling tree-leaf particles when Particular is installed.",
                "LIVING_WIND (default): only Living Wind. PARTICULAR: only Particular. BOTH: both.",
                "Living Wind flowers, petals and grass remain enabled regardless of this choice.",
                "If Particular is absent, Living Wind leaves remain active as a fallback."
            )
            .translation("livingwind.config.fallingLeavesSource")
            .defineEnum("fallingLeavesSource", FallingLeavesSource.LIVING_WIND);
        PARTICULAR_FALLING_LEAVES_COMPAT = b.comment(
                "When Particular leaves are selected, scale their spawn density with Living Wind strength.",
                "Weak air sheds fewer leaves, while strong wind and gusts shed substantially more. Requires Affect Existing Particles to be enabled.",
                "This is inert when Particular is not installed."
            )
            .translation("livingwind.config.particularLeavesCompat")
            .define("particularFallingLeavesWind", true);
        PARTICULAR_LEAF_MIN_DENSITY = b.comment(
                "Particular falling-leaf spawn multiplier at near-calm wind."
            )
            .translation("livingwind.config.particularLeavesMinDensity")
            .defineInRange("particularLeavesMinDensity", 0.15, 0.0, 4.0);
        PARTICULAR_LEAF_MAX_DENSITY = b.comment(
                "Particular falling-leaf spawn multiplier once wind reaches the configured full-density strength."
            )
            .translation("livingwind.config.particularLeavesMaxDensity")
            .defineInRange("particularLeavesMaxDensity", 3.0, 0.0, 8.0);
        PARTICULAR_LEAF_FULL_WIND_STRENGTH = b.comment(
                "Altitude-adjusted wind strength at which Particular falling leaves reach maximum spawn density."
            )
            .translation("livingwind.config.particularLeavesFullWind")
            .defineInRange("particularLeavesFullWindStrength", 1.20, 0.10, 3.0);
        b.pop();
        b.comment("Experimental Complementary Reimagined r5.9.3 shader bridge, with or without Euphoria 1.10.5.")
            .translation("livingwind.config.section.shaderBridge")
            .push("shaderBridge");
        SHADER_AUTO_PATCH = b.comment(
                "Apply compatible Complementary GLSL changes only in memory when shaders load.",
                "Never modifies original shaderpacks. Legacy v1.3.x backups are restored safely if verified.",
                "Restart after changing this option."
            )
            .translation("livingwind.config.shaderAutoPatch")
            .define("autoPatchEuphoriaShaders", true);
        SHADER_CLOUD_WIND_ENABLED = b.comment("Drive supported Complementary cloud movement using Living Wind. Experimental; disable to restore native cloud movement.")
            .translation("livingwind.config.shaderCloudWindEnabled").define("cloudWind", true);
        SHADER_CLOUD_WIND_MULTIPLIER = b.comment("Cloud drift speed multiplier applied to the shared cloud phase. Matching values keep players aligned; changing this value may shift the phase. 0 freezes Living Wind-driven translation.")
            .translation("livingwind.config.shaderCloudWindMultiplier").defineInRange("cloudWindMultiplier", 1.0, 0.0, 3.0);
        SHADER_BRIDGE_ENABLED = b.comment(
                "Publish synchronized Living Wind strength, direction, gusts and animation time to shader loaders.",
                "Compatible Complementary packs support grass/leaves waving and Nether Storm drift."
            )
            .translation("livingwind.config.shaderBridgeEnabled")
            .define("enabled", true);
        EXTENDED_EUPHORIA = b.comment("Use additional Euphoria material effects and tuning. Reload shaders after changing.")
            .translation("livingwind.config.extendedEuphoria").define("extendedEuphoria", true);
        b.comment("Euphoria effect multipliers. Reload shaders after editing. Set a value to 0 to remove that contribution.")
            .translation("livingwind.config.section.euphoriaMotion").push("euphoriaMotion");
        EP_FOLIAGE = b.comment("Adjust grass and flower bending. Reload shaders to apply.")
            .translation("livingwind.config.epFoliageMultiplier").defineInRange("epFoliageMultiplier", 1.0, 0.0, 3.0);
        EP_LEAVES = b.comment("Change leaf sway and the matching motion of attached vines. Reload shaders to apply.")
            .translation("livingwind.config.epLeavesMultiplier").defineInRange("epLeavesMultiplier", 1.0, 0.0, 3.0);
        EP_VINES = b.comment("Scale vine movement relative to leaves. Keep 1.0 for matching wall vines. Reload shaders to apply.")
            .translation("livingwind.config.epVinesMultiplier").defineInRange("epVinesMultiplier", 1.0, 0.0, 3.0);
        EP_FIRE = b.comment("Scale how far flame tips lean in the wind. Reload shaders to apply.")
            .translation("livingwind.config.epFireMultiplier").defineInRange("epFireMultiplier", 1.0, 0.0, 3.0);
        EP_LILIES = b.comment("Adjust vertical movement of lily pads. Reload shaders to apply.")
            .translation("livingwind.config.epLiliesMultiplier").defineInRange("epLiliesMultiplier", 1.0, 0.0, 3.0);
        EP_STALKS = b.comment("Use gentle continuous sway along stacked stalks. Set 0 to keep them still. Reload shaders to apply.")
            .translation("livingwind.config.epStalksMultiplier").defineInRange("epStalksMultiplier", 1.0, 0.0, 3.0);
        SPATIAL_DISTANCE = b.comment("Nominal radius in blocks. The last 8 blocks allow for chunk alignment.")
            .translation("livingwind.config.spatialDistance").defineEnum("spatialDistance", SpatialDistance.HIGH_48);
        SPATIAL_FADE = b.comment("Blend distance inside the spatial coverage, in blocks.")
            .translation("livingwind.config.spatialFade").defineInRange("spatialFade", 12, 1, 32);
        SPATIAL_BUDGET = b.comment("Soft update budget. Complete each vertical column before yielding.")
            .translation("livingwind.config.spatialBudget").defineEnum("spatialBudget", SpatialBudget.BALANCED);
        SPATIAL_TRAVEL = b.comment("Prioritize terrain ahead and raise the section budget during fast travel.")
            .translation("livingwind.config.spatialTravel").define("spatialTravel", true);
        EP_SPATIAL_MODE = b.comment("Spatial wind mode. SPATIAL uses cached anchors. LEGACY and OFF skip the cache. Reload shaders after changing.")
            .translation("livingwind.config.epSpatialMode").defineEnum("epSpatialMode", EpSpatialMode.SPATIAL);
        EP_MATCH_WALL_VINES = b.comment("Match ordinary vines to moving leaves. Turn off for free sway on long vines. Reload shaders.")
            .translation("livingwind.config.epMatchWallVines").define("epMatchWallVines", true);
        EP_LANTERN_MODE = b.comment("Automatic avoids known lantern animators. Enabled overrides detection and uses 1 if the old multiplier is zero. Reload shaders.")
            .translation("livingwind.config.epLanternMode").defineEnum("epLanternMode", EpLanternMode.AUTOMATIC);
        EP_LANTERNS = b.comment("Swing amount for ordinary hanging lanterns. Reload shaders to apply.")
            .translation("livingwind.config.epLanternsMultiplier").defineInRange("epLanternsMultiplier", 1.0, 0.0, 3.0);
        EP_WEATHER = b.comment("Experimental. Tilt precipitation in the weather shader. Leave off if another mod moves precipitation. Reload shaders to apply.")
            .translation("livingwind.config.epWeatherMultiplier").defineInRange("epWeatherMultiplier", 0.0, 0.0, 3.0);
        b.pop();
        SHADER_WAVING_MULTIPLIER = b.comment(
                "Amplitude multiplier for the optional Living Wind shader waving integration.",
                "Set to 0 to make the shader calm when Living Wind is connected."
            )
            .translation("livingwind.config.shaderWavingMultiplier")
            .defineInRange("wavingMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Fancy World Animations wind-responsive chains and lanterns.")
            .translation("livingwind.config.section.fwa")
            .push("fancyWorldAnimations");
        FWA_WIND_COMPAT = b.comment("Link FWA swing animations to Living Wind strength, direction, gusts and shelter. Requires Fancy World Animations.")
            .translation("livingwind.config.fwaEnabled")
            .define("enabled", true);
        FWA_WIND_IMPACT = b.comment("Overall impact of Living Wind on Fancy World Animations swinging objects. 0 = original FWA motion; 6 = visibly stronger wind-driven swings. Individual chain and lantern intensities are additional multipliers.")
            .translation("livingwind.config.fwaWindImpact")
            .defineInRange("windImpact", 6.0, 0.0, 12.0);
        FWA_CHAIN_INTENSITY = b.comment("Strength of wind-driven chain movement; zero keeps chains mostly still while Living Wind is active.")
            .translation("livingwind.config.fwaChainIntensity")
            .defineInRange("chainIntensity", 1.0, 0.0, 3.0);
        FWA_LANTERN_INTENSITY = b.comment("Strength of wind-driven lantern movement.")
            .translation("livingwind.config.fwaLanternIntensity")
            .defineInRange("lanternIntensity", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Chimes 2.1.1 optional wind-driven animation and ambient chime sounds.")
            .translation("livingwind.config.section.chimes")
            .push("chimes");
        CHIMES_WIND_COMPAT = b.comment("Make Chimes sway with Living Wind and vary ambient chiming frequency. Interaction sounds and tied chimes stay managed by Chimes.")
            .translation("livingwind.config.chimesEnabled")
            .define("enabled", true);
        CHIMES_ANIMATION_WIND_MULTIPLIER = b.comment("Multiplier for Chimes swaying in the local wind. 0 disables wind sway while retaining native interaction animations.")
            .translation("livingwind.config.chimesAnimationMultiplier")
            .defineInRange("animationWindMultiplier", 1.0, 0.0, 5.0);
        CHIMES_SOUND_WIND_MULTIPLIER = b.comment("Strength of local wind's effect on random ambient Chimes sounds. 0 preserves their original ambient sound frequency.")
            .translation("livingwind.config.chimesSoundMultiplier")
            .defineInRange("soundWindMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Swinging Hanging Signs integration; only the ambient sway changes, preserving bump and spring reactions.")
            .translation("livingwind.config.section.swingingSigns")
            .push("swingingSigns");
        SWINGING_SIGNS_COMPAT = b.comment("Use Living Wind for swinging hanging signs; their original interaction spring remains unchanged.")
            .translation("livingwind.config.swingingSignsEnabled")
            .define("enabled", true);
        SWINGING_SIGNS_WIND_MULTIPLIER = b.comment("How strongly wind moves hanging signs. Zero stops ambient wind sway; collisions still work.")
            .translation("livingwind.config.swingingSignsMultiplier")
            .defineInRange("windMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Amendments wall lantern and hanging sign pendulum animations (client-side only).")
            .translation("livingwind.config.section.amendments")
            .push("amendments");
        AMENDMENTS_WIND_COMPAT = b.comment("Let Living Wind influence Amendments wall lanterns and hanging signs, preserving native collision, damping, and attachment rules.")
            .translation("livingwind.config.amendmentsEnabled")
            .define("enabled", true);
        AMENDMENTS_WIND_MULTIPLIER = b.comment("Strength of wind-driven Amendments swinging. 0 removes added wind force; original collision swinging remains.")
            .translation("livingwind.config.amendmentsMultiplier")
            .defineInRange("windMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Swinging Lanterns 2.0.4 integration; its physics, collisions and Create motion remain native.")
            .translation("livingwind.config.section.swingingLanterns")
            .push("swingingLanterns");
        SWINGING_LANTERNS_COMPAT = b.comment("Use Living Wind direction and strength to drive Swinging Lanterns' existing wind input. Requires Swinging Lanterns; no extra forces are applied to its physics solver.")
            .translation("livingwind.config.swingingLanternsEnabled")
            .define("enabled", true);
        SWINGING_LANTERNS_WIND_MULTIPLIER = b.comment("Multiplier for Living Wind's sway and downwind lean of Swinging Lanterns. Light winds give gentle swings; stronger winds tilt lanterns downwind. Set to 0 for calm wind, or turn integration off for stock behavior.")
            .translation("livingwind.config.swingingLanternsMultiplier")
            .defineInRange("windMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Optional Windblown GPU foliage wind bridge (above-water plants only).")
            .translation("livingwind.config.section.windblown")
            .push("windblown");
        WINDBLOWN_WIND_COMPAT = b.comment("Use Living Wind's direction and intensity for Windblown foliage. Underwater plants retain Windblown's independent current.")
            .translation("livingwind.config.windblownEnabled")
            .define("enabled", true);
        WINDBLOWN_WATER_WAVES = b.comment("Let Living Wind steer Windblown surface waves and adjust their height and speed. Requires both Windblown Wind Integration and waves in Windblown. Underwater plants keep their own current.")
            .translation("livingwind.config.windblownWaterWaves")
            .define("waterWaves", true);
        WINDBLOWN_WIND_MULTIPLIER = b.comment("Intensity multiplier; Windblown's own wind strength slider still applies.")
            .translation("livingwind.config.windblownMultiplier")
            .defineInRange("windMultiplier", 1.0, 0.0, 5.0);
        b.pop();

        b.comment("Interactive Foliage 2.2.0 GPU grass-sway integration.")
            .translation("livingwind.config.section.interactiveFoliage")
            .push("interactiveFoliage");
        INTERACTIVE_FOLIAGE_WIND_COMPAT = b.comment("Use Living Wind direction and strength for Interactive Foliage's grass waving. Enable Weather Wind in Interactive Foliage. Its entity interactions are unchanged.")
            .translation("livingwind.config.interactiveFoliageWind")
            .define("enabled", true);
        b.pop();

        b.comment("Optional The Beyond 1.0.x wind-particle steering; leaves its storm sky, sounds and gameplay untouched.")
            .translation("livingwind.config.section.theBeyond")
            .push("theBeyond");
        BEYOND_WIND_PARTICLE_COMPAT = b.comment("Steer The Beyond's decorative wind streaks with Living Wind when it has wind in the End. Other The Beyond particles and effects stay unchanged.")
            .translation("livingwind.config.theBeyondParticleSteering")
            .define("steerWindParticles", true);
        b.pop();

        b.comment("Optional Grassier Grass 1.4.5 shader/compute grass and plant wind. All other Grassier Grass animation and trails remain unchanged.")
            .translation("livingwind.config.section.grassierGrass")
            .push("grassierGrass");
        GRASSIER_GRASS_WIND_COMPAT = b.comment("Drive Grassier Grass blade lean, plant sway, rolling noise field and flying grass blades using Living Wind direction and strength. OFF restores Grassier Grass's original wind. No hard dependency.")
            .translation("livingwind.config.grassierGrassWindEnabled")
            .define("enabled", true);
        GRASSIER_GRASS_WIND_MULTIPLIER = b.comment("Grassier Grass bending and wind-driven detached blade density; 1.0 matches Living Wind strength, 0 disables wind bending (interaction trails remain).")
            .translation("livingwind.config.grassierGrassWindMultiplier")
            .defineInRange("windMultiplier", 1.0, 0.0, 5.0);
        GRASSIER_GRASS_WAVE_SPEED_MULTIPLIER = b.comment("Rolling wind noise travel speed only; does not modify blade bend strength or flutter. 0 freezes the travelling field wave while allowing gust-induced bending.")
            .translation("livingwind.config.grassierGrassWaveSpeedMultiplier")
            .defineInRange("waveSpeedMultiplier", 1.0, 0.0, 5.0);
        b.pop();

        b.comment("Weather Glass client wind integration.").translation("livingwind.config.section.weatherGlass").push("weatherGlass");
        WEATHER_GLASS = b.comment("Use outdoor wind for rain and sand on glass. Enable Wind in Weather Glass too. Disable here to restore its own providers.")
            .translation("livingwind.config.weatherGlassEnabled").define("enabled", true);
        WEATHER_GLASS_SCALE = b.comment("Wind response multiplier for Weather Glass.")
            .translation("livingwind.config.weatherGlassScale").defineInRange("strengthMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Elytra Physics client wind integration.").translation("livingwind.config.section.elytraPhysics").push("elytraPhysics");
        ELYTRA_PHYSICS = b.comment("Let exposed folded wings sway in wind. Gliding and flight speed are unchanged.")
            .translation("livingwind.config.elytraPhysicsEnabled").define("enabled", true);
        ELYTRA_PHYSICS_SCALE = b.comment("Wind response multiplier for Elytra Physics.")
            .translation("livingwind.config.elytraPhysicsScale").defineInRange("strengthMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Physics Mod client wind integration.").translation("livingwind.config.section.physicsMod").push("physicsMod");
        PHYSICS_MOD_ENABLED = b.comment("Use Living Wind direction and strength for Physics Mod. Disable to restore its weather settings.")
            .translation("livingwind.config.physicsModEnabled").define("enabled", true);
        PHYSICS_MOD_STRENGTH = b.comment("Scale Physics Mod wind. Zero stops wind forces.")
            .translation("livingwind.config.physicsModStrength").defineInRange("strengthMultiplier", 1.0, 0.0, 5.0);
        PHYSICS_MOD_TURBULENCE = b.comment("Keep Physics Mod's local variations in horizontal force and vertical lift.")
            .translation("livingwind.config.physicsModTurbulence").define("preserveTurbulence", true);
        b.pop();

        b.comment("Supplementaries wind vane animation compatibility.")
            .translation("livingwind.config.section.supplementaries")
            .push("supplementaries");
        SUPPLEMENTARIES_WIND_VANE_COMPAT = b.comment("Steer Supplementaries wind vanes using Living Wind's synchronized wind direction and local shelter. The original Supplementaries redstone behavior is unchanged.")
            .translation("livingwind.config.supplementariesVane")
            .define("windVane", true);
        b.pop();

        b.pop();

        b.comment("Client-side wind ambience. Uses the final altitude/shelter-adjusted wind strength.")
            .translation("livingwind.config.section.windAudio")
            .push("windAudio");
        WIND_AUDIO_ENABLED = b.comment("Play Living Wind's wind ambience. Disable to silence all its wind sounds.")
            .translation("livingwind.config.windAudioEnabled")
            .define("enabled", true);
        WIND_AUDIO_VOLUME = b.comment(
                "Overall volume for Living Wind wind, gust and environment sounds. Minecraft Ambient volume still applies.",
                "1.00 is the calibrated normal Living Wind volume."
            )
            .translation("livingwind.config.windAudioVolume")
            .defineInRange("volume", 1.00, 0.0, 3.0);
        WIND_AUDIO_DIRECTIONAL_ENABLED = b.comment("Layer subtle, spatialized mono airflow and wind gusts over the full stereo wind soundscape. Turning toward the wind changes their direction. Stereo ambience remains unchanged.")
            .translation("livingwind.config.windAudioDirectional")
            .define("directionalWind", true);
        WIND_AUDIO_DIRECTIONAL_VOLUME = b.comment("Strength of the quiet upwind spatial layer and its directional gust accents. Set to 0 for no directional layer (gusts stay centered only when directional wind is disabled).")
            .translation("livingwind.config.windAudioDirectionalVolume")
            .defineInRange("directionalWindVolume", 1.0, 0.0, 3.0);
        WIND_AUDIO_GUSTS = b.comment("Allow occasional gust accents synchronized to server gusts.")
            .translation("livingwind.config.windAudioGusts")
            .define("gustAccents", true);
        WIND_AUDIO_ENVIRONMENTAL = b.comment("Allow nearby leaves, high mountains, snow and desert sound accents.")
            .translation("livingwind.config.windAudioEnvironment")
            .define("environmentalAccents", true);
        WIND_AUDIO_MODE = b.comment("Choose which mod supplies wind audio when Ambient Sounds is installed. LIVING_WIND - Plays only Living Wind's wind sounds. AMBIENT_SOUNDS - Plays only Ambient Sounds's wind sounds. BOTH - Plays both wind sound systems.")
            .translation("livingwind.config.windAudioMode")
            .defineEnum("ambientSoundsMode", WindAudioMode.LIVING_WIND);
        DYNAMIC_SURROUNDINGS_WIND_MODE = b.comment(
                "Choose which mod supplies wind audio when Dynamic Surroundings is installed.",
                "LIVING_WIND (default): only Living Wind wind. DYNAMIC_SURROUNDINGS: only Dynamic Surroundings wind. BOTH: both wind soundtracks.",
                "Only Dynamic Surroundings biome wind loops are affected; its other sounds, waterfalls and reverb remain active.",
                "This selection is independent of the Ambient Sounds wind-audio mode."
            )
            .translation("livingwind.config.dynamicSurroundingsWindMode")
            .defineEnum("dynamicSurroundingsWindMode", DynamicSurroundingsWindMode.LIVING_WIND);
        AMBI_WIND_MODE = b.comment(
                "Choose which mod supplies wind audio when AmbiMod is installed.",
                "LIVING_WIND (default): only Living Wind wind. AMBI: only Ambi wind. BOTH: both wind soundtracks.",
                "Only Ambi's wind loop is affected. Its birds, weather, ocean, caves and other ambience stay enabled.",
                "This selection is independent of the Ambient Sounds and Dynamic Surroundings wind modes."
            )
            .translation("livingwind.config.ambiWindMode")
            .defineEnum("ambiWindMode", AmbiWindMode.LIVING_WIND);
        b.pop();

        b.comment("Reduce effective visual wind in enclosed spaces.")
            .translation("livingwind.config.section.exposure")
            .push("exposure");
        WIND_POINTER_POINTS_DOWNWIND = b.comment("Choose whether the Wind Pointer points into the wind or downwind.").translation("livingwind.config.windPointerPointsDownwind").define("windPointerPointsDownwind", false);
        PINWHEEL_RANDOM_TILT = b.comment("Give placed pinwheels a small stable random tilt. Wall mounts retain their upward angle.").translation("livingwind.config.pinwheelRandomTilt").define("pinwheelRandomTilt", true);
        WIND_VANE_POINTS_DOWNWIND = b.comment("Point Living Wind and compatible Supplementaries vanes downwind. Redstone stays unchanged.")
            .translation("livingwind.config.windVanePointsDownwind")
            .define("windVanePointsDownwind", false);
        WINDMILL_POINTS_DOWNWIND = b.comment("Choose whether Living Wind windmill heads face into the wind or downwind. Visual only; redstone strength is unchanged.")
            .translation("livingwind.config.windmillPointsDownwind")
            .define("windmillPointsDownwind", false);
        REDUCE_WIND_INDOORS = b.comment("Enable location-aware wind shelter for indoor audio and particles. Uses a bounded cache; never scans rooms.")
            .translation("livingwind.config.reduceWindIndoors")
            .define("reduceWindIndoors", true);
        SHELTER_BLOCK_OVERRIDES = b.comment("Client-side shelter overrides: modid:block=BLOCKING or PERMEABLE. Empty uses automatic collision detection. Affects visual wind, audio and client-local shelter sampling.")
            .translation("livingwind.config.shelterBlockOverrides")
            .defineListAllowEmpty("shelterBlockOverrides", List.of(), () -> "minecraft:glass=BLOCKING", com.macatmovie.livingwind.client.ShelterBlockOverrides::validEntry);
        SHELTER_EFFECTIVENESS = b.comment("How strongly shelter blocks wind (0 = off, 1 = fully sheltered in sealed rooms).")
            .translation("livingwind.config.shelterEffectiveness")
            .defineInRange("shelterEffectiveness", 1.0, 0.0, 1.0);
        INDOOR_AUDIO_ATTENUATION = b.comment("Additional wind-audio volume retained when fully indoors (0 = silent, 1 = no extra muffling).")
            .translation("livingwind.config.indoorAudioAttenuation")
            .defineInRange("indoorAudioAttenuation", 0.10, 0.0, 1.0);
        SHELTER_LOW_COST = b.comment("Reduce shelter block probes per tick; updates around particles may take a little longer.")
            .translation("livingwind.config.shelterLowCost")
            .define("shelterLowCost", false);
        SABLE_SUBLEVEL_SHELTER = b.comment("Account for moving Sable/Aeronautics roofs and walls when fading wind audio around the player. Only checks nearby sub-levels every five active client ticks; requires Sable.")
            .translation("livingwind.config.sableSublevelShelter")
            .define("sableSublevelShelter", true);
        b.pop();

        b.comment("Developer/testing readouts.")
            .translation("livingwind.config.section.debug")
            .push("debug");
        DEBUG_HUD = b.comment("Legacy debug HUD toggle for existing configuration files. Use hudMode instead.")
            .translation("livingwind.config.showHud")
            .define("showHud", false);
        DEBUG_HUD_MODE = b.comment("OFF: no overlay; SIMPLE: basic wind and daily profile; ALL: detailed wind simulation; PARTICLES: particle diagnostics; AUDIO: sound diagnostics.")
            .translation("livingwind.config.hudMode")
            .defineEnum("hudMode", DebugHudMode.OFF);
        WIND_AUDIO_DEBUG_MODE = b.comment(
                "Diagnostic audio isolation for Living Wind only. NORMAL: regular stereo and directional mix; STEREO_ONLY: stereo wind beds, without extra accents; DIRECTIONAL_ONLY: spatial mono wind and gusts only.",
                "Reset to NORMAL after testing. This does not affect other ambience mods."
            )
            .translation("livingwind.config.windAudioDebugMode")
            .defineEnum("windAudioDebugMode", WindAudioDebugMode.NORMAL);
        b.pop();
        SPEC = b.build();
    }

    private static boolean isResponseEntry(Object value) {
        if (!(value instanceof String raw)) return false;
        int eq = raw.lastIndexOf('=');
        if (eq <= 0 || eq >= raw.length() - 1) return false;
        Identifier id = Identifier.tryParse(raw.substring(0, eq).trim());
        if (id == null) return false;
        try {
            double multiplier = Double.parseDouble(raw.substring(eq + 1).trim());
            return Double.isFinite(multiplier) && multiplier >= 0.0 && multiplier <= 10.0;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    /** Preserve old showHud=true as ALL until the user picks a new mode. */
    public static DebugHudMode debugHudMode() {
        DebugHudMode selected = DEBUG_HUD_MODE.get();
        return selected == DebugHudMode.OFF && DEBUG_HUD.get() ? DebugHudMode.ALL : selected;
    }

    /** Changing modes retires the legacy boolean so OFF always means OFF. */
    public static void setDebugHudMode(DebugHudMode mode) {
        DEBUG_HUD_MODE.set(mode);
        if (DEBUG_HUD.get()) DEBUG_HUD.set(false);
    }

    private ClientWindConfig() {}
}
