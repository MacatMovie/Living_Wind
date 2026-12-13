package com.macatmovie.livingwind.server;

import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.compat.SeasonalWindCompat;
import com.macatmovie.livingwind.wind.WindDimensionSettings;
import com.macatmovie.livingwind.wind.GustPulse;
import com.macatmovie.livingwind.wind.DailyWindProfile;
import java.util.Locale;
import com.macatmovie.livingwind.wind.WindMath;
import com.macatmovie.livingwind.wind.WeatherWindProfiles;
import com.macatmovie.livingwind.wind.WindSnapshot;
import com.macatmovie.livingwind.wind.BeyondEndWindCompat;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.ArrayList;
import java.util.List;

public final class WindSavedData extends SavedData {
    private static final String DATA_NAME = "livingwind_wind";

    private float baseStrength = 0.12f;
    private float targetBaseStrength = 0.18f;
    private float baseDirection = 0.0f;
    private float targetDirection = 0.0f;
    private float turbulence = 0.28f;
    private float targetTurbulence = 0.28f;
    private float directionInstability = 0.25f;
    private float targetDirectionInstability = 0.25f;

    private float phaseA = 0.0f;
    private float phaseB = 1.0f;
    private long nextTargetTick = 0L;
    private long nextGustCheckTick = 0L;
    private long gustStartTick = -1L;
    private long gustEndTick = -1L;
    private float gustMagnitude = 0.0f;
    private float gustDirectionOffset = 0.0f;
    // 0 = original smooth sine, 1 = sudden arrival / long fade,
    // 2 = slow build / sharp fade, 3 = sharp arrival / sharp fade.
    private int gustShape = 0;
    private float gustAttackFraction = 0.25f;
    private float gustReleaseFraction = 0.35f;

    // Natural gust clusters: a normal gust can spawn 1-4 closely spaced followers.
    // Prior pulses remain active independently, so new gusts never cut off an earlier tail.
    private final List<GustPulse> overlappingGusts = new ArrayList<>();
    private int clusterGustsRemaining = 0;
    private long nextClusterGustTick = -1L;
    private long clusterEndTick = -1L;
    private long clusterCooldownUntilTick = 0L;

    // Only the overworld's installation clock is authoritative across dimensions.
    // MIN_VALUE = new unsaved world, -1 = established/finished/disabled.
    private long introGraceStartTick = Long.MIN_VALUE;
    private long introGraceEndTick = Long.MIN_VALUE;
    private long profileDay = Long.MIN_VALUE;
    private DailyWindProfile dailyProfile = DailyWindProfile.ORDINARY;
    private boolean dailyProfileForced = false;
    private long lastBreezyDay = Long.MIN_VALUE;
    // Diagnostic samples of the actual simulation factors, not extra simulation state.
    private float debugTimeMultiplier = 1.0f, debugSeasonMultiplier = 1.0f;
    private float debugRawStrength, debugWeatherBias, debugStormBoost, debugFrontBoost;
    private boolean debugWeatherRanges;
    private float dailyBaseOffset = 0.0f;
    private float nightMultiplier = 0.68f;
    private boolean dayHasWindyPeriod = false;
    private int windyStartDayTick = 0;
    private int windyEndDayTick = 0;
    private float windyBoost = 0.0f;

    // Temporary command-driven test event. It overlays the natural daily schedule rather than
    // replacing the simulation, and expires automatically.
    private long manualWindyEndTick = -1L;
    private float manualWindyBoost = 0.0f;

    // Highest-priority explicit wind-strength override. Lasts 600 game ticks (30 seconds),
    // and is applied AFTER weather, windy periods, gusts, and global scaling.
    // Normal weather simulation continues underneath, ready to resume on expiry.
    private long forcedStrengthEndTick = -1L;
    private float forcedStrength = 0.0f;
    private static final long STRENGTH_RETURN_TICKS = 100L;
    private boolean restoredStrengthOverride = false;
    private boolean legacyStrengthRecovery = false;
    private float localWeatherInfluence = 1.0f;
    private long forcedDirectionEndTick = -1L;

    private boolean stormFrontChecked = false;
    private boolean stormFrontPlanned = false;
    private float stormFrontBoost = 0.0f;
    private float upcomingStormBoost = 0.0f;
    private float activeStormBoost = 0.0f;
    private boolean wasRaining = false;

    private volatile com.macatmovie.livingwind.wind.CloudDrift.Sample cloudDrift = com.macatmovie.livingwind.wind.CloudDrift.Sample.ZERO;
    private long lastCloudTick = Long.MIN_VALUE;
    public com.macatmovie.livingwind.wind.CloudDrift.Sample cloudDrift() { return cloudDrift; }

    private float effectiveStrength = 0.0f;
    private float effectiveDirection = 0.0f;
    private float effectiveGust = 0.0f;
    private boolean effectiveWindyPeriod = false;
    private boolean effectiveStormFront = false;

    // Ephemeral server-side sample used to translate Simple Clouds' local weather cells.
    // Not persisted or synchronized: all public wind snapshots stay byte-for-byte compatible.
    private boolean weatherRangesActive = false;
    private float weatherRangePosition = 0.5f;
    private float weatherGlobalRain = 0f;
    private float weatherGlobalThunder = 0f;

