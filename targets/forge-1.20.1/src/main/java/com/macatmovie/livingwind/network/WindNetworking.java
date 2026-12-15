package com.macatmovie.livingwind.network;
import com.macatmovie.livingwind.balloon.ConfettiBurst;
import com.macatmovie.livingwind.balloon.BalloonStrike;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.balloon.*;
import com.macatmovie.livingwind.wind.WindSnapshot;
import com.macatmovie.livingwind.server.WindSavedData;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class WindNetworking {
    private static final String PROTOCOL = "15";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(LivingWind.MOD_ID, "main"),
        () -> PROTOCOL,
        PROTOCOL::equals,
        PROTOCOL::equals
    );
    private static boolean initialized;

    private WindNetworking() {}

    public static void sendStrike(BalloonStrike hit) { CHANNEL.sendToServer(hit); }

    public static void init() {
        if (initialized) return;
        initialized = true;
        CHANNEL.registerMessage(3, BalloonBurst.class, BalloonBurst::encode, BalloonBurst::decode, (burst,ctx) -> {
            ctx.get().enqueueWork(() -> com.macatmovie.livingwind.client.instrument.BalloonRenderer.burst(burst));
            ctx.get().setPacketHandled(true);
        }, java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(4, ConfettiBurst.class, ConfettiBurst::encode, ConfettiBurst::decode, (burst,ctx) -> {
            ctx.get().enqueueWork(() -> com.macatmovie.livingwind.client.instrument.ConfettiParticle.emit(burst));
            ctx.get().setPacketHandled(true);
        }, java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2,BalloonStrike.class,BalloonStrike::encode,BalloonStrike::decode,(hit,ctx)->{
            ServerPlayer sender=ctx.get().getSender();
            if (sender!=null) ctx.get().enqueueWork(()->BalloonStrike.handle(hit,sender));
            ctx.get().setPacketHandled(true);
        },java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1,TetherRules.class,TetherRules::encode,TetherRules::decode,(rules,ctx)->{
            ctx.get().enqueueWork(()->TetherSettings.accept(rules));
            ctx.get().setPacketHandled(true);
        }, java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(
            0,
            WindSyncPayload.class,
            (msg, buf) -> msg.encode(buf),
            WindSyncPayload::decode,
            WindNetworking::handle
        );
    }

    public static void sendBurst(ServerPlayer player, BalloonBurst burst) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), burst);
    }
    public static void sendConfetti(ServerPlayer player, ConfettiBurst burst) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), burst);
    }

    public static void sendRules(ServerPlayer player,TetherRules rules) {
        CHANNEL.send(PacketDistributor.PLAYER.with(()->player),rules);
    }
    private static void handle(WindSyncPayload payload, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ClientWindState.accept(payload);
                com.macatmovie.livingwind.compat.ImmersiveVehicleWind.sync(payload.flags());
            ClientWindState.setAlekiShipsWindEnabled(payload.alekiShipsWindEnabled());
            ClientWindState.setAlekiShipsWindScale(payload.alekiShipsWindScale());
        });
        context.setPacketHandled(true);
    }

    private static WindSnapshot withLocalWeather(ServerPlayer player, WindSnapshot snapshot) {
        if (net.minecraftforge.fml.ModList.get().isLoaded("simpleclouds")) {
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
        TetherRules.sync(player);
        boolean blocked = WindDimensionBlacklist.contains(player.serverLevel());
        WindSnapshot effective = blocked ? WindDimensionBlacklist.calm(player.serverLevel().getGameTime()) : withLocalWeather(player, snapshot);
        sendToPlayer(player, WindSyncPayload.from(player, effective, blocked, blocked ? "Day Mode: wind disabled" : WindSavedData.get(player.serverLevel()).debugSummary(player.serverLevel())));
    }

    private static void sendToPlayer(ServerPlayer player, WindSyncPayload payload) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }
}
