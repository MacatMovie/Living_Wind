package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.LivingWind;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class TetherSettings {
    public static final TagKey<Block> POSTS = TagKey.create(Registries.BLOCK, LivingWind.id("flag_posts"));
    public static final TagKey<Block> ANCHORS = TagKey.create(Registries.BLOCK, LivingWind.id("balloon_anchors"));
    private static volatile TetherRules received;

    public static void accept(TetherRules rules) { received = rules; }
    public static double scale(boolean client) {
        TetherRules rules = client ? received : null;
        return .65 * (rules == null ? com.macatmovie.livingwind.config.WindConfig.BALLOON_SPACING.get() : rules.spacing());
    }
    public static boolean canTie(BlockState state, boolean client) {
        TetherRules rules = client ? received : null;
        var extra = rules == null ? com.macatmovie.livingwind.config.WindConfig.EXTRA_ANCHORS.get() : rules.anchors();
        return state.is(ANCHORS) || extra.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
    }
    private TetherSettings() {}
}
