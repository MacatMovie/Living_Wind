package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.server.WindSavedData;
import com.macatmovie.livingwind.wind.WindSnapshot;
import com.macatmovie.livingwind.wind.WindDimensionSettings;
import dev.nonamecrackers2.simpleclouds.api.SimpleCloudsAPI;
import dev.nonamecrackers2.simpleclouds.api.common.cloud.weather.WeatherType;
import dev.nonamecrackers2.simpleclouds.api.common.world.ScAPICloudManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

/** Optional Simple Clouds integration: sample local weather, never alter cloud movement. */
public final class SimpleCloudsWindCompat {
    private SimpleCloudsWindCompat() {}

    /** The class is referenced only when Simple Clouds is installed. */
    public static WindSnapshot atPlayer(ServerPlayer player, WindSnapshot wind) {
        var level = player.serverLevel();
        if (!level.dimensionType().hasSkyLight()) return wind;

        ScAPICloudManager clouds = SimpleCloudsAPI.getApi().getCloudManager(level);
        if (clouds == null || clouds.shouldUseVanillaWeather()) return wind;

        float x = (float) player.getX();
        float z = (float) player.getZ();
        float y = (float) player.getY();
        var local = clouds.getCloudTypeAtPosition(x, z);
        if (local == null || local.getLeft() == null) return wind;

        WeatherType weather = local.getLeft().weatherType();
        // getRainLevel includes storm fade and altitude, avoiding wind bonuses outside rain cells.
        float rain = weather.includesRain() ? Mth.clamp(clouds.getRainLevel(x, y, z), 0.0f, 1.0f) : 0.0f;
        // The same weather-cell fade controls lightning-only storm areas too.
        float thunder = weather.includesThunder() ? Mth.clamp((0.7f - local.getRight()) / 0.1f, 0.0f, 1.0f) : 0.0f;
        WindSavedData state = WindSavedData.get(level);
        float dimensionScale = WindDimensionSettings.mode(level).strengthScale();
        if (state.commandForcedStrengthTicksRemaining(level.getGameTime()) > 0L) return wind;
        if (WindConfig.WEATHER_STRENGTH_RANGES_ENABLED.get()) {
            // Compute only the change from the global weather range to the local weather
            // cell. Preserve the same ordinary fluctuation position, gusts and API values.
            // Direct strength commands must remain authoritative even under a local storm.
            float difference = state.localWeatherRangeDifference(rain, thunder);
            float globalScale = WindConfig.GLOBAL_STRENGTH_MULTIPLIER.get().floatValue() * dimensionScale;
            float limit = WindConfig.MAX_EFFECTIVE_STRENGTH.get().floatValue() * globalScale;
            float strength = Mth.clamp(wind.strength() + difference * globalScale, 0.0f, state.naturalWeatherInfluence() < 1.0f ? Math.max(limit, wind.strength()) : limit);
            return new WindSnapshot(strength, wind.directionDegrees(), wind.turbulence(),
                wind.directionInstability(), wind.gustStrength(), wind.windyPeriod(), wind.stormFront(), wind.gameTime());
        }
        float localBias = rain * WindConfig.RAIN_STRENGTH_BONUS.get().floatValue()
            + thunder * WindConfig.THUNDER_STRENGTH_BONUS.get().floatValue();
        // When Simple Clouds replaces vanilla weather, global rain/thunder bonuses do not
        // usually apply. Avoid accidentally stacking the same bonus when they do.
        float vanillaBias = (level.isRaining() ? WindConfig.RAIN_STRENGTH_BONUS.get().floatValue() : 0f)
            + (level.isThundering() ? WindConfig.THUNDER_STRENGTH_BONUS.get().floatValue() : 0f);
        float adjustment = (localBias - vanillaBias) * WindConfig.GLOBAL_STRENGTH_MULTIPLIER.get().floatValue() * dimensionScale * state.naturalWeatherInfluence();
        float limit = WindConfig.MAX_EFFECTIVE_STRENGTH.get().floatValue()
            * WindConfig.GLOBAL_STRENGTH_MULTIPLIER.get().floatValue() * dimensionScale;
        float strength = Mth.clamp(wind.strength() + adjustment, 0f, state.naturalWeatherInfluence() < 1.0f ? Math.max(limit, wind.strength()) : limit);
        return new WindSnapshot(strength, wind.directionDegrees(), wind.turbulence(),
            wind.directionInstability(), wind.gustStrength(), wind.windyPeriod(), wind.stormFront(), wind.gameTime());
    }
}
