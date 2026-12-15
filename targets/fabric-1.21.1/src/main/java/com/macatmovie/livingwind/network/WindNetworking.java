package com.macatmovie.livingwind.network;
import com.macatmovie.livingwind.balloon.ConfettiBurst;
import com.macatmovie.livingwind.balloon.BalloonStrike;

import com.macatmovie.livingwind.wind.WindSnapshot;
import com.macatmovie.livingwind.server.WindSavedData;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class WindNetworking {
    private WindNetworking() {}
    public static void register() {
        PayloadTypeRegistry.playS2C().register(com.macatmovie.livingwind.balloon.BalloonBurst.TYPE, com.macatmovie.livingwind.balloon.BalloonBurst.CODEC);
        PayloadTypeRegistry.playS2C().register(com.macatmovie.livingwind.balloon.ConfettiBurst.TYPE, com.macatmovie.livingwind.balloon.ConfettiBurst.CODEC);
        PayloadTypeRegistry.playC2S().register(BalloonStrike.TYPE,BalloonStrike.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(BalloonStrike.TYPE,(hit,ctx)->ctx.server().execute(()->BalloonStrike.handle(hit,ctx.player())));

        PayloadTypeRegistry.playS2C().register(com.macatmovie.livingwind.balloon.TetherRules.TYPE,com.macatmovie.livingwind.balloon.TetherRules.CODEC);
        PayloadTypeRegistry.playS2C().register(WindSyncPayload.TYPE, WindSyncPayload.STREAM_CODEC);
    }
    public static void sendToLevel(ServerLevel level, WindSnapshot snapshot) {
        for (ServerPlayer player : level.players()) sendToPlayer(player, snapshot);
    }
    public static void sendToPlayer(ServerPlayer player, WindSnapshot snapshot) {
        com.macatmovie.livingwind.balloon.TetherRules.sync(player);
        boolean blocked = WindDimensionBlacklist.contains(player.serverLevel());
        WindSnapshot effective = blocked ? WindDimensionBlacklist.calm(player.serverLevel().getGameTime()) : snapshot;
        if (ServerPlayNetworking.canSend(player, WindSyncPayload.TYPE))
            ServerPlayNetworking.send(player, WindSyncPayload.from(player, effective, blocked, player.serverLevel().dimension().location(), blocked ? "Day Mode: wind disabled" : WindSavedData.get(player.serverLevel()).debugSummary(player.serverLevel())));
    }
}
