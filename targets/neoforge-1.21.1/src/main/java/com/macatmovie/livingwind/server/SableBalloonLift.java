package com.macatmovie.livingwind.server;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.balloon.BalloonSettings;
import dev.ryanhcode.sable.api.physics.force.*;
import dev.ryanhcode.sable.api.sublevel.*;
import dev.ryanhcode.sable.neoforge.event.*;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.joml.Vector3d;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/** Physics reads only positions and counts published on load, edits and removal. */
public final class SableBalloonLift {
    private static final ForceGroup GROUP = new ForceGroup(Component.literal("Balloon lift"),
        Component.literal("Buoyancy from tied Living Wind balloons"), 0xffc257, true);
    private final Map<SubLevelPhysicsSystem, ServerLevel> levels = new ConcurrentHashMap<>();
    private final Map<ServerLevel, Map<BlockPos,Integer>> anchors = new ConcurrentHashMap<>();

    public static void start(IEventBus bus) {
        var lift = new SableBalloonLift();
        bus.addListener((RegisterEvent e) -> e.register(ForceGroups.REGISTRY_KEY, LivingWind.id("balloon_lift"), () -> GROUP));
        NeoForge.EVENT_BUS.addListener((ForgeSableSubLevelContainerReadyEvent e) -> {
            SubLevelContainer candidate = e.getContainer();
            if (e.getLevel() instanceof ServerLevel level && candidate instanceof ServerSubLevelContainer container)
                lift.levels.put(container.physicsSystem(), level);
        });
        NeoForge.EVENT_BUS.addListener(lift::step);
        NeoForge.EVENT_BUS.addListener((LevelEvent.Unload e) -> {
            if (e.getLevel() instanceof ServerLevel level) {
                lift.levels.values().removeIf(value -> value == level);
                lift.anchors.remove(level);
            }
        });
        SableWindIntegration.lift = lift::update;
    }

    private void update(ServerLevel level, BlockPos pos, int count) {
        var map = anchors.get(level);
        var container = SubLevelContainer.getContainer(level);
        if (count == 0 || container == null || container.getPlot(new ChunkPos(pos)) == null) {
            if (map != null) map.remove(pos);
            return;
        }
        anchors.computeIfAbsent(level, key -> new ConcurrentHashMap<>()).put(pos.immutable(), count);
    }

    private void step(ForgeSablePrePhysicsTickEvent e) {
        var level = levels.get(e.getPhysicsSystem());
        if (level == null) return;
        var entries = anchors.get(level);
        if (entries == null || entries.isEmpty()) return;
        double perBalloon = BalloonSettings.contraptionLift.get() * e.getTimeStep();
        if (!(perBalloon > 0)) return;
        var container = SubLevelContainer.getContainer(level);
        if (container == null) return;
        for (var entry : entries.entrySet()) {
            BlockPos p = entry.getKey();
            var plot = container.getPlot(new ChunkPos(p));
            if (plot == null) continue;
            ServerSubLevel ship = (ServerSubLevel)plot.getSubLevel();
            if (ship == null || ship.isRemoved()) continue;
            var impulse = new Vector3d(0, perBalloon * entry.getValue(), 0);
            ship.logicalPose().transformNormalInverse(impulse, impulse);
            ship.getOrCreateQueuedForceGroup(GROUP).applyAndRecordPointForce(new Vector3d(p.getX()+.5, p.getY(), p.getZ()+.5), impulse);
        }
    }
}
