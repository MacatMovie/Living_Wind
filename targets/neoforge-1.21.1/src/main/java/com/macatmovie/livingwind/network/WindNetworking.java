package com.macatmovie.livingwind.network;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.wind.WindSnapshot;
import com.macatmovie.livingwind.server.WindSavedData;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import com.macatmovie.livingwind.wind.BeyondEndWindCompat;
import com.macatmovie.livingwind.api.WindApi;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class WindNetworking {
    private WindNetworking() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("13");
        registrar.playToClient(com.macatmovie.livingwind.balloon.TetherRules.TYPE, com.macatmovie.livingwind.balloon.TetherRules.CODEC,
            (rules,ctx) -> com.macatmovie.livingwind.balloon.TetherSettings.accept(rules));
        registrar.playToClient(com.macatmovie.livingwind.balloon.ConfettiBurst.TYPE,
            com.macatmovie.livingwind.balloon.ConfettiBurst.CODEC,
            (burst,ctx) -> com.macatmovie.livingwind.client.instrument.ConfettiParticle.emit(burst));
        registrar.playToClient(com.macatmovie.livingwind.balloon.BalloonBurst.TYPE,
            com.macatmovie.livingwind.balloon.BalloonBurst.CODEC,
            (burst,ctx) -> com.macatmovie.livingwind.client.instrument.BalloonRenderer.burst(burst));
        registrar.playToServer(com.macatmovie.livingwind.balloon.BalloonStrike.TYPE, com.macatmovie.livingwind.balloon.BalloonStrike.CODEC,
            com.macatmovie.livingwind.balloon.BalloonStrike::handle);
        registrar.playToClient(
            WindSyncPayload.TYPE,
            WindSyncPayload.STREAM_CODEC,
            (payload, context) -> {
                ClientWindState.accept(payload);
                com.macatmovie.livingwind.compat.ImmersiveVehicleWind.sync(payload.flags());
                ClientWindState.setHighSeasWindEnabled(payload.highSeasWindEnabled());
                com.macatmovie.livingwind.compat.CreateAtmosphericsWindCompat.onWindSync(payload);
            }
        );
    }

    private static WindSnapshot withLocalWeather(ServerPlayer player, WindSnapshot snapshot) {
        if (net.neoforged.fml.ModList.get().isLoaded("simpleclouds")) {
            return com.macatmovie.livingwind.compat.SimpleCloudsWindCompat.atPlayer(player, snapshot);
        }
        return snapshot;
    }

    public static void sendToLevel(ServerLevel level, WindSnapshot snapshot) {
        for (ServerPlayer player : level.players()) {
            sendToPlayer(player, snapshot);
        }
    }

    public static void sendToPlayer(ServerPlayer player, WindSnapshot snapshot) {
        com.macatmovie.livingwind.balloon.TetherRules.sync(player);
        boolean blocked = WindDimensionBlacklist.contains(player.serverLevel());
        // The Beyond's clear-weather breeze is biome-scoped. Send each player
        // their OWN position-aware wind rather than broadcasting the same
        // dimension-wide snapshot (which is calm outside End storms).
        WindSnapshot effective = blocked ? WindDimensionBlacklist.calm(player.serverLevel().getGameTime())
            : BeyondEndWindCompat.scopedEnd(player.serverLevel())
                ? WindApi.getAt(player.serverLevel(), player.blockPosition())
                : withLocalWeather(player, snapshot);
        PacketDistributor.sendToPlayer(player, WindSyncPayload.from(player, effective, blocked, blocked ? "Day Mode: wind disabled" : WindSavedData.get(player.serverLevel()).debugSummary(player.serverLevel())));
    }
}
