package com.macatmovie.livingwind.network;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.EntityWindFilter;
import net.minecraft.server.level.ServerPlayer;
import com.macatmovie.livingwind.wind.WindSnapshot;
import com.macatmovie.livingwind.wind.CloudDrift;
import com.macatmovie.livingwind.server.WindSavedData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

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
    float createAtmosphericsWindMultiplier,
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
) implements CustomPacketPayload {
    public static final Type<WindSyncPayload> TYPE = new Type<>(LivingWind.id("wind_sync"));

    public static final StreamCodec<ByteBuf, WindSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public WindSyncPayload decode(ByteBuf buf) {
            return new WindSyncPayload(
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.VAR_LONG.decode(buf),
                buf.readBoolean(),
                ByteBufCodecs.VAR_INT.decode(buf),
                ByteBufCodecs.VAR_INT.decode(buf),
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
                buf.readFloat(),
                ByteBufCodecs.STRING_UTF8.decode(buf),
                buf.readBoolean(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readBoolean(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                ByteBufCodecs.STRING_UTF8.decode(buf),
                ByteBufCodecs.STRING_UTF8.decode(buf),
                CloudDrift.Sample.checked(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble())
            );
        }

        @Override
        public void encode(ByteBuf buf, WindSyncPayload value) {
            buf.writeFloat(value.strength());
            buf.writeFloat(value.directionDegrees());
            buf.writeFloat(value.turbulence());
            buf.writeFloat(value.directionInstability());
            buf.writeFloat(value.gustStrength());
            ByteBufCodecs.VAR_INT.encode(buf, value.flags());
            ByteBufCodecs.VAR_LONG.encode(buf, value.gameTime());
            buf.writeBoolean(value.altitudeScalingEnabled());
            ByteBufCodecs.VAR_INT.encode(buf, value.altitudeMinY());
            ByteBufCodecs.VAR_INT.encode(buf, value.altitudeMaxY());
            buf.writeFloat(value.altitudeMinMultiplier());
            buf.writeFloat(value.altitudeMaxMultiplier());
            buf.writeFloat(value.treasureBalloonsWindMultiplier());
            buf.writeBoolean(value.entityWindPlayers());
            buf.writeFloat(value.entityWindClearWeatherMultiplier());
            buf.writeFloat(value.entityWindRainMultiplier());
            buf.writeFloat(value.entityWindThunderMultiplier());
            buf.writeFloat(value.entityWindPlayerMultiplier());
            buf.writeFloat(value.entityWindPlayerGroundedMultiplier());
            buf.writeBoolean(value.entityWindBoats());
            buf.writeFloat(value.entityWindBoatMultiplier());
            buf.writeBoolean(value.gliderWindEnabled());
            buf.writeFloat(value.gliderWindInfluence());
            buf.writeFloat(value.createAtmosphericsWindMultiplier());
            ByteBufCodecs.STRING_UTF8.encode(buf, value.debugSummary());
            buf.writeBoolean(value.immersiveAircraftWindEnabled());
            buf.writeFloat(value.immersiveAircraftWindInfluence());
            buf.writeFloat(value.playerGroundWindThreshold());
            buf.writeFloat(value.playerAirWindThreshold());
            buf.writeBoolean(value.playerDirectionalWind());
            buf.writeFloat(value.playerDirectionalMultiplier());
            buf.writeFloat(value.mekanismWindFactor());
            buf.writeFloat(value.ieGliderWindInfluence());
            buf.writeFloat(value.ieWindmillFactor());
            ByteBufCodecs.STRING_UTF8.encode(buf, value.shelterRules());
            ByteBufCodecs.STRING_UTF8.encode(buf, value.cloudDimension());
            buf.writeDouble(value.cloudDrift().x());
            buf.writeDouble(value.cloudDrift().z());
            buf.writeDouble(value.cloudDrift().vx());
            buf.writeDouble(value.cloudDrift().vz());
        }
    };

    public static WindSyncPayload from(ServerPlayer player, WindSnapshot s, boolean windDisabled, String debugSummary) {
        int flags = (WindConfig.PLAYER_GROUNDED_WIND_MODE.get().visible(WindConfig.PLAYER_DIRECTIONAL_WIND.get()).flags()) | (s.windyPeriod() ? 1 : 0) | (s.stormFront() ? 2 : 0)
            | (WindConfig.CREATE_WINDMILLS_ENABLED.get() ? 4 : 0)
            | (WindConfig.HIGH_SEAS_WIND_ENABLED.get() ? 8 : 0)
            | (WindConfig.SMALL_SHIPS_WIND_ENABLED.get() ? 16 : 0)
            | (WindConfig.TREASURE_BALLOONS_WIND_ENABLED.get() ? 32 : 0)
            | (windDisabled ? 64 : 0)
            | (WindConfig.ENTITY_WIND_CHECK_SHELTER.get() ? 256 : 0)
            | (WindConfig.CREATE_ATMOSPHERICS_WIND_ENABLED.get() ? 512 : 0)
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
            WindConfig.CREATE_ATMOSPHERICS_WIND_MULTIPLIER.get().floatValue(),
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

    // Valkyrien Sails is a 1.20.1-only integration. Shared ClientWindState
    // reads these accessors on every loader; 1.21.1 intentionally carries no
    // Sails data and must not interpret its reused flags as Sails settings.
    public boolean valkyrienSailsWindEnabled() { return false; }
    public float valkyrienSailsWindMultiplier() { return 1.0f; }

    public boolean windDisabled() { return (flags & 64) != 0; }
    public boolean entityWindCheckShelter() { return (flags & 256) != 0; }
    public boolean windyPeriod() { return (flags & 1) != 0; }
    public boolean stormFront() { return (flags & 2) != 0; }
    public boolean createWindmillsEnabled() { return (flags & 4) != 0; }
    public boolean treasureBalloonsWindEnabled() { return (flags & 32) != 0; }
    public boolean smallShipsWindEnabled() { return (flags & 16) != 0; }
    /** Server-authoritative toggle, synchronized alongside Treasure Balloons settings. */
    public boolean highSeasWindEnabled() { return (flags & 8) != 0; }
    public boolean createAtmosphericsWindEnabled() { return (flags & 512) != 0; }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
