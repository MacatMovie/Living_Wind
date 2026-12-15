package com.macatmovie.livingwind.network;

import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.EntityWindFilter;
import net.minecraft.server.level.ServerPlayer;
import com.macatmovie.livingwind.wind.WindSnapshot;
import com.macatmovie.livingwind.wind.CloudDrift;
import com.macatmovie.livingwind.server.WindSavedData;
import net.minecraft.network.FriendlyByteBuf;

public record WindSyncPayload(
    float strength,
    float directionDegrees,
    float turbulence,
    float directionInstability,
    float gustStrength,
    int flags,
    long gameTime,
    boolean altitudeScalingEnabled,
    int altitudeMinY,
    int altitudeMaxY,
    float altitudeMinMultiplier,
    float altitudeMaxMultiplier,
    float treasureBalloonsWindMultiplier,
    float alekiShipsWindScale,
    float valkyrienSailsWindMultiplier,
    boolean entityWindPlayers,
    float entityWindClearWeatherMultiplier,
    float entityWindRainMultiplier,
    float entityWindThunderMultiplier,
    float entityWindPlayerMultiplier,
    float entityWindPlayerGroundedMultiplier,
    boolean entityWindBoats,
    float entityWindBoatMultiplier,
    boolean gliderWindEnabled,
    float gliderWindInfluence,
    String debugSummary,
    boolean immersiveAircraftWindEnabled,
    float immersiveAircraftWindInfluence,
    float playerGroundWindThreshold,
    float playerAirWindThreshold,
    boolean playerDirectionalWind,
    float playerDirectionalMultiplier,
    float mekanismWindFactor,
    float ieGliderWindInfluence,
    float ieWindmillFactor,
    String shelterRules,
    String cloudDimension,
    CloudDrift.Sample cloudDrift
) {
    public static WindSyncPayload decode(FriendlyByteBuf buf) {
        return new WindSyncPayload(
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readVarInt(),
            buf.readVarLong(),
            buf.readBoolean(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readBoolean(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readBoolean(),
            buf.readFloat(),
            buf.readBoolean(),
            buf.readFloat(),
            buf.readUtf(512),
            buf.readBoolean(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readBoolean(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readUtf(32767),
            buf.readUtf(32767),
            CloudDrift.Sample.checked(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble())
        );
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeFloat(strength);
        buf.writeFloat(directionDegrees);
        buf.writeFloat(turbulence);
        buf.writeFloat(directionInstability);
        buf.writeFloat(gustStrength);
        buf.writeVarInt(flags);
        buf.writeVarLong(gameTime);
        buf.writeBoolean(altitudeScalingEnabled);
        buf.writeVarInt(altitudeMinY);
        buf.writeVarInt(altitudeMaxY);
        buf.writeFloat(altitudeMinMultiplier);
        buf.writeFloat(altitudeMaxMultiplier);
        buf.writeFloat(treasureBalloonsWindMultiplier);
        buf.writeFloat(alekiShipsWindScale);
        buf.writeFloat(valkyrienSailsWindMultiplier);
        buf.writeBoolean(entityWindPlayers);
        buf.writeFloat(entityWindClearWeatherMultiplier);
        buf.writeFloat(entityWindRainMultiplier);
        buf.writeFloat(entityWindThunderMultiplier);
        buf.writeFloat(entityWindPlayerMultiplier);
        buf.writeFloat(entityWindPlayerGroundedMultiplier);
        buf.writeBoolean(entityWindBoats);
        buf.writeFloat(entityWindBoatMultiplier);
        buf.writeBoolean(gliderWindEnabled);
        buf.writeFloat(gliderWindInfluence);
        buf.writeUtf(debugSummary, 512);
        buf.writeBoolean(immersiveAircraftWindEnabled);
        buf.writeFloat(immersiveAircraftWindInfluence);
        buf.writeFloat(playerGroundWindThreshold);
        buf.writeFloat(playerAirWindThreshold);
        buf.writeBoolean(playerDirectionalWind);
        buf.writeFloat(playerDirectionalMultiplier);
        buf.writeFloat(mekanismWindFactor);
        buf.writeFloat(ieGliderWindInfluence);
        buf.writeFloat(ieWindmillFactor);
        buf.writeUtf(shelterRules, 32767);
        buf.writeUtf(cloudDimension, 32767);
        buf.writeDouble(cloudDrift.x());
        buf.writeDouble(cloudDrift.z());
        buf.writeDouble(cloudDrift.vx());
        buf.writeDouble(cloudDrift.vz());
    }

    public static WindSyncPayload from(ServerPlayer player, WindSnapshot s, boolean windDisabled, String debugSummary) {
        int flags = (WindConfig.PLAYER_GROUNDED_WIND_MODE.get().visible(WindConfig.PLAYER_DIRECTIONAL_WIND.get()).flags()) | (s.windyPeriod() ? 1 : 0) | (s.stormFront() ? 2 : 0)
            | (WindConfig.CREATE_WINDMILLS_ENABLED.get() ? 4 : 0)
            | (WindConfig.SMALL_SHIPS_WIND_ENABLED.get() ? 16 : 0)
            | (WindConfig.VALKYRIEN_SAILS_WIND_ENABLED.get() ? 512 : 0)
            | (WindConfig.TREASURE_BALLOONS_WIND_ENABLED.get() ? 32 : 0)
            | (WindConfig.ALEKI_SHIPS_WIND_ENABLED.get() ? 128 : 0)
            | (windDisabled ? 64 : 0)
            | (WindConfig.ENTITY_WIND_CHECK_SHELTER.get() ? 256 : 0)
            | (com.macatmovie.livingwind.compat.ImmersiveVehicleWind.encodedScale() << 10);
        var clouds = WindSavedData.get(player.serverLevel()).cloudDrift();
        return new WindSyncPayload(
            s.strength(), s.directionDegrees(), s.turbulence(), s.directionInstability(),
            s.gustStrength(), flags, s.gameTime(),
            WindConfig.ALTITUDE_SCALING_ENABLED.get(),
            WindConfig.ALTITUDE_MIN_Y.get(),
            WindConfig.ALTITUDE_MAX_Y.get(),
            WindConfig.ALTITUDE_MIN_MULTIPLIER.get().floatValue(),
            WindConfig.ALTITUDE_MAX_MULTIPLIER.get().floatValue(),
            WindConfig.TREASURE_BALLOONS_WIND_MULTIPLIER.get().floatValue(),
            WindConfig.ALEKI_SHIPS_WIND_SCALE.get().floatValue(),
            WindConfig.VALKYRIEN_SAILS_WIND_MULTIPLIER.get().floatValue(),
            WindConfig.ENTITY_WIND_ENABLED.get() && WindConfig.ENTITY_WIND_PLAYERS.get(),
            WindConfig.ENTITY_WIND_CLEAR_WEATHER_MULTIPLIER.get().floatValue(),
            WindConfig.ENTITY_WIND_RAIN_MULTIPLIER.get().floatValue(),
            WindConfig.ENTITY_WIND_THUNDER_MULTIPLIER.get().floatValue(),
            (float)(WindConfig.ENTITY_WIND_PLAYER_MULTIPLIER.get() * EntityWindFilter.multiplier(player)),
            (float)(WindConfig.ENTITY_WIND_PLAYER_GROUNDED_MULTIPLIER.get() * EntityWindFilter.multiplier(player)),
            WindConfig.ENTITY_WIND_ENABLED.get() && WindConfig.ENTITY_WIND_BOATS.get(),
            (float)(WindConfig.ENTITY_WIND_BOAT_MULTIPLIER.get() * EntityWindFilter.multiplier(player.getVehicle())),
            WindConfig.GLIDER_WIND_ENABLED.get(),
            WindConfig.GLIDER_WIND_INFLUENCE.get().floatValue(),
            debugSummary,
            WindConfig.IMMERSIVE_AIRCRAFT_WIND_ENABLED.get(),
            WindConfig.IMMERSIVE_AIRCRAFT_WIND_INFLUENCE.get().floatValue(),
            WindConfig.PLAYER_GROUND_WIND_THRESHOLD.get().floatValue(),
            WindConfig.PLAYER_AIR_WIND_THRESHOLD.get().floatValue(),
            WindConfig.PLAYER_DIRECTIONAL_WIND.get(),
            WindConfig.PLAYER_DIRECTIONAL_MULTIPLIER.get().floatValue(),
            WindConfig.MEKANISM_WIND_ENABLED.get() ? (float)com.macatmovie.livingwind.compat.MekanismWindMath.factor(
                com.macatmovie.livingwind.api.WindApi.get(player.serverLevel()).strength(), WindConfig.MEKANISM_WIND_INFLUENCE.get()) : -1.0f,
            WindConfig.IE_GLIDER_WIND_ENABLED.get() ? WindConfig.IE_GLIDER_WIND_INFLUENCE.get().floatValue() : 0.0f,
            WindConfig.IE_WINDMILL_WIND_ENABLED.get() ? (float)com.macatmovie.livingwind.compat.MekanismWindMath.factor(
                com.macatmovie.livingwind.api.WindApi.get(player.serverLevel()).strength(), WindConfig.IE_WINDMILL_WIND_INFLUENCE.get()) : -1.0f,
            com.macatmovie.livingwind.wind.ShelterRules.serverWire(),
            player.serverLevel().dimension().location().toString(),
            windDisabled ? clouds.stationary() : clouds
        );
    }

    public boolean windDisabled() { return (flags & 64) != 0; }
    public boolean entityWindCheckShelter() { return (flags & 256) != 0; }
    public boolean windyPeriod() { return (flags & 1) != 0; }
    public boolean stormFront() { return (flags & 2) != 0; }
    public boolean createWindmillsEnabled() { return (flags & 4) != 0; }
    public boolean treasureBalloonsWindEnabled() { return (flags & 32) != 0; }
    public boolean valkyrienSailsWindEnabled() { return (flags & 512) != 0; }
    public boolean smallShipsWindEnabled() { return (flags & 16) != 0; }
    public boolean alekiShipsWindEnabled() { return (flags & 128) != 0; }
}
