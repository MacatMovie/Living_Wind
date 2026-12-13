package com.macatmovie.livingwind.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public record BalloonFrame(Vec3 tie, Quaternionf worldToLocal) {
    interface Resolver { BalloonFrame at(Level level, BlockPos pos, float partial); }
    static Resolver client, server;

    public static BalloonFrame at(Level level, BlockPos pos, float partial) {
        Resolver resolver = level.isClientSide ? client : server;
        return resolver == null ? null : resolver.at(level, pos, partial);
    }
    public static Vec3 worldTie(Level level, BlockPos pos) {
        var frame = at(level, pos, 1);
        return frame == null ? Vec3.atBottomCenterOf(pos) : frame.tie();
    }
}
