package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.DailyWindProfile;
import com.macatmovie.livingwind.wind.WindDimensionSettings;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;

/** Client dispatcher only. Never uses the server command source, permissions or network. */
public final class ClientWindCommands {
    private ClientWindCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(ClientCommandManager.literal("livingwind")
            .then(ClientCommandManager.literal("status").executes(c -> run((level, sim) -> {
                var wind = sim.currentSnapshot();
                return message(String.format(Locale.ROOT,
                    "Local wind %.2f @ %.1f° | Exposure-adjusted %.2f\nTurbulence %.2f | gust %+.2f | windy %s\n%s\n%s",
                    wind.strength(), wind.directionDegrees(), ClientWindState.localStrength(),
                    wind.turbulence(), wind.gustStrength(), wind.windyPeriod(), sim.debugSummary(level), sim.debugFactors(level)));
            }, true)))
            .then(ClientCommandManager.literal("strength")
                .then(ClientCommandManager.argument("value", FloatArgumentType.floatArg(0f, 2.5f))
                    .executes(c -> strength(FloatArgumentType.getFloat(c, "value"), 30))
                    .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(1, 1200))
                        .executes(c -> strength(FloatArgumentType.getFloat(c, "value"), IntegerArgumentType.getInteger(c, "seconds"))))))
            .then(ClientCommandManager.literal("direction")
                .then(ClientCommandManager.argument("degrees", FloatArgumentType.floatArg(0f, 360f))
                    .executes(c -> direction(FloatArgumentType.getFloat(c, "degrees"), 30))
                    .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(1, 1200))
                        .executes(c -> direction(FloatArgumentType.getFloat(c, "degrees"), IntegerArgumentType.getInteger(c, "seconds"))))))
            .then(ClientCommandManager.literal("gust")
                .executes(c -> gust(0.45f, 7))
                .then(ClientCommandManager.argument("strength", FloatArgumentType.floatArg(0f, 2f))
                    .executes(c -> gust(FloatArgumentType.getFloat(c, "strength"), 7))
                    .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(1, 120))
                        .executes(c -> gust(FloatArgumentType.getFloat(c, "strength"), IntegerArgumentType.getInteger(c, "seconds"))))))
            .then(ClientCommandManager.literal("windyperiod")
                .then(ClientCommandManager.literal("start").executes(c -> windy(0.38f, 180))
                    .then(ClientCommandManager.argument("boost", FloatArgumentType.floatArg(0f, 2f))
                        .executes(c -> windy(FloatArgumentType.getFloat(c, "boost"), 180))
                        .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(5, 1200))
                            .executes(c -> windy(FloatArgumentType.getFloat(c, "boost"), IntegerArgumentType.getInteger(c, "seconds"))))))
                .then(ClientCommandManager.literal("stop").executes(c -> run((level, sim) -> {
                    sim.commandStopWindyPeriod();
                    return message("Stopped the current local windy period for today.");
                }, false))))
            .then(ClientCommandManager.literal("day_mode")
                .then(ClientCommandManager.literal("calm").executes(c -> profile(DailyWindProfile.CALM)))
                .then(ClientCommandManager.literal("ordinary").executes(c -> profile(DailyWindProfile.ORDINARY)))
                .then(ClientCommandManager.literal("breezy").executes(c -> profile(DailyWindProfile.BREEZY)))
                .then(ClientCommandManager.literal("reset").executes(c -> profile(null))))
            .then(ClientCommandManager.literal("natural").executes(c -> run((level, sim) -> {
                sim.commandReturnToNatural();
                return message("Returned to natural local wind. Strength blends back smoothly.");
            }, true)))
        ));
    }

    @FunctionalInterface
    private interface Action { int apply(ClientLevel level, LocalWindSimulation simulation); }

    private static int run(Action action, boolean allowDisabled) {
        ClientLevel level = Minecraft.getInstance().level;
        LocalWindSimulation sim = ClientWindEvents.activeSimulation(level);
        if (sim == null) return failure("Local wind is not initialized. Join a world and try again.");
        if (!allowDisabled && WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.DISABLED)
            return failure("Wind is disabled in this dimension.");
        int result = action.apply(level, sim);
        if (result != 0) ClientWindEvents.invalidateDebugSummary();
        return result;
    }

    private static int strength(float value, int seconds) {
        return run((level, sim) -> {
            sim.commandPushStrength(value, seconds);
            return message(String.format(Locale.ROOT, "Global strength locked to %.2f for %ds (local ticks).", value, seconds));
        }, false);
    }
    private static int direction(float degrees, int seconds) {
        return run((level, sim) -> {
            sim.commandPushDirection(degrees, seconds);
            return message(String.format(Locale.ROOT, "Global direction locked to %.1f° for %ds (local ticks).", degrees % 360f, seconds));
        }, false);
    }
    private static int gust(float amount, int seconds) {
        return run((level, sim) -> {
            sim.commandStartGust(amount, seconds * 20);
            return message(String.format(Locale.ROOT, "Started local gust +%.2f for %ds. A strength lock takes precedence.", amount, seconds));
        }, false);
    }
    private static int windy(float boost, int seconds) {
        return run((level, sim) -> {
            sim.commandStartWindyPeriod(boost, seconds * 20);
            return message(String.format(Locale.ROOT, "Started local windy period +%.2f for %ds. A strength lock takes precedence.", boost, seconds));
        }, false);
    }
    private static int profile(DailyWindProfile profile) {
        return run((level, sim) -> {
            if (profile == DailyWindProfile.BREEZY && !WindConfig.BREEZY_DAYS_ENABLED.get())
                return failure("Breezy Days are disabled in your local configuration.");
            boolean changed = profile == null ? sim.commandRegenerateDailyProfile(level) : sim.commandDailyProfile(level, profile);
            if (!changed) return failure("Wind is disabled in this dimension.");
            return message("Local day mode: " + sim.commandCurrentDailyProfile().name()
                + (profile == null ? " (regenerated)." : " (manual until the next Minecraft day)."));
        }, false);
    }
    private static int message(String text) {
        Minecraft.getInstance().gui.getChat().addMessage(Component.literal("[Living Wind Client] " + text));
        return 1;
    }
    private static int failure(String text) {
        message(text);
        return 0;
    }
}
