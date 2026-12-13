package com.macatmovie.livingwind.server;

import com.macatmovie.livingwind.api.WindApi;

import com.macatmovie.livingwind.network.WindNetworking;
import com.macatmovie.livingwind.wind.WindSnapshot;
import com.macatmovie.livingwind.wind.DailyWindProfile;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import com.mojang.brigadier.CommandDispatcher;

/**
 * Operator/debug commands. They push the wind simulation rather than permanently freezing it, so
 * normal random movement resumes automatically after the requested test input.
 */
public final class ServerWindCommands {
    private ServerWindCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("livingwind")
                .executes(context -> status(context.getSource()))
                .then(Commands.literal("reload")
                    .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .executes(context -> reloadConfig(context.getSource())))
                .then(Commands.literal("status")
                    .executes(context -> status(context.getSource())))
                .then(Commands.literal("day_mode")
                    .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("calm").executes(context -> dailyProfile(context.getSource(), DailyWindProfile.CALM)))
                    .then(Commands.literal("ordinary").executes(context -> dailyProfile(context.getSource(), DailyWindProfile.ORDINARY)))
                    .then(Commands.literal("breezy").executes(context -> dailyProfile(context.getSource(), DailyWindProfile.BREEZY)))
                    .then(Commands.literal("reset").executes(context -> dailyProfile(context.getSource(), null))))
                .then(Commands.literal("strength")
                    .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .then(Commands.argument("value", FloatArgument.floatArg(0.0f, 2.5f))
                        .executes(context -> strength(
                            context.getSource(),
                            FloatArgument.getFloat(context, "value")
                        ))))
                .then(Commands.literal("direction")
                    .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .then(Commands.argument("degrees", FloatArgument.floatArg(0.0f, 360.0f))
                        .executes(context -> direction(
                            context.getSource(),
                            FloatArgument.getFloat(context, "degrees")
                        ))))
                .then(Commands.literal("gust")
                    .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .executes(context -> gust(context.getSource(), 0.45f, 7))
                    .then(Commands.argument("strength", FloatArgument.floatArg(0.0f, 2.0f))
                        .executes(context -> gust(
                            context.getSource(),
                            FloatArgument.getFloat(context, "strength"),
                            7
                        ))
                        .then(Commands.argument("seconds", IntegerArgument.integer(1, 120))
                            .executes(context -> gust(
                                context.getSource(),
                                FloatArgument.getFloat(context, "strength"),
                                IntegerArgument.getInteger(context, "seconds")
                            )))))
                .then(Commands.literal("windyperiod")
                    .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("start")
                        .executes(context -> windyPeriod(context.getSource(), 0.38f, 180))
                        .then(Commands.argument("boost", FloatArgument.floatArg(0.0f, 2.0f))
                            .executes(context -> windyPeriod(
                                context.getSource(),
                                FloatArgument.getFloat(context, "boost"),
                                180
                            ))
                            .then(Commands.argument("seconds", IntegerArgument.integer(5, 1200))
                                .executes(context -> windyPeriod(
                                    context.getSource(),
                                    FloatArgument.getFloat(context, "boost"),
                                    IntegerArgument.getInteger(context, "seconds")
                                )))))
                    .then(Commands.literal("stop")
                        .executes(context -> stopWindyPeriod(context.getSource()))))
                .then(Commands.literal("natural")
                    .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                    .executes(context -> natural(context.getSource())))
        );
    }

    private static int reloadConfig(CommandSourceStack source) {
        try {
            CommonConfigReload.reload();
        } catch (Exception problem) {
            source.sendFailure(Component.literal("Living Wind config reload failed: " +
                (problem.getMessage() == null ? problem.getClass().getSimpleName() : problem.getMessage())));
            return 0;
        }
        com.macatmovie.livingwind.wind.EntityWindFilter.refresh();
        com.macatmovie.livingwind.wind.ProjectileWindBlacklist.refresh();
        ServerWindEvents.requestConfigSync(source.getServer());
        source.sendSuccess(() -> Component.literal("Living Wind common config reloaded. Updated wind and synced settings will be sent on the next level tick. Client-local settings are unchanged."), false);
        return 1;
    }

    private static int dailyProfile(CommandSourceStack source, DailyWindProfile profile) {
        if (profile == DailyWindProfile.BREEZY && !com.macatmovie.livingwind.config.WindConfig.BREEZY_DAYS_ENABLED.get()) {
            source.sendFailure(Component.literal("Breezy Days are disabled in Living Wind configuration."));
            return 0;
        }
        ServerLevel level = source.getLevel();
        WindSavedData data = WindSavedData.get(level);
        boolean changed = profile == null ? data.commandRegenerateDailyProfile(level) : data.commandDailyProfile(level, profile);
        if (!changed) {
            source.sendFailure(Component.literal("Living Wind is disabled in this dimension."));
            return 0;
        }
        refreshAndSync(level, data);
        source.sendSuccess(() -> Component.literal("Living Wind Day Mode: " + data.commandCurrentDailyProfile().name()
            + (profile == null ? " (natural day mode regenerated)." : " (manual, until the next Minecraft day).")), false);
        return 1;
    }

    private static int strength(CommandSourceStack source, float value) {
        ServerLevel level = source.getLevel();
        WindSavedData data = WindSavedData.get(level);
        data.commandPushStrength(value, level.getGameTime());
        refreshAndSync(level, data);
        source.sendSuccess(() -> Component.literal(String.format(
            Locale.ROOT,
            "Living Wind strength forced to %.2f for 30 seconds. Gusts, windy periods and weather cannot override it.",
            value
        )), false);
        return 1;
    }

    private static int direction(CommandSourceStack source, float degrees) {
        ServerLevel level = source.getLevel();
        WindSavedData data = WindSavedData.get(level);
        data.commandPushDirection(degrees, level.getGameTime());
        refreshAndSync(level, data);
        source.sendSuccess(() -> Component.literal(String.format(
            Locale.ROOT,
            "Living Wind direction pushed to %.1f degrees. Natural direction changes resume in ~30s.",
            degrees
        )), false);
        return 1;
    }

    private static int gust(CommandSourceStack source, float strength, int seconds) {
        ServerLevel level = source.getLevel();
        WindSavedData data = WindSavedData.get(level);
        data.commandStartGust(strength, seconds * 20, level.getGameTime());
        refreshAndSync(level, data);
        source.sendSuccess(() -> Component.literal(String.format(
            Locale.ROOT,
            "Started Living Wind gust: +%.2f for %ds.", strength, seconds
        )), false);
        return 1;
    }

    private static int windyPeriod(CommandSourceStack source, float boost, int seconds) {
        ServerLevel level = source.getLevel();
        WindSavedData data = WindSavedData.get(level);
        data.commandStartWindyPeriod(boost, seconds * 20, level.getGameTime());
        refreshAndSync(level, data);
        source.sendSuccess(() -> Component.literal(String.format(
            Locale.ROOT,
            "Started Living Wind windy period: +%.2f for %ds. Normal variation, weather and gusts continue.",
            boost, seconds
        )), false);
        return 1;
    }

    private static int stopWindyPeriod(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        WindSavedData data = WindSavedData.get(level);
        data.commandStopWindyPeriod();
        refreshAndSync(level, data);
        source.sendSuccess(() -> Component.literal("Stopped the current Living Wind windy period for this day."), false);
        return 1;
    }

    private static int natural(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        WindSavedData data = WindSavedData.get(level);
        data.commandReturnToNatural(level.getGameTime());
        refreshAndSync(level, data);
        source.sendSuccess(() -> Component.literal("Living Wind returned to natural simulation and requested a fresh random target."), false);
        return 1;
    }

    private static int status(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        WindSavedData data = WindSavedData.get(level);
        WindSnapshot snapshot = WindApi.get(level);
        source.sendSuccess(() -> Component.literal(String.format(Locale.ROOT,
            "Living Wind | server wind %.2f @ %.1f°\nTurbulence %.2f | gust %+.2f | windy %s | front %s\n%s\n%s",
            snapshot.strength(), snapshot.directionDegrees(), snapshot.turbulence(), snapshot.gustStrength(),
            snapshot.windyPeriod(), snapshot.stormFront(), data.debugSummary(level, false), data.debugFactors(level))), false);
        return 1;
    }

    /** One immediate simulation refresh makes test commands visible without waiting for the next 2s sync. */
    private static void refreshAndSync(ServerLevel level, WindSavedData data) {
        data.tick(level);
        WindNetworking.sendToLevel(level, WindApi.get(level));
    }
}
