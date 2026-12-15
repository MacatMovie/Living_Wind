package com.macatmovie.livingwind.config;

import java.util.List;
import com.macatmovie.livingwind.wind.WindDimensionSettings;
import net.minecraft.resources.ResourceLocation;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class WindConfig {
    public static final ModConfigSpec.IntValue BALLOONS_PER_FENCE;
    public static final ModConfigSpec.DoubleValue BALLOON_SPACING;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_ANCHORS;
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue COLD_SWEAT_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue COLD_SWEAT_WIND_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue COLD_SWEAT_MAX_CHILL_C;
    public static final ModConfigSpec.DoubleValue MIN_BASE_STRENGTH;
    public static final ModConfigSpec.DoubleValue MAX_BASE_STRENGTH;
    public static final ModConfigSpec.DoubleValue MAX_EFFECTIVE_STRENGTH;
    public static final ModConfigSpec.DoubleValue GLOBAL_STRENGTH_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue RAIN_STRENGTH_BONUS;
    public static final ModConfigSpec.DoubleValue THUNDER_STRENGTH_BONUS;
    public static final ModConfigSpec.BooleanValue WEATHER_STRENGTH_RANGES_ENABLED;
    public static final ModConfigSpec.DoubleValue CLEAR_WEATHER_MIN_STRENGTH;
    public static final ModConfigSpec.DoubleValue CLEAR_WEATHER_MAX_STRENGTH;
    public static final ModConfigSpec.DoubleValue RAIN_WEATHER_MIN_STRENGTH;
    public static final ModConfigSpec.DoubleValue RAIN_WEATHER_MAX_STRENGTH;
    public static final ModConfigSpec.DoubleValue THUNDER_WEATHER_MIN_STRENGTH;
    public static final ModConfigSpec.DoubleValue THUNDER_WEATHER_MAX_STRENGTH;
    public static final ModConfigSpec.DoubleValue WEATHER_STRENGTH_FLUCTUATION;
    public static final ModConfigSpec.DoubleValue CALM_DAY_CHANCE;
    public static final ModConfigSpec.BooleanValue BREEZY_DAYS_ENABLED;
    public static final ModConfigSpec.DoubleValue INTRO_GRACE_PERIOD_DAYS;
    public static final ModConfigSpec.DoubleValue BREEZY_DAY_CHANCE;
    public static final ModConfigSpec.DoubleValue WINDY_PERIOD_CHANCE;
    public static final ModConfigSpec.BooleanValue GUST_CLUSTERS_ENABLED;
    public static final ModConfigSpec.DoubleValue GUST_CLUSTER_CHANCE_MULTIPLIER;
    public static final ModConfigSpec.IntValue WINDY_PERIOD_MIN_TICKS;
    public static final ModConfigSpec.IntValue WINDY_PERIOD_MAX_TICKS;
    public static final ModConfigSpec.DoubleValue PRE_STORM_FRONT_CHANCE;
    public static final ModConfigSpec.IntValue PRE_STORM_LEAD_TICKS;
    public static final ModConfigSpec.IntValue SYNC_INTERVAL_TICKS;
    public static final ModConfigSpec.BooleanValue CREATE_WINDMILLS_ENABLED;
    public static final ModConfigSpec.DoubleValue CREATE_WINDMILL_MIN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue CREATE_WINDMILL_MAX_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue CREATE_WINDMILL_RPM_STEP;
    public static final ModConfigSpec.DoubleValue CREATE_WINDMILL_MIN_RPM_CHANGE;
    public static final ModConfigSpec.DoubleValue CREATE_WINDMILL_MAX_CHANGE_PER_UPDATE;
    public static final ModConfigSpec.IntValue CREATE_WINDMILL_UPDATE_TICKS;
    public static final ModConfigSpec.BooleanValue SMALL_SHIPS_WIND_ENABLED;
    public static final ModConfigSpec.BooleanValue TREASURE_BALLOONS_WIND_ENABLED;
    public static final ModConfigSpec.BooleanValue DELIGHT_OF_FLIGHT_BALLOON_WIND_ENABLED;
    public static final ModConfigSpec.BooleanValue IV_ENABLED;
    public static final ModConfigSpec.DoubleValue IV_SCALE;
    public static final ModConfigSpec.BooleanValue IV_DEBUG;
    public static final ModConfigSpec.BooleanValue SUPERB_WARFARE_AIRCRAFT_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue SUPERB_WARFARE_AIRCRAFT_WIND_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue DELIGHT_OF_FLIGHT_BALLOON_WIND_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue TREASURE_BALLOONS_WIND_MULTIPLIER;

    public static final ModConfigSpec.BooleanValue AERONAUTICS_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue AERONAUTICS_WIND_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue AERONAUTICS_ORDINARY_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue AERONAUTICS_ORDINARY_WIND_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue AERONAUTICS_KINETIC_BEARING_ENABLED;
    public static final ModConfigSpec.BooleanValue AERONAUTICS_KINETIC_BEARING_DEBUG;
    public static final ModConfigSpec.DoubleValue AERONAUTICS_KINETIC_BEARING_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue HIGH_SEAS_WIND_ENABLED;
    public static final ModConfigSpec.BooleanValue BEYOND_END_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue BEYOND_BIOME_WIND_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue BEYOND_STORM_WIND_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue CREATE_ATMOSPHERICS_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue CREATE_ATMOSPHERICS_WIND_MULTIPLIER;

    public static final ModConfigSpec.BooleanValue MEKANISM_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue MEKANISM_WIND_INFLUENCE;
    public static final ModConfigSpec.BooleanValue IE_WINDMILL_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue IE_WINDMILL_WIND_INFLUENCE;
    public static final ModConfigSpec.BooleanValue IE_GLIDER_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue IE_GLIDER_WIND_INFLUENCE;
    public static final ModConfigSpec.BooleanValue GLIDER_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue GLIDER_WIND_INFLUENCE;
    public static final ModConfigSpec.BooleanValue IMMERSIVE_AIRCRAFT_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue IMMERSIVE_AIRCRAFT_WIND_INFLUENCE;
    public static final ModConfigSpec.BooleanValue ENTITY_WIND_ENABLED;
    public static final ModConfigSpec.BooleanValue ENTITY_WIND_CHECK_SHELTER;
    public static final ModConfigSpec.DoubleValue ENTITY_WIND_CLEAR_WEATHER_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ENTITY_WIND_RAIN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ENTITY_WIND_THUNDER_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue ENTITY_WIND_PLAYERS;
    public static final ModConfigSpec.BooleanValue ENTITY_WIND_MOBS;
    public static final ModConfigSpec.BooleanValue ENTITY_WIND_PROJECTILES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ENTITY_WIND_BLACKLIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ENTITY_WIND_BLACKLIST_EXCEPTIONS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ENTITY_WIND_MULTIPLIERS;
    public static final ModConfigSpec.DoubleValue PLAYER_GROUND_WIND_THRESHOLD;
    public static final ModConfigSpec.DoubleValue PLAYER_AIR_WIND_THRESHOLD;
    public static final ModConfigSpec.EnumValue<com.macatmovie.livingwind.wind.GroundedWindMode> PLAYER_GROUNDED_WIND_MODE;
    public static final ModConfigSpec.EnumValue<com.macatmovie.livingwind.wind.GroundedWindMode> MOB_GROUNDED_WIND_MODE;
    public static final ModConfigSpec.DoubleValue MOB_DIRECTIONAL_MULTIPLIER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SERVER_SHELTER_BLOCK_OVERRIDES;
    public static final ModConfigSpec.BooleanValue PLAYER_DIRECTIONAL_WIND;
    public static final ModConfigSpec.DoubleValue PLAYER_DIRECTIONAL_MULTIPLIER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ENTITY_WIND_PROJECTILE_BLACKLIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ENTITY_WIND_PROJECTILE_BLACKLIST_EXCEPTIONS;
    public static final ModConfigSpec.BooleanValue ENTITY_WIND_BOATS;
    public static final ModConfigSpec.BooleanValue ENTITY_WIND_DROPPED_ITEMS;
    public static final ModConfigSpec.DoubleValue ENTITY_WIND_PLAYER_GROUNDED_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ENTITY_WIND_PLAYER_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ENTITY_WIND_MOB_GROUNDED_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ENTITY_WIND_MOB_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ENTITY_WIND_PROJECTILE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ENTITY_WIND_BOAT_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ENTITY_WIND_DROPPED_ITEM_MULTIPLIER;

    public static final ModConfigSpec.BooleanValue SEASONAL_WIND_ENABLED;
    public static final ModConfigSpec.DoubleValue SEASONAL_WIND_INTENSITY;

    public enum NetherWindMode { DISABLED, REDUCED_GUSTY, NORMAL }
    public enum EndWindMode { DISABLED, VERY_WEAK, NORMAL }
    public static final ModConfigSpec.EnumValue<NetherWindMode> NETHER_WIND_MODE;
    public static final ModConfigSpec.EnumValue<EndWindMode> END_WIND_MODE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DIMENSION_BLACKLIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DIMENSION_MODES;
    public static final ModConfigSpec.EnumValue<WindDimensionSettings.Mode> DEFAULT_DIMENSION_MODE;
    public static final ModConfigSpec.BooleanValue ALTITUDE_SCALING_ENABLED;
    public static final ModConfigSpec.IntValue ALTITUDE_MIN_Y;
    public static final ModConfigSpec.IntValue ALTITUDE_MAX_Y;
    public static final ModConfigSpec.DoubleValue ALTITUDE_MIN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue ALTITUDE_MAX_MULTIPLIER;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Core synchronized wind simulation values.")
            .translation("livingwind.config.section.wind")
            .push("wind");
        MIN_BASE_STRENGTH = b.comment("Lowest ordinary clear-weather base wind target.")
            .translation("livingwind.config.minimumBaseStrength")
            .defineInRange("minimumBaseStrength", 0.04, 0.0, 1.5);
        MAX_BASE_STRENGTH = b.comment("Highest ordinary clear-weather base wind target before events/weather.")
            .translation("livingwind.config.maximumBaseStrength")
            .defineInRange("maximumBaseStrength", 0.48, 0.0, 1.5);
        MAX_EFFECTIVE_STRENGTH = b.comment("Simulation cap after weather, events and gusts are combined, before the global multiplier.")
            .translation("livingwind.config.maximumEffectiveStrength")
            .defineInRange("maximumEffectiveStrength", 1.60, 0.25, 2.5);
        GLOBAL_STRENGTH_MULTIPLIER = b.comment(
                "Final multiplier applied to the whole synchronized wind result.",
                "1.30 makes every wind state, including extreme storms and gusts, 30% stronger."
            )
            .translation("livingwind.config.globalStrengthMultiplier")
            .defineInRange("globalStrengthMultiplier", 1.30, 0.25, 2.5);
        b.pop();

        b.comment("How vanilla rain and thunder influence Living Wind.")
            .translation("livingwind.config.section.weather")
            .push("weather");
        RAIN_STRENGTH_BONUS = b.comment("Bias added while raining. Turbulence and gusts remain irregular.")
            .translation("livingwind.config.rainStrengthBonus")
            .defineInRange("rainStrengthBonus", 0.24, 0.0, 1.5);
        THUNDER_STRENGTH_BONUS = b.comment("Additional bias while thundering.")
            .translation("livingwind.config.thunderStrengthBonus")
            .defineInRange("thunderStrengthBonus", 0.44, 0.0, 1.5);
        WEATHER_STRENGTH_RANGES_ENABLED = b.comment(
                "Use separate background wind strength ranges for clear weather, rain and thunderstorms.",
                "OFF by default - the original weather bonuses and wind simulation remain unchanged.",
                "Gusts, pre-storm fronts, manual windy events and the global strength multiplier still apply separately."
            )
            .translation("livingwind.config.weatherStrengthRangesEnabled")
            .define("useStrengthRanges", false);
        CLEAR_WEATHER_MIN_STRENGTH = b.comment("Minimum ordinary wind strength in clear weather, before global scaling and gusts.")
            .translation("livingwind.config.clearWeatherMinStrength")
            .defineInRange("clearMinimumStrength", 0.05, 0.0, 2.5);
        CLEAR_WEATHER_MAX_STRENGTH = b.comment("Maximum ordinary wind strength in clear weather. Set equal to the minimum for steady background wind.")
            .translation("livingwind.config.clearWeatherMaxStrength")
            .defineInRange("clearMaximumStrength", 0.40, 0.0, 2.5);
        RAIN_WEATHER_MIN_STRENGTH = b.comment("Minimum ordinary wind strength during rain, before global scaling and gusts.")
            .translation("livingwind.config.rainWeatherMinStrength")
            .defineInRange("rainMinimumStrength", 0.30, 0.0, 2.5);
        RAIN_WEATHER_MAX_STRENGTH = b.comment("Maximum ordinary wind strength during rain. Set equal to the minimum for steady background wind.")
            .translation("livingwind.config.rainWeatherMaxStrength")
            .defineInRange("rainMaximumStrength", 0.85, 0.0, 2.5);
        THUNDER_WEATHER_MIN_STRENGTH = b.comment("Minimum ordinary wind strength during thunderstorms, before global scaling and gusts.")
            .translation("livingwind.config.thunderWeatherMinStrength")
            .defineInRange("thunderMinimumStrength", 0.65, 0.0, 2.5);
        THUNDER_WEATHER_MAX_STRENGTH = b.comment("Maximum ordinary wind strength during thunderstorms. Set equal to the minimum for steady background wind.")
            .translation("livingwind.config.thunderWeatherMaxStrength")
            .defineInRange("thunderMaximumStrength", 1.35, 0.0, 2.5);
        WEATHER_STRENGTH_FLUCTUATION = b.comment(
                "Ordinary wind strength fluctuation (0 = steady, 1 = full natural variation).",
                "When custom weather ranges are enabled, this controls the movement inside each range.",
                "Does not suppress gusts, pre-storm fronts, commands, wind direction changes or weather transitions."
            )
            .translation("livingwind.config.weatherStrengthFluctuation")
            .defineInRange("strengthFluctuation", 1.0, 0.0, 1.0);
        PRE_STORM_FRONT_CHANCE = b.comment("Chance an approaching scheduled rain transition creates a pre-storm wind front.")
            .translation("livingwind.config.preStormFrontChance")
            .defineInRange("preStormFrontChance", 0.58, 0.0, 1.0);
        PRE_STORM_LEAD_TICKS = b.comment("How early a pre-storm front may begin. 1000 ticks is one Minecraft hour.")
            .translation("livingwind.config.preStormLeadTicks")
            .defineInRange("preStormLeadTicks", 2400, 200, 12000);
        b.pop();

        b.comment("Occasional naturally windy periods independent of storms.")
            .translation("livingwind.config.section.events")
            .push("events");
        CALM_DAY_CHANCE = b.comment(
                "Chance each day of a genuinely calm atmospheric profile.",
                "Calm days do not also roll a naturally windy period. Storms and commands can still bring wind."
            )
            .translation("livingwind.config.calmDayChance")
            .defineInRange("calmDayChance", 0.09, 0.0, 1.0);
        INTRO_GRACE_PERIOD_DAYS = b.comment(
                "Introductory grace period for worlds where Living Wind has never run before, measured in elapsed game ticks (24000 per day).",
                "Suppresses natural Breezy Days and scheduled Windy Periods; ordinary wind, gusts, weather and commands still work.",
                "Zero disables it. Fractional days are supported. Reducing this value shortens an active grace period; increasing it does not restart or extend one."
            )
            .translation("livingwind.config.introGracePeriodDays")
            .defineInRange("introGracePeriodDays", 3.0, 0.0, 30.0);
        BREEZY_DAYS_ENABLED = b.comment("Enable Breezy Days. Disabling this also ends an active Breezy Day and prevents manually forcing one.")
            .translation("livingwind.config.breezyDaysEnabled")
            .define("breezyDaysEnabled", true);
        BREEZY_DAY_CHANCE = b.comment(
                "Chance each day of a sustained breezy atmospheric profile (after the calm-day roll).",
                "Calm and breezy shares are mutually exclusive; their total should not exceed 1.0.",
                "Natural Breezy Days cannot occur on the day after a Breezy Day. Set this chance to zero to disable natural Breezy Days."
            )
            .translation("livingwind.config.breezyDayChance")
            .defineInRange("breezyDayChance", 0.26, 0.0, 1.0);
        WINDY_PERIOD_CHANCE = b.comment("Chance per Minecraft day to schedule a naturally windy period.")
            .translation("livingwind.config.windyPeriodChance")
            .defineInRange("windyPeriodChance", 0.55, 0.0, 1.0);
        WINDY_PERIOD_MIN_TICKS = b.comment("Minimum duration of a naturally windy period in ticks.")
            .translation("livingwind.config.windyPeriodMinTicks")
            .defineInRange("windyPeriodMinTicks", 3000, 200, 24000);
        WINDY_PERIOD_MAX_TICKS = b.comment("Maximum duration of a naturally windy period in ticks.")
            .translation("livingwind.config.windyPeriodMaxTicks")
            .defineInRange("windyPeriodMaxTicks", 7200, 200, 24000);
        GUST_CLUSTERS_ENABLED = b.comment("Allow occasional clusters of 2-5 back-to-back natural gusts; does not change normal gust scheduling.")
            .translation("livingwind.config.gustClustersEnabled")
            .define("gustClustersEnabled", true);
        GUST_CLUSTER_CHANCE_MULTIPLIER = b.comment("Multiplier for the chance that a natural gust starts a cluster. 0 disables new clusters, 1 is the default.")
            .translation("livingwind.config.gustClusterChanceMultiplier")
            .defineInRange("gustClusterChanceMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Optional Overworld altitude scaling. Higher exposed terrain can experience stronger wind while the shared atmospheric direction/state remains the same.")
            .translation("livingwind.config.section.altitude")
            .push("altitude");
        ALTITUDE_SCALING_ENABLED = b.comment("Enable stronger local wind at higher Y levels in the Overworld.")
            .translation("livingwind.config.altitudeScalingEnabled")
            .define("enabled", true);
        ALTITUDE_MIN_Y = b.comment("Y level where the minimum altitude multiplier applies. Below this height the minimum multiplier is retained.")
            .translation("livingwind.config.altitudeMinY")
            .defineInRange("minimumY", 64, -64, 320);
        ALTITUDE_MAX_Y = b.comment("Y level where the maximum altitude multiplier is reached. Above it the maximum multiplier is retained.")
            .translation("livingwind.config.altitudeMaxY")
            .defineInRange("maximumY", 192, -64, 512);
        ALTITUDE_MIN_MULTIPLIER = b.comment("Wind multiplier at/below minimumY.")
            .translation("livingwind.config.altitudeMinMultiplier")
            .defineInRange("minimumMultiplier", 1.0, 0.0, 3.0);
        ALTITUDE_MAX_MULTIPLIER = b.comment("Wind multiplier at/above maximumY.")
            .translation("livingwind.config.altitudeMaxMultiplier")
            .defineInRange("maximumMultiplier", 1.35, 0.0, 3.0);
        b.pop();

        b.comment("Dimension-specific simulation. Weather bonuses are never applied in the Nether or End.")
            .translation("livingwind.config.section.dimensions")
            .push("dimensions");
        NETHER_WIND_MODE = b.comment("DISABLED = no wind; REDUCED_GUSTY = weaker background, more pronounced gusts; NORMAL = unmodified simulation.")
            .translation("livingwind.config.netherWindMode")
            .defineEnum("netherWindMode", NetherWindMode.REDUCED_GUSTY);
        END_WIND_MODE = b.comment("DISABLED = no wind; VERY_WEAK = faint air with very gradual directional shifts; NORMAL = unmodified simulation.")
            .translation("livingwind.config.endWindMode")
            .defineEnum("endWindMode", EndWindMode.DISABLED);
        DIMENSION_BLACKLIST = b.comment("Dimension IDs with Living Wind completely disabled (e.g. modid:dimension). Overrides Nether/End settings and forced wind commands.")
            .translation("livingwind.config.dimensionBlacklist")
            .defineListAllowEmpty("dimensionBlacklist", List.<String>of(), () -> "modid:dimension",
                entry -> entry instanceof String id && ResourceLocation.tryParse(id) != null);
        DIMENSION_MODES = b.comment("Dimension modes as modid:dimension=MODE. Valid modes: NORMAL, STRONG, VERY_STRONG, REDUCED_GUSTY, VERY_WEAK, DISABLED. Entries override the legacy blacklist and vanilla mode values.")
            .translation("livingwind.config.dimensionModes")
            .defineListAllowEmpty("dimensionModes", List.<String>of(), () -> "modid:dimension=NORMAL",
                entry -> WindDimensionSettings.validEntry(entry));
        DEFAULT_DIMENSION_MODE = b.comment("Wind behavior of dimensions not explicitly listed (vanilla Nether and End retain their previous modes until overridden).")
            .translation("livingwind.config.defaultDimensionMode")
            .defineEnum("defaultDimensionMode", WindDimensionSettings.Mode.NORMAL);
        b.pop();

        b.comment("Optional Cold Sweat wind chill. Disabled by default; only affects exposed survival players.")
            .translation("livingwind.config.section.coldSweatWind")
            .push("coldSweatWind");
        COLD_SWEAT_WIND_ENABLED = b.comment("Apply wind chill to Cold Sweat's world temperature. Shelter, water and calm wind eliminate this effect. Independent of Entity Wind.")
            .translation("livingwind.config.coldSweatWindEnabled")
            .define("enabled", false);
        COLD_SWEAT_WIND_MULTIPLIER = b.comment("Cooling intensity: 0 disables cooling, 1 is balanced, 3 is triple intensity. Maximum reduction still applies.")
            .translation("livingwind.config.coldSweatWindMultiplier")
            .defineInRange("windChillMultiplier", 1.0, 0.0, 3.0);
        COLD_SWEAT_MAX_CHILL_C = b.comment("Maximum wind chill in degrees Celsius (temperature difference, not absolute temperature).")
            .translation("livingwind.config.coldSweatMaxChillC")
            .defineInRange("maxChillCelsius", 5.0, 0.0, 15.0);
        b.pop();

        b.comment("Optional Serene Seasons / Ecliptic Seasons seasonal atmosphere. Server controls affect the synchronized wind for every player.")
            .translation("livingwind.config.section.seasonalCompatibility")
            .push("seasonalCompatibility");
        SEASONAL_WIND_ENABLED = b.comment("Adjust background wind and natural gust frequency/intensity across the four seasons. Respects manual wind commands and dimensions without seasons.")
            .translation("livingwind.config.seasonalWindEnabled")
            .define("seasonalWindEnabled", true);
        SEASONAL_WIND_INTENSITY = b.comment("Scale seasonal wind differences: 0 = normal Living Wind all year, 1 = balanced seasons, 2 = exaggerated seasonal changes.")
            .translation("livingwind.config.seasonalWindIntensity")
            .defineInRange("seasonalWindIntensity", 1.0, 0.0, 2.0);
        b.pop();

        b.comment("Optional directional wind for deployed gliders from Gliders, Reliable Gliders, Paraglider, SkyLands and Icy's Better Horses. Independent of Entity Wind; affects actively gliding players and stabilizer-equipped horses.")
            .translation("livingwind.config.section.gliderWind")
            .push("gliderWind");
        GLIDER_WIND_ENABLED = b.comment("Let wind push actively gliding players and horses equipped with Icy's stabilizer. Handles headwinds, tailwinds and sideways drift without stacking normal Entity Wind.")
            .translation("livingwind.config.gliderWindEnabled")
            .define("enabled", true);
        GLIDER_WIND_INFLUENCE = b.comment("Strength of the glider-only wind effect. 0 disables movement, 1 is balanced; higher values are stronger. The effect is smooth and capped.")
            .translation("livingwind.config.gliderWindInfluence")
            .defineInRange("influence", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Optional Mekanism Generators wind power. Preserves native height and obstruction rules.")
            .translation("livingwind.config.section.mekanismWind")
            .push("mekanismWind");
        MEKANISM_WIND_ENABLED = b.comment("Scale Mekanism wind generation with Living Wind. OFF restores native generation.")
            .translation("livingwind.config.mekanismWindEnabled")
            .define("enabled", true);
        MEKANISM_WIND_INFLUENCE = b.comment("Production scale: 0 stops generation, 1 is balanced. Total wind factor is capped at 3.")
            .translation("livingwind.config.mekanismWindInfluence")
            .defineInRange("influence", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Optional wind integration for Immersive Engineering windmills and the equipped collapsible glider.")
            .translation("livingwind.config.section.immersiveEngineering")
            .push("immersiveEngineering");
        IE_WINDMILL_WIND_ENABLED = b.comment("Scale Immersive Engineering windmill rotation and dynamo output with Living Wind. OFF preserves native behavior and power networks.")
            .translation("livingwind.config.ieWindmillWindEnabled")
            .define("windmillEnabled", true);
        IE_WINDMILL_WIND_INFLUENCE = b.comment("Scale native windmill output according to wind strength. 0 stops rotation, 1 is balanced. Total factor is capped at 3.")
            .translation("livingwind.config.ieWindmillWindInfluence")
            .defineInRange("windmillInfluence", 1.0, 0.0, 3.0);
        IE_GLIDER_WIND_ENABLED = b.comment("Apply wind while actively flying with the collapsible glider, independent of Entity Wind.")
            .translation("livingwind.config.ieGliderWindEnabled")
            .define("enabled", true);
        IE_GLIDER_WIND_INFLUENCE = b.comment("Scale glider wind acceleration. 0 disables dedicated glider wind.")
            .translation("livingwind.config.ieGliderWindInfluence")
            .defineInRange("influence", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Optional wind integration for Immersive Aircraft. Independent of ordinary Entity Wind.")
            .translation("livingwind.config.section.immersiveAircraft")
            .push("immersiveAircraft");
        IMMERSIVE_AIRCRAFT_WIND_ENABLED = b.comment("Replace native random aircraft wind with Living Wind direction and turbulence while airborne. Disable to restore the mod's original wind.")
            .translation("livingwind.config.immersiveAircraftWindEnabled")
            .define("enabled", true);
        IMMERSIVE_AIRCRAFT_WIND_INFLUENCE = b.comment("Scale directional drift and turbulence. 0 restores original aircraft wind; 1 is the default.")
            .translation("livingwind.config.immersiveAircraftWindInfluence")
            .defineInRange("influence", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Optional physical wind on entities. Disabled by default; changes gameplay when enabled.")
            .translation("livingwind.config.section.entityWind")
            .push("entityWind");
        ENTITY_WIND_ENABLED = b.comment("Master switch: allow Living Wind to influence entity movement. OFF by default.")
            .translation("livingwind.config.entityWindEnabled")
            .define("enabled", false);
        ENTITY_WIND_CHECK_SHELTER = b.comment("Check outdoor exposure for wind-affected entities. Disable to skip per-entity sky checks for better performance, but entities can then be pushed indoors or underground. Does not change particle or sound shelter behavior.")
            .translation("livingwind.config.entityWindCheckShelter")
            .define("checkShelter", true);
        ENTITY_WIND_CLEAR_WEATHER_MULTIPLIER = b.comment(
                "Extra entity push multiplier during clear weather, applied on top of each entity type's own wind impact settings.",
                "0 = no entity push in clear weather, 1.0 = unchanged. Rain and thunder transitions blend smoothly. Only used if Entity Wind is enabled."
            )
            .translation("livingwind.config.entityWindClearWeatherMultiplier")
            .defineInRange("clearWeatherMultiplier", 1.0, 0.0, 5.0);
        ENTITY_WIND_RAIN_MULTIPLIER = b.comment(
                "Extra entity push multiplier during rain (all affected entity types). 1.0 keeps the original strength.",
                "Applied only to entity wind, not Living Wind's shared wind strength or particle physics."
            )
            .translation("livingwind.config.entityWindRainMultiplier")
            .defineInRange("rainMultiplier", 1.0, 0.0, 5.0);
        ENTITY_WIND_THUNDER_MULTIPLIER = b.comment(
                "Extra entity push multiplier during thunderstorms (all affected entity types). 1.0 keeps the original strength.",
                "Works independently of the Weather page's wind strength ranges and blends during weather transitions."
            )
            .translation("livingwind.config.entityWindThunderMultiplier")
            .defineInRange("thunderMultiplier", 1.0, 0.0, 5.0);
        ENTITY_WIND_PLAYERS = b.comment("Push survival/adventure players, with stronger effects while airborne. Creative/spectator and mounted players are excluded.")
            .translation("livingwind.config.entityWindPlayers")
            .define("players", true);
        ENTITY_WIND_PLAYER_GROUNDED_MULTIPLIER = b.comment("Wind force on grounded players, relative to the original 0.12 grounded factor. 2.5 is 2.5x stronger than before.")
            .translation("livingwind.config.entityWindPlayerGroundedMultiplier")
            .defineInRange("playerGroundedMultiplier", 2.5, 0.0, 5.0);
        ENTITY_WIND_PLAYER_MULTIPLIER = b.comment("Wind force on jumping/falling players. Existing playerMultiplier values are preserved. 0 disables airborne player push.")
            .translation("livingwind.config.entityWindPlayerMultiplier")
            .defineInRange("playerMultiplier", 1.0, 0.0, 5.0);
        PLAYER_GROUND_WIND_THRESHOLD = b.comment("Minimum local wind strength for grounded player movement.")
            .translation("livingwind.config.playerGroundWindThreshold")
            .defineInRange("playerGroundWindThreshold", 0.0, 0.0, 5.0);
        PLAYER_AIR_WIND_THRESHOLD = b.comment("Minimum local wind strength for airborne player movement.")
            .translation("livingwind.config.playerAirWindThreshold")
            .defineInRange("playerAirWindThreshold", 0.0, 0.0, 5.0);
        PLAYER_GROUNDED_WIND_MODE = b.comment("PUSH: wind physically moves you even when stationary, including sideways. DIRECTIONAL: walking with wind speeds you up; against wind slows you down; no passive drift. BOTH: combines both effects. OFF: no grounded wind. Airborne wind is independent.")
            .translation("livingwind.config.playerGroundedWindMode")
            .defineEnum("playerGroundedWindMode", com.macatmovie.livingwind.wind.GroundedWindMode.PUSH);
        MOB_GROUNDED_WIND_MODE = b.comment("PUSH: physically moves mobs. DIRECTIONAL: speeds up movement with wind and slows movement against it, without passive drift. BOTH: combines both effects. OFF: no grounded wind. Airborne wind is independent.")
            .translation("livingwind.config.mobGroundedWindMode")
            .defineEnum("mobGroundedWindMode", com.macatmovie.livingwind.wind.GroundedWindMode.PUSH);
        MOB_DIRECTIONAL_MULTIPLIER = b.comment("Scale headwind/tailwind effects on grounded mobs.")
            .translation("livingwind.config.mobDirectionalMultiplier")
            .defineInRange("mobDirectionalMultiplier", 1.0, 0.0, 3.0);
        SERVER_SHELTER_BLOCK_OVERRIDES = b.comment("Server-authoritative shelter block overrides, synchronized to clients. Up to 128 entries: modid:block=BLOCKING or PERMEABLE.")
            .translation("livingwind.config.serverShelterBlockOverrides")
            .defineListAllowEmpty("serverShelterBlockOverrides", List.of(), () -> "minecraft:glass=BLOCKING", com.macatmovie.livingwind.wind.ShelterRules::validEntry);
        PLAYER_DIRECTIONAL_WIND = b.comment("Legacy option: used only when grounded player wind mode is LEGACY. Replace moving-player push with directional speed influence.")
            .translation("livingwind.config.playerDirectionalWind")
            .define("playerDirectionalWind", false);
        PLAYER_DIRECTIONAL_MULTIPLIER = b.comment("Strength of directional grounded movement influence.")
            .translation("livingwind.config.playerDirectionalMultiplier")
            .defineInRange("playerDirectionalMultiplier", 1.0, 0.0, 3.0);
        ENTITY_WIND_MOBS = b.comment("Push mobs, especially while falling or jumping. Ground movement receives only a small push.")
            .translation("livingwind.config.entityWindMobs")
            .define("mobs", true);
        ENTITY_WIND_MOB_GROUNDED_MULTIPLIER = b.comment("Wind force on grounded mobs, relative to the original 0.12 grounded factor. 2.5 is 2.5x stronger than before.")
            .translation("livingwind.config.entityWindMobGroundedMultiplier")
            .defineInRange("mobGroundedMultiplier", 2.5, 0.0, 5.0);
        ENTITY_WIND_MOB_MULTIPLIER = b.comment("Wind force on airborne mobs. Existing mobMultiplier values are preserved. 0 disables airborne mob push.")
            .translation("livingwind.config.entityWindMobMultiplier")
            .defineInRange("mobMultiplier", 1.0, 0.0, 5.0);
        ENTITY_WIND_PROJECTILES = b.comment("Deflect moving projectiles while airborne, such as arrows, snowballs and thrown potions.")
            .translation("livingwind.config.entityWindProjectiles")
            .define("projectiles", true);
        ENTITY_WIND_PROJECTILE_MULTIPLIER = b.comment("Multiplier for wind deflection of projectiles. 0 disables the force for projectiles.")
            .translation("livingwind.config.entityWindProjectileMultiplier")
            .defineInRange("projectileMultiplier", 1.0, 0.0, 5.0);
        ENTITY_WIND_BLACKLIST = b.comment("Extra entity IDs exempt from wind movement. Built-in protections are applied separately. Only checked when generic entity wind is enabled.")
            .translation("livingwind.config.entityBlacklist")
            .defineListAllowEmpty("entityBlacklist", List.<String>of(), () -> "modid:entity", WindConfig::validProjectileId);
        ENTITY_WIND_BLACKLIST_EXCEPTIONS = b.comment("Built-in entity exemptions to disable after unlocking defaults in the editor. These are no longer protected from wind.")
            .translation("livingwind.config.entityBlacklistExceptions")
            .defineListAllowEmpty("entityBlacklistExceptions", List.<String>of(), () -> "modid:entity", WindConfig::validProjectileId);
        ENTITY_WIND_MULTIPLIERS = b.comment("Per-entity wind response: modid:entity=multiplier (0 to 10).")
            .translation("livingwind.config.entityMultipliers")
            .defineListAllowEmpty("entityMultipliers", List.<String>of(), () -> "modid:entity=1.0", WindConfig::validEntityMultiplier);
        ENTITY_WIND_PROJECTILE_BLACKLIST = b.comment("Extra projectile entity IDs exempt from wind movement. Built-in protections are applied separately. Only checked when entity and projectile wind are enabled.")
            .translation("livingwind.config.projectileBlacklist")
            .defineListAllowEmpty("projectileBlacklist", List.<String>of(), () -> "modid:projectile", WindConfig::validProjectileId);
        ENTITY_WIND_PROJECTILE_BLACKLIST_EXCEPTIONS = b.comment("Built-in projectile exemptions to disable after unlocking defaults in the editor. These are no longer protected from wind.")
            .translation("livingwind.config.projectileBlacklistExceptions")
            .defineListAllowEmpty("projectileBlacklistExceptions", List.<String>of(), () -> "modid:projectile", WindConfig::validProjectileId);
        ENTITY_WIND_BOATS = b.comment("Let wind gently drift vanilla boats and chest boats. Steering remains under the rider's control. OFF by default.")
            .translation("livingwind.config.entityWindBoats")
            .define("boats", false);
        ENTITY_WIND_BOAT_MULTIPLIER = b.comment("Multiplier for wind-driven boat drift. 0 disables boat force. Only applies in exposed outdoor areas.")
            .translation("livingwind.config.entityWindBoatMultiplier")
            .defineInRange("boatMultiplier", 1.0, 0.0, 5.0);
        ENTITY_WIND_DROPPED_ITEMS = b.comment("Let exposed dropped item entities drift with wind, including items floating at the water surface. OFF by default.")
            .translation("livingwind.config.entityWindDroppedItems")
            .define("droppedItems", false);
        ENTITY_WIND_DROPPED_ITEM_MULTIPLIER = b.comment("Multiplier for dropped item wind drift. 0 disables the force; items on the ground experience less push.")
            .translation("livingwind.config.entityWindDroppedItemMultiplier")
            .defineInRange("droppedItemMultiplier", 1.0, 0.0, 5.0);
        b.pop();

        b.comment("Optional Create windmill bearing compatibility. Uses real kinetic RPM and stress capacity, not visual-only animation.")
            .translation("livingwind.config.section.createWindmills")
            .push("createWindmills");
        CREATE_WINDMILLS_ENABLED = b.comment("Scale Create windmill bearing RPM with Living Wind. Both mods must be installed on the server; Create is optional.")
            .translation("livingwind.config.createWindmillsEnabled")
            .define("enabled", true);
        CREATE_WINDMILL_MIN_MULTIPLIER = b.comment("Minimum speed multiplier for very weak winds. At exactly zero wind, assembled bearings instead run at an absolute 0.1 RPM.")
            .translation("livingwind.config.createWindmillMinMultiplier")
            .defineInRange("minimumMultiplier", 0.05, 0.01, 2.0);
        CREATE_WINDMILL_MAX_MULTIPLIER = b.comment("Generated RPM multiplier at Living Wind strength 2.0 or higher. Affects kinetic stress capacity.")
            .translation("livingwind.config.createWindmillMaxMultiplier")
            .defineInRange("maximumMultiplier", 2.50, 0.50, 4.0);
        CREATE_WINDMILL_RPM_STEP = b.comment("Target RPM quantization step, preventing minor wind fluctuations from rebuilding Create kinetic networks.")
            .translation("livingwind.config.createWindmillRpmStep")
            .defineInRange("rpmStep", 1.0, 0.25, 4.0);
        CREATE_WINDMILL_MIN_RPM_CHANGE = b.comment("Minimum RPM difference required to refresh a kinetic network.")
            .translation("livingwind.config.createWindmillMinRpmChange")
            .defineInRange("minimumRpmChange", 1.0, 0.25, 8.0);
        CREATE_WINDMILL_MAX_CHANGE_PER_UPDATE = b.comment("Maximum RPM increase/decrease in one refresh. Prevents instantaneous huge speed jumps.")
            .translation("livingwind.config.createWindmillMaxRpmChange")
            .defineInRange("maximumChangePerUpdate", 6.0, 0.5, 32.0);
        CREATE_WINDMILL_UPDATE_TICKS = b.comment("Minimum tick interval between kinetic network speed checks per bearing. 40 ticks = 2 seconds.")
            .translation("livingwind.config.createWindmillUpdateTicks")
            .defineInRange("updateTicks", 40, 20, 200);
        b.pop();

        b.comment("Optional Sable / Create Aeronautics vehicle wind physics. Server-authoritative; has no effect without Sable installed.")
            .translation("livingwind.config.section.aeronautics")
            .push("aeronautics");
        AERONAUTICS_WIND_ENABLED = b.comment("Master toggle for Living Wind forces on Sable contraptions. Wind catchers are supported by default; ordinary bodies require the separate opt-in below. Disabled automatically when Sable is absent or AeroWeather supplies physics.")
            .translation("livingwind.config.aeronauticsWindEnabled")
            .define("enabled", true);
        AERONAUTICS_WIND_MULTIPLIER = b.comment("Wind force multiplier on eligible airships/sail-bearing contraptions. 1.0x is the balanced, playtested baseline (formerly 0.30x); 0 disables the force.")
            .translation("livingwind.config.aeronauticsWindMultiplier")
            .defineInRange("forceMultiplier", 1.0, 0.0, 5.0);
        AERONAUTICS_ORDINARY_WIND_ENABLED = b.comment("Experimental: apply weaker apparent-wind forces to ordinary Sable bodies without sails, envelopes or tagged balloon blocks. Takes body motion into account while ambient wind is active. Requires the master Sable wind toggle; existing marine physics exclusions still apply.")
            .translation("livingwind.config.aeronauticsOrdinaryWindEnabled")
            .define("ordinaryContraptionsEnabled", false);
        AERONAUTICS_ORDINARY_WIND_MULTIPLIER = b.comment("Independent multiplier for ordinary Sable bodies. 1.0 uses 60 percent of the dedicated wind-catcher pressure coefficient. Zero disables ordinary wind forces.")
            .translation("livingwind.config.aeronauticsOrdinaryWindMultiplier")
            .defineInRange("ordinaryForceMultiplier", 1.0, 0.0, 5.0);
        AERONAUTICS_KINETIC_BEARING_ENABLED = b.comment("Drive Transmission & Linkage Kinetic Conversion Bearings with Living Wind. Only assembled Sable rotors with Create windmill sails generate torque. NeoForge 1.21.1 only.")
            .translation("livingwind.config.kineticConversionBearingEnabled")
            .define("kineticConversionBearingEnabled", true);
        AERONAUTICS_KINETIC_BEARING_MULTIPLIER = b.comment("Transmission & Linkage windmill power multiplier. 1.0 uses the stronger v1.3.7 wind-drive balance; higher values provide more power under load. 0 disables wind drive (drag remains).")
            .translation("livingwind.config.kineticConversionBearingTorqueMultiplier")
            .defineInRange("kineticConversionBearingTorqueMultiplier", 1.0, 0.0, 5.0);
        AERONAUTICS_KINETIC_BEARING_DEBUG = b.comment("Diagnostic: log rotor sail layout every 10 seconds, plus wind strength, RPM and limiting forces every 5 seconds. Enable only for testing.")
            .translation("livingwind.config.kineticConversionBearingDebug")
            .define("kineticConversionBearingDebug", false);
        b.pop();

        b.comment("Optional Create: High Seas wind integration. Replaces its wind queries with Living Wind, leaving sail physics to High Seas. Requires Create: High Seas.")
            .translation("livingwind.config.section.highSeas")
            .push("highSeas");
        HIGH_SEAS_WIND_ENABLED = b.comment(
                "When High Seas is installed, feed its sails, wind vane, and wind visuals from Living Wind's synchronized weather instead of High Seas' procedural wind.",
                "Turn off to restore High Seas' original wind simulation and behavior."
            )
            .translation("livingwind.config.highSeasWindEnabled")
            .define("enabled", true);
        b.pop();

        b.comment("The Beyond 1.0.x (NeoForge 1.21.1): calm End except a local breeze in Lustrous Echoes and wind during Migration Storms.")
            .translation("livingwind.config.section.theBeyond")
            .push("theBeyond");
        BEYOND_END_WIND_ENABLED = b.comment("Give The Beyond's Lustrous Echoes biome a breeze and create wind during End thunderstorms. The End stays calm elsewhere; explicit dimension overrides always win. Disable to restore ordinary End settings.")
            .translation("livingwind.config.theBeyondEnabled")
            .define("enabled", true);
        BEYOND_BIOME_WIND_MULTIPLIER = b.comment("Strength of the small Lustrous Echoes breeze during clear weather. 0 disables biome wind, but storms still work.")
            .translation("livingwind.config.theBeyondBiomeMultiplier")
            .defineInRange("biomeWindMultiplier", 1.0, 0.0, 3.0);
        BEYOND_STORM_WIND_MULTIPLIER = b.comment("Strength of Living Wind during The Beyond's End thunder/Migration Storm. 0 disables storm wind, but the biome breeze remains.")
            .translation("livingwind.config.theBeyondStormMultiplier")
            .defineInRange("stormWindMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Optional Create: Atmospherics (aeronauticswinds) wind-source integration. NeoForge 1.21.1 only; weather and ship physics remain native.")
            .translation("livingwind.config.section.createAtmospherics")
            .push("createAtmospherics");
        CREATE_ATMOSPHERICS_WIND_ENABLED = b.comment("Use Living Wind's server-authoritative direction and strength for Create: Atmospherics' wind simulation. Disable to restore its own wind system. Existing independent weather remains intact.")
            .translation("livingwind.config.createAtmosphericsWindEnabled")
            .define("enabled", true);
        CREATE_ATMOSPHERICS_WIND_MULTIPLIER = b.comment("Atmospherics wind conversion multiplier. 1.0 maps Living Wind strength 0.5 to about 1.5 m/s. Wind is capped at 13.75 m/s. Zero gives calm wind.")
            .translation("livingwind.config.createAtmosphericsWindMultiplier")
            .defineInRange("windMultiplier", 1.0, 0.0, 3.0);
        b.pop();

        b.comment("Optional Small Ships 2.0 wind integration. The ships retain their sailing physics and use Living Wind's direction/strength instead of independently generated wind.")
            .translation("livingwind.config.section.smallShips")
            .push("smallShips");
        SMALL_SHIPS_WIND_ENABLED = b.comment("Use Living Wind as Small Ships' wind source when Small Ships is installed. Disable to restore its independent wind simulation.")
            .translation("livingwind.config.smallShipsWindEnabled")
            .define("enabled", true);
        b.pop();

        b.comment("Optional Realm RPG: Treasure Balloons flight integration (both loaders). Has no effect without the other mod.")
            .translation("livingwind.config.section.treasureBalloons")
            .push("treasureBalloons");
        TREASURE_BALLOONS_WIND_ENABLED = b.comment("Let Living Wind push intact Treasure Balloons in its direction, speeding them up downwind and slowing them upwind. Disable to restore the original cardinal-direction flight.")
            .translation("livingwind.config.treasureBalloonsWindEnabled")
            .define("enabled", true);
        TREASURE_BALLOONS_WIND_MULTIPLIER = b.comment("Strength of wind-driven Treasure Balloon drift. 1.0 is balanced; 0 disables drift. Does not affect popped balloons.")
            .translation("livingwind.config.treasureBalloonsWindMultiplier")
            .defineInRange("windMultiplier", 1.0, 0.0, 5.0);
        b.pop();

        b.comment("Optional Delight o' Flight Phantom Membrane Balloon wind drift (Forge 1.20.1 / NeoForge 1.21.1). Has no effect without the other mod.")
            .translation("livingwind.config.section.delightOfFlight")
            .push("delightOfFlight");
        DELIGHT_OF_FLIGHT_BALLOON_WIND_ENABLED = b.comment("Allow Phantom Membrane Balloons to drift horizontally with Living Wind while rising. Keeps the balloon's original vertical flight and item drops.")
            .translation("livingwind.config.delightOfFlightBalloonWindEnabled")
            .define("enabled", true);
        DELIGHT_OF_FLIGHT_BALLOON_WIND_MULTIPLIER = b.comment("Horizontal balloon drift strength. 0 disables drift, 1.0 is balanced. Maximum drift is capped to prevent excessive movement.")
            .translation("livingwind.config.delightOfFlightBalloonWindMultiplier")
            .defineInRange("windMultiplier", 1.0, 0.0, 5.0);
        b.pop();

        b.comment("Optional Superb Warfare 0.8.9.2 fixed-wing aircraft wind integration (Forge 1.20.1 / NeoForge 1.21.1). No dependency on Superb Warfare.")
            .translation("livingwind.config.section.superbWarfare")
            .push("superbWarfare");
        SUPERB_WARFARE_AIRCRAFT_WIND_ENABLED = b.comment("Allow Living Wind to gently accelerate Superb Warfare planes and jets horizontally while airborne. Does not change engine power, pitch or lift.")
            .translation("livingwind.config.superbWarfareAircraftWindEnabled")
            .define("enabled", true);
        SUPERB_WARFARE_AIRCRAFT_WIND_MULTIPLIER = b.comment("Horizontal wind acceleration multiplier for Superb Warfare aircraft. 0 means no wind effect; 1.0 is subtle; acceleration is capped to avoid extreme gusts.")
            .translation("livingwind.config.superbWarfareAircraftWindMultiplier")
            .defineInRange("windMultiplier", 1.0, 0.0, 5.0);
        b.pop();

        b.comment("Immersive Vehicles fixed-wing aircraft.").translation("livingwind.config.section.immersiveVehicles").push("immersiveVehicles");
        IV_ENABLED = b.comment("Apply headwinds and tailwinds to airborne fixed-wing aircraft.")
            .translation("livingwind.config.ivEnabled").define("enabled", true);
        IV_SCALE = b.comment("Default 1 gives 2% per wind unit. Above 5 rounds to whole steps. Maximum adjustment 30%.")
            .translation("livingwind.config.ivScale").defineInRange("windMultiplier", 1.0, 0.0, 15.0);
        IV_DEBUG = b.comment("Log movement samples and skipped vehicles once every two seconds per vehicle.")
            .translation("livingwind.config.ivDebug").define("debugMovement", false);
        b.pop();

        b.comment("Low-frequency server-to-client wind synchronization.")
            .translation("livingwind.config.section.network")
            .push("network");
        SYNC_INTERVAL_TICKS = b.comment("Small wind snapshot interval. 40 ticks is every 2 seconds.")
            .translation("livingwind.config.syncIntervalTicks")
            .defineInRange("syncIntervalTicks", 40, 10, 200);
        b.pop();
        b.push("blocks");
        b.push("balloons");
        BALLOONS_PER_FENCE = b.comment("Values above 32 can reduce performance when many balloons are visible. Maximum balloons tied to one fence.")
            .defineInRange("balloonsPerFence", 12, 1, 512);
        BALLOON_SPACING = b.comment("Balloon bunch spacing. 1.0 uses the compact default.")
            .defineInRange("balloonSpacing", 1.0, .65, 2.46);
        EXTRA_ANCHORS = b.comment("Additional block IDs that accept balloon tethers.")
            .defineListAllowEmpty("additionalBalloonAnchors", List.<String>of(), () -> "minecraft:chain",
                v -> v instanceof String s && ResourceLocation.tryParse(s) != null);
        com.macatmovie.livingwind.balloon.BalloonSettings.define(b);
        b.pop(2);
        SPEC = b.build();
    }

    private static boolean validEntityMultiplier(Object value) {
        if (!(value instanceof String text)) return false;
        int eq = text.lastIndexOf('=');
        if (eq <= 0 || !validProjectileId(text.substring(0, eq).trim())) return false;
        try {
            double n = Double.parseDouble(text.substring(eq + 1).trim());
            return Double.isFinite(n) && n >= 0.0 && n <= 10.0;
        } catch (NumberFormatException ignored) { return false; }
    }

    private static boolean validProjectileId(Object value) {
        if (!(value instanceof String id) || id.isBlank() || !id.contains(":")) return false;
        return ResourceLocation.tryParse(id) != null;
    }

    private WindConfig() {}
}