    private static final SavedDataType<WindSavedData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath("livingwind", DATA_NAME), WindSavedData::new,
        CompoundTag.CODEC.xmap(WindSavedData::load, d -> d.save(new CompoundTag())), null);

    public static WindSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public static WindSavedData load(CompoundTag tag) {
        WindSavedData d = new WindSavedData();
        // A pre-v1.4.2 saved state is an established world, not a first installation.
        d.introGraceStartTick = tag.getLongOr("IntroGraceStartTick", -1L);
        d.introGraceEndTick = tag.getLongOr("IntroGraceEndTick", -1L);
        d.forcedDirectionEndTick = tag.getLongOr("ForcedDirectionEndTick", -1L);
        d.legacyStrengthRecovery = !tag.getBooleanOr("IndependentStrengthOverride", false);
        d.baseStrength = tag.getFloatOr("BaseStrength", 0.0f);
        d.targetBaseStrength = tag.getFloatOr("TargetBaseStrength", 0.0f);
        d.baseDirection = tag.getFloatOr("BaseDirection", 0.0f);
        d.targetDirection = tag.getFloatOr("TargetDirection", 0.0f);
        d.turbulence = tag.getFloatOr("Turbulence", 0.0f);
        d.targetTurbulence = tag.getFloatOr("TargetTurbulence", 0.0f);
        d.directionInstability = tag.getFloatOr("DirectionInstability", 0.0f);
        d.targetDirectionInstability = tag.getFloatOr("TargetDirectionInstability", 0.0f);
        d.phaseA = tag.getFloatOr("PhaseA", 0.0f);
        d.phaseB = tag.getFloatOr("PhaseB", 0.0f);
        d.nextTargetTick = tag.getLongOr("NextTargetTick", 0L);
        d.nextGustCheckTick = tag.getLongOr("NextGustCheckTick", 0L);
        d.gustStartTick = tag.getLongOr("GustStartTick", 0L);
        d.gustEndTick = tag.getLongOr("GustEndTick", 0L);
        d.gustMagnitude = tag.getFloatOr("GustMagnitude", 0.0f);
        d.gustDirectionOffset = tag.getFloatOr("GustDirectionOffset", 0.0f);
        // Existing worlds with an in-progress gust default to the original sine envelope.
        d.gustShape = Math.clamp(tag.getIntOr("GustShape", 0), 0, 3);
        d.gustAttackFraction = tag.contains("GustAttackFraction")
            ? Math.clamp(tag.getFloatOr("GustAttackFraction", 0.0f), 0.01f, 0.85f) : 0.25f;
        d.gustReleaseFraction = tag.contains("GustReleaseFraction")
            ? Math.clamp(tag.getFloatOr("GustReleaseFraction", 0.0f), 0.01f, 0.85f) : 0.35f;
        d.clusterGustsRemaining = Math.clamp(tag.getIntOr("ClusterGustsRemaining", 0), 0, 4);
        d.nextClusterGustTick = tag.contains("NextClusterGustTick") ? tag.getLongOr("NextClusterGustTick", 0L) : -1L;
        d.clusterEndTick = tag.contains("ClusterEndTick") ? tag.getLongOr("ClusterEndTick", 0L) : -1L;
        d.clusterCooldownUntilTick = tag.getLongOr("ClusterCooldownUntilTick", 0L);
        ListTag tails = tag.getListOrEmpty("OverlappingGusts");
        for (int i = 0; i < Math.min(tails.size(), 5); i++) {
            CompoundTag p = tails.getCompoundOrEmpty(i);
            long start = p.getLongOr("Start", 0L);
            long end = p.getLongOr("End", 0L);
            if (end > start) d.overlappingGusts.add(new GustPulse(start, end,
                Math.clamp(p.getFloatOr("Magnitude", 0.0f), 0.0f, 3.0f), p.getFloatOr("Direction", 0.0f),
                Math.clamp(p.getIntOr("Shape", 0), 0, 3), p.getFloatOr("Attack", 0.0f), p.getFloatOr("Release", 0.0f)));
        }
        d.profileDay = tag.getLongOr("ProfileDay", 0L);
        d.dailyBaseOffset = tag.getFloatOr("DailyBaseOffset", 0.0f);
        d.dailyProfile = DailyWindProfile.fromSavedId(tag.getIntOr("DailyProfile", -1), d.dailyBaseOffset);
        long legacyLastBreezy = d.dailyProfile == DailyWindProfile.BREEZY ? d.profileDay : Long.MIN_VALUE;
        d.lastBreezyDay = tag.getLongOr("LastBreezyDay", legacyLastBreezy);
        d.dailyProfileForced = tag.getBooleanOr("DailyProfileForced", false);
        d.nightMultiplier = tag.getFloatOr("NightMultiplier", 0.0f);
        d.dayHasWindyPeriod = tag.getBooleanOr("HasWindyPeriod", false);
        d.windyStartDayTick = tag.getIntOr("WindyStart", 0);
        d.windyEndDayTick = tag.getIntOr("WindyEnd", 0);
        d.windyBoost = tag.getFloatOr("WindyBoost", 0.0f);
        d.manualWindyEndTick = tag.contains("ManualWindyEndTick") ? tag.getLongOr("ManualWindyEndTick", 0L) : -1L;
        d.manualWindyBoost = tag.getFloatOr("ManualWindyBoost", 0.0f);
        d.forcedStrengthEndTick = tag.contains("ForcedStrengthEndTick") ? tag.getLongOr("ForcedStrengthEndTick", 0L) : -1L;
        d.forcedStrength = Math.clamp(tag.getFloatOr("ForcedStrength", 0.0f), 0.0f, 2.5f);
        d.restoredStrengthOverride = d.forcedStrengthEndTick >= 0L;
        d.stormFrontChecked = tag.getBooleanOr("StormFrontChecked", false);
        d.stormFrontPlanned = tag.getBooleanOr("StormFrontPlanned", false);
        d.stormFrontBoost = tag.getFloatOr("StormFrontBoost", 0.0f);
        d.upcomingStormBoost = tag.getFloatOr("UpcomingStormBoost", 0.0f);
        d.activeStormBoost = tag.getFloatOr("ActiveStormBoost", 0.0f);
        d.wasRaining = tag.getBooleanOr("WasRaining", false);
        d.cloudDrift = com.macatmovie.livingwind.wind.CloudDrift.Sample.checked(tag.getDoubleOr("CloudX", 0.0), tag.getDoubleOr("CloudZ", 0.0), tag.getDoubleOr("CloudVX", 0.0), tag.getDoubleOr("CloudVZ", 0.0));
        return d;
    }

    public CompoundTag save(CompoundTag tag) {
        var clouds = cloudDrift;
        tag.putDouble("CloudX", clouds.x());
        tag.putDouble("CloudZ", clouds.z());
        tag.putDouble("CloudVX", clouds.vx());
        tag.putDouble("CloudVZ", clouds.vz());
        tag.putLong("IntroGraceStartTick", introGraceStartTick);
        tag.putLong("IntroGraceEndTick", introGraceEndTick);
        tag.putLong("ForcedDirectionEndTick", forcedDirectionEndTick);
        tag.putBoolean("IndependentStrengthOverride", !legacyStrengthRecovery);
        tag.putFloat("BaseStrength", baseStrength);
        tag.putFloat("TargetBaseStrength", targetBaseStrength);
        tag.putFloat("BaseDirection", baseDirection);
        tag.putFloat("TargetDirection", targetDirection);
        tag.putFloat("Turbulence", turbulence);
        tag.putFloat("TargetTurbulence", targetTurbulence);
        tag.putFloat("DirectionInstability", directionInstability);
        tag.putFloat("TargetDirectionInstability", targetDirectionInstability);
        tag.putFloat("PhaseA", phaseA);
        tag.putFloat("PhaseB", phaseB);
        tag.putLong("NextTargetTick", nextTargetTick);
        tag.putLong("NextGustCheckTick", nextGustCheckTick);
        tag.putLong("GustStartTick", gustStartTick);
        tag.putLong("GustEndTick", gustEndTick);
        tag.putFloat("GustMagnitude", gustMagnitude);
        tag.putFloat("GustDirectionOffset", gustDirectionOffset);
        tag.putInt("GustShape", gustShape);
        tag.putFloat("GustAttackFraction", gustAttackFraction);
        tag.putFloat("GustReleaseFraction", gustReleaseFraction);
        tag.putInt("ClusterGustsRemaining", clusterGustsRemaining);
        tag.putLong("NextClusterGustTick", nextClusterGustTick);
        tag.putLong("ClusterEndTick", clusterEndTick);
        tag.putLong("ClusterCooldownUntilTick", clusterCooldownUntilTick);
        ListTag tails = new ListTag();
        for (GustPulse pulse : overlappingGusts) {
            CompoundTag p = new CompoundTag();
            p.putLong("Start", pulse.startTick());
            p.putLong("End", pulse.endTick());
            p.putFloat("Magnitude", pulse.magnitude());
            p.putFloat("Direction", pulse.directionOffset());
            p.putInt("Shape", pulse.shape());
            p.putFloat("Attack", pulse.attackFraction());
            p.putFloat("Release", pulse.releaseFraction());
            tails.add(p);
        }
        tag.put("OverlappingGusts", tails);
        tag.putLong("ProfileDay", profileDay);
        tag.putFloat("DailyBaseOffset", dailyBaseOffset);
        tag.putInt("DailyProfile", dailyProfile.ordinal());
        tag.putLong("LastBreezyDay", lastBreezyDay);
        tag.putBoolean("DailyProfileForced", dailyProfileForced);
        tag.putFloat("NightMultiplier", nightMultiplier);
        tag.putBoolean("HasWindyPeriod", dayHasWindyPeriod);
        tag.putInt("WindyStart", windyStartDayTick);
        tag.putInt("WindyEnd", windyEndDayTick);
        tag.putFloat("WindyBoost", windyBoost);
        tag.putLong("ManualWindyEndTick", manualWindyEndTick);
        tag.putFloat("ManualWindyBoost", manualWindyBoost);
        tag.putLong("ForcedStrengthEndTick", forcedStrengthEndTick);
        tag.putFloat("ForcedStrength", forcedStrength);
        tag.putBoolean("StormFrontChecked", stormFrontChecked);
        tag.putBoolean("StormFrontPlanned", stormFrontPlanned);
        tag.putFloat("StormFrontBoost", stormFrontBoost);
        tag.putFloat("UpcomingStormBoost", upcomingStormBoost);
        tag.putFloat("ActiveStormBoost", activeStormBoost);
        tag.putBoolean("WasRaining", wasRaining);
        return tag;
    }

    /** Installation clock is shared by every dimension and independent of daylight time. */
    private long graceTicksRemaining(ServerLevel level) {
        WindSavedData clock = get(level.getServer().overworld());
        long now = level.getGameTime();
        long configured = Math.round(WindConfig.INTRO_GRACE_PERIOD_DAYS.get() * 24000.0);
        if (clock.introGraceEndTick == Long.MIN_VALUE) {
            clock.introGraceStartTick = now;
            clock.introGraceEndTick = configured > 0L ? now + configured : -1L;
            clock.setDirty();
        }
        if (clock.introGraceEndTick < 0L) return 0L;
        long capped = Math.min(clock.introGraceEndTick, clock.introGraceStartTick + configured);
        long end = capped > now ? capped : -1L;
        if (end != clock.introGraceEndTick) {
            clock.introGraceEndTick = end;
            clock.setDirty();
        }
        return end < 0L ? 0L : end - now;
    }

    private void recoverLegacyStrength(long now) {
        if (!legacyStrengthRecovery) return;
        legacyStrengthRecovery = false;
        float min = WindConfig.MIN_BASE_STRENGTH.get().floatValue();
        float max = Math.max(min, WindConfig.MAX_BASE_STRENGTH.get().floatValue());
        // The old command wrote its value into both natural base fields. A saved lock
        // or out-of-range base/target is evidence that the old state needs recovery.
        if (restoredStrengthOverride || !Float.isFinite(baseStrength) || !Float.isFinite(targetBaseStrength)
                || baseStrength > max || targetBaseStrength > max || baseStrength < min || targetBaseStrength < min
                || (forcedStrength > 0.0f && (Math.abs(baseStrength - forcedStrength) < 0.0001f
                    || Math.abs(targetBaseStrength - forcedStrength) < 0.0001f))) {
            baseStrength = targetBaseStrength = (min + max) * 0.5f;
            nextTargetTick = now;
        }
        setDirty();
    }

    public void tick(ServerLevel level) {
        long now = level.getGameTime();
        recoverLegacyStrength(now);
        graceTicksRemaining(level);
        // Expire saved overrides even when this dimension has no natural wind.
        if (forcedStrengthEndTick >= 0L && now >= forcedStrengthEndTick + STRENGTH_RETURN_TICKS) {
            forcedStrengthEndTick = -1L;
            restoredStrengthOverride = false;
            setDirty();
        }
        if (forcedDirectionEndTick >= 0L && now >= forcedDirectionEndTick) {
            forcedDirectionEndTick = -1L;
            nextTargetTick = Math.min(nextTargetTick, now);
            setDirty();
        }
        boolean forceStrength = forcedStrengthEndTick > now;
        RandomSource random = level.getRandom();
        WindDimensionSettings.Mode dimensionMode = WindDimensionSettings.mode(level);
        boolean windDisabled = dimensionMode == WindDimensionSettings.Mode.DISABLED;
        if (windDisabled) {
            weatherRangesActive = false;
            effectiveStrength = 0.0f;
            effectiveGust = 0.0f;
            effectiveWindyPeriod = false;
            effectiveStormFront = false;
            return;
        }
        boolean reducedNether = dimensionMode == WindDimensionSettings.Mode.REDUCED_GUSTY;
        boolean weakEnd = dimensionMode == WindDimensionSettings.Mode.VERY_WEAK;



        SeasonalWindCompat.Snapshot season = WindConfig.SEASONAL_WIND_ENABLED.get()
            ? SeasonalWindCompat.snapshot(level) : null;
        double seasonIntensity = WindConfig.SEASONAL_WIND_INTENSITY.get();
        updateDailyProfile(level, random);
        updateStormProfile(level, random);
        updateStormFront(level, random);
        if (manualWindyEndTick > 0L && manualWindyEndTick <= now) {
            manualWindyEndTick = -1L;
            manualWindyBoost = 0.0f;
            setDirty();
        }
        boolean manualWindyActive = manualWindyEndTick > now;
        effectiveWindyPeriod = manualWindyActive || isWindyPeriod(level.getOverworldClockTime());
        effectiveStormFront = stormFrontPlanned && isPreStormWindow(level);

        if (now >= nextTargetTick) chooseNewTargets(level, random, now);
        // Forget expired tails only after their envelopes have reached zero.
        if (!overlappingGusts.isEmpty() && overlappingGusts.removeIf(p -> now >= p.endTick())) setDirty();
        maybeStartGust(level, random, now, season, seasonIntensity);

        baseStrength = WindMath.approach(baseStrength, targetBaseStrength, 0.0008f + turbulence * 0.0012f);
        turbulence = WindMath.approach(turbulence, targetTurbulence, 0.0009f);
        directionInstability = WindMath.approach(directionInstability, targetDirectionInstability, 0.0007f);
        baseDirection = WindMath.approachDegrees(baseDirection, targetDirection,
            (0.08f + directionInstability * 0.18f) * (weakEnd ? 0.07f : 1.0f));

        boolean naturalSky = supportsWeather(level);
        boolean customWeatherRanges = naturalSky && WindConfig.WEATHER_STRENGTH_RANGES_ENABLED.get();
        float nightFactor = naturalSky ? nightFactor(level.getOverworldClockTime()) : 0.0f;
        float timeMultiplier = Mth.lerp(nightFactor, 1.0f, nightMultiplier);

        float weatherBias = 0.0f;
        float variationScale = 1.0f;
        if (naturalSky && level.isRaining()) {
            weatherBias += WindConfig.RAIN_STRENGTH_BONUS.get().floatValue();
            variationScale += 0.10f;
        }
        if (naturalSky && level.isThundering()) {
            weatherBias += WindConfig.THUNDER_STRENGTH_BONUS.get().floatValue();
            variationScale += 0.18f;
        }

        // Night calm is deliberately only a bias on the ordinary background wind. Weather and
        // wind events can override it, which is how genuinely windy nights still happen.
        float seasonalFactor = season == null ? 1.0f : SeasonalWindCompat.backgroundMultiplier(season, seasonIntensity);
        float backgroundWind = Math.max(0.0f, baseStrength + dailyBaseOffset) * timeMultiplier * seasonalFactor;
        float fluctuation = WindConfig.WEATHER_STRENGTH_FLUCTUATION.get().floatValue();
        if (fluctuation < 1.0f && !customWeatherRanges) {
            // In legacy mode reduce regular target/day-to-day variation as well as sine wobble.
            // Custom weather ranges instead apply the slider exactly ONCE to their range position.
            // Gusts
            // and explicit wind events remain independent of this slider.
            float ordinaryMidpoint = (WindConfig.MIN_BASE_STRENGTH.get().floatValue()
                + WindConfig.MAX_BASE_STRENGTH.get().floatValue()) * 0.5f;
            backgroundWind = Mth.lerp(fluctuation, ordinaryMidpoint * timeMultiplier * seasonalFactor, backgroundWind);
        }
        float naturalWindyBoost = isWindyPeriod(level.getOverworldClockTime()) ? windyBoost : 0.0f;
        float eventBias = Math.max(naturalWindyBoost, manualWindyActive ? manualWindyBoost : 0.0f);
        if (effectiveStormFront) eventBias += stormFrontBoost;

        float livingVariation =
            (float) Math.sin(now * 0.037 + phaseA) * (0.018f + turbulence * 0.030f) +
            (float) Math.sin(now * 0.011 + phaseB) * (0.025f + turbulence * 0.045f);

        effectiveGust = weakEnd ? 0.0f : currentGust(now);
        float raw;
        weatherRangesActive = customWeatherRanges;
        if (weatherRangesActive) {
            // The weather-specific presets REPLACE vanilla rain/thunder biases only when
            // explicitly enabled. A range with min == max gives steady background strength,
            // while gusts, pre-storm buildup and manual commands remain independent.
            float ordinaryMidpoint = (WindConfig.MIN_BASE_STRENGTH.get().floatValue()
                + WindConfig.MAX_BASE_STRENGTH.get().floatValue()) * 0.5f;
            float ordinarySample = backgroundWind + activeStormBoost + naturalWindyBoost
                + livingVariation * variationScale;
            weatherRangePosition = WeatherWindProfiles.position(ordinarySample, ordinaryMidpoint, fluctuation);
            weatherGlobalRain = Math.clamp(level.getRainLevel(1.0f), 0.0f, 1.0f);
            weatherGlobalThunder = Math.clamp(level.getThunderLevel(1.0f), 0.0f, 1.0f);
            raw = WeatherWindProfiles.sample(weatherRangePosition, weatherGlobalRain, weatherGlobalThunder);
            if (manualWindyActive) raw += manualWindyBoost;
            if (effectiveStormFront) raw += stormFrontBoost;
        } else {
            // Legacy formula unchanged when the new feature is off and fluctuation = 1.
            raw = backgroundWind + weatherBias + activeStormBoost + eventBias;
            raw += livingVariation * variationScale * fluctuation;
        }
        if (reducedNether) raw *= 0.53f;
        if (weakEnd) raw *= 0.08f;
        raw += effectiveGust * (reducedNether ? 1.55f : 1.0f);
        debugTimeMultiplier = timeMultiplier;
        debugSeasonMultiplier = seasonalFactor;
        debugRawStrength = raw;
        debugWeatherRanges = weatherRangesActive;
        debugWeatherBias = weatherBias;
        debugStormBoost = activeStormBoost;
        debugFrontBoost = effectiveStormFront ? stormFrontBoost : 0.0f;
        float simulatedStrength = Math.clamp(raw, 0.0f, WindConfig.MAX_EFFECTIVE_STRENGTH.get().floatValue());
        // A final global scale keeps every consumer on the same stronger/weaker wind model: HUD,
        // particle drift, ambient motes and future gameplay/API integrations all receive this value.
        effectiveStrength = simulatedStrength * WindConfig.GLOBAL_STRENGTH_MULTIPLIER.get().floatValue() * dimensionMode.strengthScale();

        float directionWander = (
            (float) Math.sin(now * 0.014 + phaseB) * (8.0f + directionInstability * 28.0f) +
            (float) Math.sin(now * 0.0047 + phaseA) * (4.0f + directionInstability * 18.0f)
        ) * (weakEnd ? 0.025f : 1.0f);
        float gustDirection = effectiveGust > 0.001f ? currentGustDirection(now) : 0.0f;
        effectiveDirection = WindMath.normalizeDegrees(baseDirection + directionWander + gustDirection);

        // Command strength takes final precedence, including over gust clusters, windy
        // periods, rain/thunder, storm fronts, nighttime and GLOBAL_STRENGTH_MULTIPLIER.
        // Do not report a gust contribution that would imply extra force while locked.
        localWeatherInfluence = 1.0f;
        if (forceStrength) {
            effectiveStrength = forcedStrength;
            effectiveGust = 0.0f;
            localWeatherInfluence = 0.0f;
        } else if (forcedStrengthEndTick >= 0L) {
            float progress = Math.clamp((now - forcedStrengthEndTick) / (float) STRENGTH_RETURN_TICKS, 0.0f, 1.0f);
            float blend = progress * progress * (3.0f - 2.0f * progress);
            effectiveStrength = Mth.lerp(blend, forcedStrength, effectiveStrength);
            effectiveGust *= blend;
            localWeatherInfluence = blend;
        }
        if (lastCloudTick != now) {
            cloudDrift = com.macatmovie.livingwind.wind.CloudDrift.step(cloudDrift, effectiveStrength, effectiveDirection);
            lastCloudTick = now;
            setDirty();
        }
    }

    /**
     * Force the FINAL effective wind strength for exactly 600 game ticks (30 seconds),
     * irrespective of natural gusts, windy periods, weather and config multipliers.
     * Repeating the command replaces the strength and restarts the countdown.
     */
    public void commandPushStrength(float value, long now) {
        recoverLegacyStrength(now);
        float clamped = Math.clamp(value, 0.0f, 2.5f);
        forcedStrength = clamped;
        forcedStrengthEndTick = now + 600L;
        // Natural base/targets and their scheduler are deliberately untouched.
        restoredStrengthOverride = false;
        setDirty();
    }

    /** Push direction immediately, then hand control back to natural retargeting after ~30 seconds. */
    public void commandPushDirection(float degrees, long now) {
        float normalized = WindMath.normalizeDegrees(degrees);
        baseDirection = normalized;
        targetDirection = normalized;
        forcedDirectionEndTick = now + 600L;
        setDirty();
    }

    /** Start a finite test gust. The normal gust scheduler resumes after this gust has ended. */
    public void commandStartGust(float magnitude, int durationTicks, long now) {
        cancelCluster();
        overlappingGusts.clear();
        gustStartTick = now;
        gustEndTick = now + Math.max(20, durationTicks);
        gustMagnitude = Math.clamp(magnitude, 0.0f, 2.0f);
        gustDirectionOffset = 0.0f;
        // Explicit test commands retain the predictable original rise/fall profile.
        gustShape = 0;
        gustAttackFraction = 0.25f;
        gustReleaseFraction = 0.35f;
        nextGustCheckTick = gustEndTick + 100L;
        setDirty();
    }

    /** Overlay a temporary windy period without disabling the natural daily wind model. */
    public void commandStartWindyPeriod(float boost, int durationTicks, long now) {
        manualWindyBoost = Math.clamp(boost, 0.0f, 2.0f);
        manualWindyEndTick = now + Math.max(20, durationTicks);
        setDirty();
    }

    /** Stop both the command-driven windy period and any currently scheduled natural one for today. */
    public void commandStopWindyPeriod() {
        manualWindyEndTick = -1L;
        manualWindyBoost = 0.0f;
        dayHasWindyPeriod = false;
        windyBoost = 0.0f;
        effectiveWindyPeriod = false;
        setDirty();
    }

    /** Clear test gust/event state and ask the natural system for a fresh target on the next tick. */
    public void commandReturnToNatural(long now) {
        if (forcedStrengthEndTick > now) forcedStrengthEndTick = now;
        forcedDirectionEndTick = -1L;
        restoredStrengthOverride = false;
        manualWindyEndTick = -1L;
        manualWindyBoost = 0.0f;
        cancelCluster();
        overlappingGusts.clear();
        gustStartTick = gustEndTick = -1L;
        gustMagnitude = 0.0f;
        gustDirectionOffset = 0.0f;
        gustShape = 0;
        gustAttackFraction = 0.25f;
        gustReleaseFraction = 0.35f;
        profileDay = Long.MIN_VALUE;
        nextTargetTick = now;
        nextGustCheckTick = now + 100L;
        setDirty();
    }

    /** Force only the daily atmospheric profile until the next day; shorter events are independent. */
    public boolean commandDailyProfile(ServerLevel level, DailyWindProfile profile) {
        if (profile == DailyWindProfile.BREEZY && !WindConfig.BREEZY_DAYS_ENABLED.get()) return false;
        if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.DISABLED) return false;
        RandomSource random = level.getRandom();
        long day = Math.floorDiv(level.getOverworldClockTime(), 24000L);
        // Initialize normally before changing an existing profile. Keep the night's multiplier.
        updateDailyProfile(level, random);
        dailyProfile = profile;
        dailyProfileForced = true;
        dailyBaseOffset = (random.nextFloat() - random.nextFloat()) * 0.045f;
        if (profile == DailyWindProfile.BREEZY) {
            dailyBaseOffset += 0.30f + random.nextFloat() * 0.10f;
            lastBreezyDay = day;
        } else if (profile == DailyWindProfile.CALM) {
            dailyBaseOffset -= 0.17f + random.nextFloat() * 0.16f;
            // As with a naturally calm day, suppress its scheduled (not manual) windy period.
            dayHasWindyPeriod = false;
            windyStartDayTick = windyEndDayTick = 0;
            windyBoost = 0.0f;
        }
        setDirty();
        return true;
    }

    public boolean commandRegenerateDailyProfile(ServerLevel level) {
        if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.DISABLED) return false;
        generateDailyProfile(Math.floorDiv(level.getOverworldClockTime(), 24000L), level.getRandom(), graceTicksRemaining(level) > 0L);
        return true;
    }

    public DailyWindProfile commandCurrentDailyProfile() { return dailyProfile; }

    private String debugScheduledWind(long dayTime) {
        if (!dayHasWindyPeriod) return "none";
        int t = (int) Math.floorMod(dayTime, 24000L);
        if (isWindyPeriod(dayTime)) {
            int remaining = windyEndDayTick - t;
            if (remaining < 0) remaining += 24000;
            return String.format(Locale.ROOT, "+%.2f, ends in %.0fs", windyBoost, remaining / 20.0f);
        }
        if (t < windyStartDayTick) return String.format(Locale.ROOT, "+%.2f, starts in %.0fs", windyBoost, (windyStartDayTick - t) / 20.0f);
        return "finished";
    }

    /** Compact server-authoritative diagnostic lines, sampled with the regular wind sync. */
    public String debugSummary(ServerLevel level) {
        return debugSummary(level, true);
    }

    public String debugSummary(ServerLevel level, boolean includeGrace) {
        if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.DISABLED) return "Day Mode: wind disabled";
        long dayTime = level.getOverworldClockTime();
        if (profileDay != Math.floorDiv(dayTime, 24000L)) return "Day Mode: awaiting simulation";
        long now = level.getGameTime();
        String profile = String.format(Locale.ROOT, "Day Mode: %s%s (%+.2f, %ds left)", dailyProfile.name(),
            dailyProfileForced ? " [manual]" : "", dailyBaseOffset, (24000L - Math.floorMod(dayTime, 24000L) + 19L) / 20L);
        long grace = graceTicksRemaining(level);
        if (includeGrace && grace > 0L) profile += String.format(Locale.ROOT, " | Grace %dm %02ds", grace / 1200L, (grace / 20L) % 60L);
        String base = String.format(Locale.ROOT, "Base %.2f -> %.2f | Night x%.2f", baseStrength, targetBaseStrength, debugTimeMultiplier);
        String scheduled = "Scheduled: " + debugScheduledWind(dayTime);
        long manual = commandManualWindyTicksRemaining(now), forced = commandForcedStrengthTicksRemaining(now);
        String overrides = String.format(Locale.ROOT, "Forced period: %s | Lock: %s",
            manual > 0 ? String.format(Locale.ROOT, "+%.2f/%ds", manualWindyBoost, (manual + 19L) / 20L) : "off",
            forced > 0 ? String.format(Locale.ROOT, "%.2f/%ds%s", forcedStrength, (forced + 19L) / 20L,
                restoredStrengthOverride ? " [restored]" : "")
                : forcedStrengthEndTick >= 0L && now < forcedStrengthEndTick + STRENGTH_RETURN_TICKS ? (restoredStrengthOverride ? "returning [restored]" : "returning") : "off");
        return profile + "\n" + base + "\n" + scheduled + "\n" + overrides;
    }

    public String debugFactors(ServerLevel level) {
        if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.DISABLED) return "Wind disabled in this dimension.";
        long day = Math.floorDiv(level.getOverworldClockTime(), 24000L);
        return String.format(Locale.ROOT,
            "Night x%.2f (now x%.2f) | season x%.2f | global x%.2f | dimension %s x%.2f\nRaw %.2f | pre-scale cap %.2f | weather: %s\nStorm +%.2f | front +%.2f | tomorrow Breezy cooldown: %s\nGrace period: %s | Breezy Days: %s",
            nightMultiplier, debugTimeMultiplier, debugSeasonMultiplier, WindConfig.GLOBAL_STRENGTH_MULTIPLIER.get().floatValue(),
            WindDimensionSettings.mode(level).name(), WindDimensionSettings.mode(level).strengthScale(),
            debugRawStrength, WindConfig.MAX_EFFECTIVE_STRENGTH.get().floatValue(),
            debugWeatherRanges ? "custom ranges" : String.format(Locale.ROOT, "bonus +%.2f", debugWeatherBias),
            debugStormBoost, debugFrontBoost, DailyWindProfile.breezyAllowed(day + 1L, lastBreezyDay) ? "no" : "yes",
            formatGraceDays(graceTicksRemaining(level)),
            WindConfig.BREEZY_DAYS_ENABLED.get() ? "enabled" : "disabled");
    }

    private static String formatGraceDays(long ticks) {
        if (ticks <= 0L) return "inactive";
        // Round up to avoid displaying zero while the period is still active.
        return String.format(Locale.ROOT, "%.2f days remaining", Math.ceil(ticks / 240.0) / 100.0);
    }

    public float commandBaseStrength() { return baseStrength; }
    public float commandTargetBaseStrength() { return targetBaseStrength; }
    public float commandBaseDirection() { return baseDirection; }
    public long commandManualWindyTicksRemaining(long now) { return Math.max(0L, manualWindyEndTick - now); }
    public long commandForcedStrengthTicksRemaining(long now) { return Math.max(0L, forcedStrengthEndTick - now); }
    public float commandForcedStrength() { return forcedStrength; }
    /** Natural contribution weight for optional player-local weather adjustments. */
    public float naturalWeatherInfluence() { return localWeatherInfluence; }

    private void chooseNewTargets(ServerLevel level, RandomSource random, long now) {
        float min = WindConfig.MIN_BASE_STRENGTH.get().floatValue();
        float max = Math.max(min, WindConfig.MAX_BASE_STRENGTH.get().floatValue());
        float centeredRandom = (random.nextFloat() + random.nextFloat()) * 0.5f;
        targetBaseStrength = Mth.lerp(centeredRandom, min, max);

        float desiredTurbulence = 0.16f + random.nextFloat() * 0.34f;
        if (supportsWeather(level) && level.isRaining()) desiredTurbulence += 0.12f;
        if (supportsWeather(level) && level.isThundering()) desiredTurbulence += 0.18f;
        if (effectiveWindyPeriod) desiredTurbulence += 0.10f;
        if (effectiveStormFront) desiredTurbulence += 0.12f;
        targetTurbulence = Math.clamp(desiredTurbulence, 0.05f, 0.95f);

        targetDirectionInstability = Math.clamp(
            0.12f + random.nextFloat() * 0.42f + targetTurbulence * 0.16f, 0.05f, 0.90f
        );

        if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.VERY_WEAK) {
            targetTurbulence = Math.min(targetTurbulence, 0.10f);
            targetDirectionInstability = Math.min(targetDirectionInstability, 0.08f);
        }
        float maxTurn = 18.0f + targetDirectionInstability * 85.0f;
        float delta = (random.nextFloat() - random.nextFloat()) * maxTurn;
        if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.VERY_WEAK) delta *= 0.10f;
        if (forcedDirectionEndTick <= now) targetDirection = (!(WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.VERY_WEAK)
            && random.nextFloat() < 0.025f)
            ? random.nextFloat() * 360.0f
            : WindMath.normalizeDegrees(targetDirection + delta);

        int delay = 260 + random.nextInt(501);
        delay = Math.max(120, (int) (delay * (1.10f - targetTurbulence * 0.45f)));
        nextTargetTick = now + delay;
        setDirty();
    }

    private void maybeStartGust(ServerLevel level, RandomSource random, long now,
                                SeasonalWindCompat.Snapshot season, double intensity) {
        if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.VERY_WEAK) return;

        // A cluster schedules its followers independently of the usual natural gust check.
        // They may start before the previous gust fades away, but the normal scheduler is
        // otherwise left untouched.
        if (clusterGustsRemaining > 0) {
            if (!WindConfig.GUST_CLUSTERS_ENABLED.get()) {
                cancelCluster();
                setDirty();
                return;
            }
            if (now >= nextClusterGustTick) {
                startNaturalGust(level, random, now, season, intensity);
                clusterGustsRemaining--;
                if (clusterGustsRemaining > 0) {
                    scheduleClusterFollower(random, now);
                } else {
                    clusterEndTick = -1L;
                    nextClusterGustTick = -1L;
                    // 2-4 minutes *after the last cluster gust*, not the first.
                    clusterCooldownUntilTick = now + 2400L + random.nextInt(2401);
                    nextGustCheckTick = now + 100 + random.nextInt(181);
                }
                setDirty();
            }
            return;
        }
        if (gustEndTick > now || now < nextGustCheckTick) return;

        float chance = 0.07f + turbulence * 0.16f;
        if (supportsWeather(level) && level.isRaining()) chance += 0.09f;
        if (supportsWeather(level) && level.isThundering()) chance += 0.16f;
        if (effectiveWindyPeriod) chance += 0.12f;
        if (effectiveStormFront) chance += 0.12f;
        if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.REDUCED_GUSTY) chance += 0.13f;

        if (season != null) chance *= SeasonalWindCompat.gustFrequencyMultiplier(season, intensity);
        if (random.nextFloat() < Math.min(0.92f, chance)) {
            startNaturalGust(level, random, now, season, intensity);
            if (WindConfig.GUST_CLUSTERS_ENABLED.get() && now >= clusterCooldownUntilTick) {
                float clusterChance;
                if (supportsWeather(level) && level.isThundering()) clusterChance = 0.45f;
                else if (supportsWeather(level) && level.isRaining()) clusterChance = 0.35f;
                else if (effectiveWindyPeriod) clusterChance = 0.30f;
                else clusterChance = baseStrength + dailyBaseOffset < 0.16f ? 0.10f : 0.20f;
                if (effectiveStormFront) clusterChance += 0.08f;
                clusterChance = Math.min(0.95f, clusterChance * WindConfig.GUST_CLUSTER_CHANCE_MULTIPLIER.get().floatValue());
                if (random.nextFloat() < clusterChance) {
                    clusterGustsRemaining = 1 + random.nextInt(4); // total 2-5 gusts
                    clusterEndTick = now + 400L + random.nextInt(501); // 20-45 seconds
                    scheduleClusterFollower(random, now);
                }
            }
        }
        nextGustCheckTick = now + 100 + random.nextInt(181);
        setDirty();
    }

    private void scheduleClusterFollower(RandomSource random, long now) {
        // Reserve room for the remaining followers, so all of them start within the
        // 20-45-second event window. Individual gaps are randomized from 3 to 8 seconds.
        long available = Math.max(60L, clusterEndTick - now);
        int maximumGap = (int) Math.min(160L,
            Math.max(60L, available - (clusterGustsRemaining - 1L) * 60L));
        nextClusterGustTick = now + 60 + random.nextInt(maximumGap - 60 + 1);
    }

    private void cancelCluster() {
        clusterGustsRemaining = 0;
        nextClusterGustTick = -1L;
        clusterEndTick = -1L;
    }

    private void startNaturalGust(ServerLevel level, RandomSource random, long now,
                                  SeasonalWindCompat.Snapshot season, double intensity) {
        // Move the still-active gust into a bounded tail list before replacing the head.
        // At most four natural pulses can overlap with the 3-second minimum gap.
        if (gustEndTick > now) {
            overlappingGusts.add(new GustPulse(gustStartTick, gustEndTick, gustMagnitude,
                gustDirectionOffset, gustShape, gustAttackFraction, gustReleaseFraction));
        }
        int duration = 90 + random.nextInt(131);
        float gustRoll = random.nextFloat();
        float magnitude = 0.10f + 0.40f * (float) Math.pow(gustRoll, 1.35f - turbulence * 0.50f);
        if (supportsWeather(level) && level.isThundering()) magnitude += random.nextFloat() * 0.18f;
        if (random.nextFloat() < 0.035f) magnitude *= 1.60f;
        gustStartTick = now;
        gustEndTick = now + duration;
        gustMagnitude = season == null ? magnitude
            : magnitude * SeasonalWindCompat.gustIntensityMultiplier(season, intensity);
        gustDirectionOffset = (random.nextFloat() - random.nextFloat()) * (12.0f + directionInstability * 32.0f);

        float shapeRoll = random.nextFloat();
        if (shapeRoll < 0.40f) {
            gustShape = 0;
        } else if (shapeRoll < 0.80f) {
            gustShape = 1;
            gustAttackFraction = 0.02f + random.nextFloat() * 0.055f;
            gustReleaseFraction = 0.30f + random.nextFloat() * 0.30f;
        } else if (shapeRoll < 0.95f) {
            gustShape = 2;
            gustAttackFraction = 0.30f + random.nextFloat() * 0.30f;
            gustReleaseFraction = 0.05f + random.nextFloat() * 0.10f;
        } else {
            gustShape = 3;
            gustAttackFraction = 0.02f + random.nextFloat() * 0.06f;
            gustReleaseFraction = 0.04f + random.nextFloat() * 0.10f;
        }
    }

    private float gustEnvelope(long now) {
        return GustPulse.envelope(now, gustStartTick, gustEndTick,
            gustShape, gustAttackFraction, gustReleaseFraction);
    }

    private float currentGust(long now) {
        float head = gustMagnitude * gustEnvelope(now);
        float strongest = head;
        float total = head;
        for (GustPulse pulse : overlappingGusts) {
            float contribution = pulse.contribution(now);
            strongest = Math.max(strongest, contribution);
            total += contribution;
        }
        return GustPulse.blend(strongest, total);
    }

    private float currentGustDirection(long now) {
        float headEnvelope = gustEnvelope(now);
        float headContribution = gustMagnitude * headEnvelope;
        float weightedDirection = headContribution * gustDirectionOffset * headEnvelope;
        float total = headContribution;
        for (GustPulse pulse : overlappingGusts) {
            float envelope = pulse.envelope(now);
            float contribution = pulse.magnitude() * envelope;
            weightedDirection += contribution * pulse.directionOffset() * envelope;
            total += contribution;
        }
        return total > 0.00001f ? weightedDirection / total : 0.0f;
    }

    private void updateDailyProfile(ServerLevel level, RandomSource random) {
        long day = Math.floorDiv(level.getOverworldClockTime(), 24000L);
        boolean grace = graceTicksRemaining(level) > 0L;
        if (day != profileDay) {
            generateDailyProfile(day, random, grace);
            return;
        }
        // Live config changes must not leave an active disabled event in the saved profile.
        if (dailyProfile == DailyWindProfile.BREEZY && (!WindConfig.BREEZY_DAYS_ENABLED.get()
                || (!dailyProfileForced && (grace || WindConfig.BREEZY_DAY_CHANCE.get() <= 0.0)))) {
            dailyProfile = DailyWindProfile.ORDINARY;
            dailyProfileForced = false;
            dailyBaseOffset = (random.nextFloat() - random.nextFloat()) * 0.045f;
            setDirty();
        }
        if (dayHasWindyPeriod && (grace || WindConfig.WINDY_PERIOD_CHANCE.get() <= 0.0)) {
            dayHasWindyPeriod = false;
            windyStartDayTick = windyEndDayTick = 0;
            windyBoost = 0.0f;
            setDirty();
        }
    }

    private void generateDailyProfile(long day, RandomSource random, boolean grace) {
        if (profileDay == Long.MIN_VALUE) {
            phaseA = random.nextFloat() * (float) (Math.PI * 2.0);
            phaseB = random.nextFloat() * (float) (Math.PI * 2.0);
            baseDirection = targetDirection = random.nextFloat() * 360.0f;
        }
        profileDay = day;
        dailyProfileForced = false;
        dailyBaseOffset = (random.nextFloat() - random.nextFloat()) * 0.045f;
        dailyProfile = DailyWindProfile.roll(random.nextFloat(),
            WindConfig.CALM_DAY_CHANCE.get().floatValue(),
            grace || !WindConfig.BREEZY_DAYS_ENABLED.get() ? 0.0f : WindConfig.BREEZY_DAY_CHANCE.get().floatValue(), day, lastBreezyDay);
        boolean calmDay = dailyProfile == DailyWindProfile.CALM;
        if (calmDay) {
            dailyBaseOffset -= 0.17f + random.nextFloat() * 0.16f;
        } else if (dailyProfile == DailyWindProfile.BREEZY) {
            dailyBaseOffset += 0.30f + random.nextFloat() * 0.10f;
            lastBreezyDay = day;
        } else if (random.nextFloat() < 0.12f) {
            dailyBaseOffset += 0.08f + random.nextFloat() * 0.13f;
        }

        float nightRoll = random.nextFloat();
        if (nightRoll < 0.72f) {
            // Most nights are calmer.
            nightMultiplier = 0.50f + random.nextFloat() * 0.32f;
        } else if (nightRoll < 0.94f) {
            // Some nights remain normal or slightly windy.
            nightMultiplier = 0.86f + random.nextFloat() * 0.30f;
        } else {
            // Rare exception: the night itself is unusually windy, even without a storm.
            nightMultiplier = 1.20f + random.nextFloat() * 0.45f;
        }

        // Scheduled high-wind spells cannot overwrite a naturally calm day's identity.
        // A user-triggered windy spell and incoming weather can still override it.
        dayHasWindyPeriod = !grace && !calmDay && random.nextFloat() < WindConfig.WINDY_PERIOD_CHANCE.get();
        if (dayHasWindyPeriod) {
            int minDuration = WindConfig.WINDY_PERIOD_MIN_TICKS.get();
            int maxDuration = Math.max(minDuration, WindConfig.WINDY_PERIOD_MAX_TICKS.get());
            int duration = minDuration + random.nextInt(maxDuration - minDuration + 1);
            // Fit the full scheduled duration into the current profile day. Previously a
            // period crossing midnight was cut short when the next day's profile replaced it.
            duration = Math.min(duration, 24000);
            windyStartDayTick = random.nextInt(24000 - duration + 1);
            windyEndDayTick = windyStartDayTick + duration;
            windyBoost = 0.28f + random.nextFloat() * 0.20f;
            if (random.nextFloat() < 0.09f) windyBoost += 0.15f + random.nextFloat() * 0.16f;
        } else {
            windyStartDayTick = windyEndDayTick = 0;
            windyBoost = 0.0f;
        }
        setDirty();
    }

    private boolean isWindyPeriod(long dayTime) {
        if (!dayHasWindyPeriod) return false;
        int t = (int) Math.floorMod(dayTime, 24000L);
        // v0.2.5 schedules complete events within their originating Minecraft day.
        // Accept the old wrapped representation when loading pre-update world data.
        if (windyStartDayTick <= windyEndDayTick) return t >= windyStartDayTick && t < windyEndDayTick;
        return t >= windyStartDayTick || t < windyEndDayTick;
    }

    private void updateStormProfile(ServerLevel level, RandomSource random) {
        if (!supportsWeather(level)) {
            if (activeStormBoost != 0.0f || stormFrontChecked || stormFrontPlanned || upcomingStormBoost != 0.0f) {
                activeStormBoost = 0.0f;
                clearUpcomingStormPlan();
            }
            wasRaining = false;
            return;
        }

        boolean raining = level.isRaining();
        if (raining && !wasRaining) {
            // If a front was predicted, its windiness continues into the actual rain. Worlds loaded
            // in the middle of rain still get a modest randomized storm profile instead of zero.
            if (upcomingStormBoost > 0.0f) {
                activeStormBoost = upcomingStormBoost;
            } else {
                activeStormBoost = random.nextFloat() < 0.35f ? 0.04f + random.nextFloat() * 0.10f : 0.0f;
            }
            stormFrontChecked = false;
            stormFrontPlanned = false;
            stormFrontBoost = 0.0f;
            upcomingStormBoost = 0.0f;
            setDirty();
        } else if (!raining && wasRaining) {
            activeStormBoost = 0.0f;
            stormFrontChecked = false;
            stormFrontPlanned = false;
            stormFrontBoost = 0.0f;
            upcomingStormBoost = 0.0f;
            setDirty();
        }
        wasRaining = raining;
    }

    private void updateStormFront(ServerLevel level, RandomSource random) {
        if (!supportsWeather(level) || !level.getGameRules().get(GameRules.ADVANCE_WEATHER)) {
            clearUpcomingStormPlan();
            return;
        }

        var weather = level.getServer().getWeatherData();
        int rainTime = weather.getRainTime();
        int lead = WindConfig.PRE_STORM_LEAD_TICKS.get();

        if (level.isRaining()) return;

        // Vanilla's clear-weather timer can intentionally suppress the normal rain countdown.
        // Do not advertise a front while that override is active.
        if (weather.getClearWeatherTime() > 0) {
            clearUpcomingStormPlan();
            return;
        }

        // Well outside the forecast window, allow the next approaching rain transition to roll a
        // fresh profile. rainTime counts down to the next vanilla rain-state toggle while clear.
        if (rainTime <= 0 || rainTime > lead + 600) {
            if (rainTime > lead + 600) clearUpcomingStormPlan();
            return;
        }

        if (!stormFrontChecked && rainTime <= lead) {
            stormFrontChecked = true;
            stormFrontPlanned = random.nextFloat() < WindConfig.PRE_STORM_FRONT_CHANCE.get();
            stormFrontBoost = 0.0f;
            upcomingStormBoost = 0.0f;

            if (stormFrontPlanned) {
                // The same roll drives both the pre-rain buildup and the extra wind during the rain,
                // making a windy front a genuine warning of a windier-than-normal storm.
                upcomingStormBoost = 0.08f + random.nextFloat() * 0.22f;
                if (random.nextFloat() < 0.12f) upcomingStormBoost += 0.12f + random.nextFloat() * 0.20f;

                int thunderTime = weather.getThunderTime();
                if (thunderTime > 0 && thunderTime <= lead) {
                    upcomingStormBoost += 0.06f + random.nextFloat() * 0.10f;
                }

                stormFrontBoost = upcomingStormBoost * (0.55f + random.nextFloat() * 0.30f);
            }
            setDirty();
        }
    }

    private void clearUpcomingStormPlan() {
        if (!stormFrontChecked && !stormFrontPlanned && stormFrontBoost == 0.0f && upcomingStormBoost == 0.0f) return;
        stormFrontChecked = false;
        stormFrontPlanned = false;
        stormFrontBoost = 0.0f;
        upcomingStormBoost = 0.0f;
        setDirty();
    }

    private boolean isPreStormWindow(ServerLevel level) {
        if (!supportsWeather(level) || !level.getGameRules().get(GameRules.ADVANCE_WEATHER)) return false;
        if (level.isRaining()) return false;
        var weather = level.getServer().getWeatherData();
        int rainTime = weather.getRainTime();
        return weather.getClearWeatherTime() <= 0 && rainTime > 0 && rainTime <= WindConfig.PRE_STORM_LEAD_TICKS.get();
    }

    private static boolean supportsWeather(ServerLevel level) {
        // The Beyond explicitly synchronizes rain and thunder in the End;
        // recognize its Migration Storm without altering any vanilla End world.
        if (BeyondEndWindCompat.scopedEnd(level)) return true;
        // The End has skylight but no weather. Keep the Nether and End independent of
        // any rain/thunder timers inherited from the dimension's level data.
        return level.dimension() != net.minecraft.world.level.Level.NETHER
            && level.dimension() != net.minecraft.world.level.Level.END
            && level.canHaveWeather();
    }

    private static float nightFactor(long dayTime) {
        int t = (int) Math.floorMod(dayTime, 24000L);
        if (t < 12000) return 0.0f;
        if (t < 14000) return (t - 12000) / 2000.0f;
        if (t < 22000) return 1.0f;
        return 1.0f - (t - 22000) / 2000.0f;
    }

    /** Only used for Simple Clouds' player-local weather; public WindApi stays unchanged. */
    public float localWeatherRangeDifference(float localRain, float localThunder) {
        if (!weatherRangesActive) return 0.0f;
        return localWeatherInfluence * (WeatherWindProfiles.sample(weatherRangePosition, localRain, localThunder)
            - WeatherWindProfiles.sample(weatherRangePosition, weatherGlobalRain, weatherGlobalThunder));
    }

    public WindSnapshot snapshot(long gameTime) {
        return new WindSnapshot(
            effectiveStrength,
            effectiveDirection,
            Math.clamp(turbulence, 0.0f, 1.0f),
            Math.clamp(directionInstability, 0.0f, 1.0f),
            effectiveGust,
            effectiveWindyPeriod,
            effectiveStormFront,
            gameTime
        );
    }
}
