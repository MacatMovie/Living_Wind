package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Optional client shelter rules. Only the shelter survey thread queries block states. */
public final class ShelterBlockOverrides {
    public enum Mode { BLOCKING, PERMEABLE }
    private static List<String> entries = List.of();
    private static Map<?, ?> serverEntries = Map.of();
    private static Map<ResourceLocation, Mode> overrides = Map.of();
    private ShelterBlockOverrides() {}

    public static boolean validEntry(Object candidate) {
        if (!(candidate instanceof String s)) return false;
        int eq = s.lastIndexOf('=');
        if (eq <= 0 || eq == s.length() - 1 || ResourceLocation.tryParse(s.substring(0, eq).trim()) == null) return false;
        try { Mode.valueOf(s.substring(eq + 1).trim().toUpperCase(Locale.ROOT)); return true; }
        catch (IllegalArgumentException ex) { return false; }
    }

    /** Returns true when shelter caches need to be invalidated. */
    public static boolean refresh() {
        List<? extends String> configured = ClientWindConfig.SHELTER_BLOCK_OVERRIDES.get();
        var server = com.macatmovie.livingwind.wind.ShelterRules.clientRules();
        if (entries.equals(configured) && serverEntries == server) return false;
        Map<ResourceLocation, Mode> parsed = new HashMap<>();
        for (String raw : configured) {
            if (!validEntry(raw)) continue;
            int eq = raw.lastIndexOf('=');
            parsed.put(ResourceLocation.tryParse(raw.substring(0, eq).trim()),
                Mode.valueOf(raw.substring(eq + 1).trim().toUpperCase(Locale.ROOT)));
        }
        server.forEach((id, rule) -> parsed.put(id, Mode.valueOf(rule.name())));
        serverEntries = server;
        entries = List.copyOf(configured);
        overrides = Map.copyOf(parsed);
        return true;
    }

    public static boolean hasOverrides() { return !overrides.isEmpty(); }

    private static Mode mode(BlockState state) {
        return overrides.isEmpty() ? null : overrides.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    public static boolean blocksWind(BlockGetter level, BlockPos pos, BlockState state, boolean roof) {
        Mode explicit = mode(state);
        if (explicit != null) return explicit == Mode.BLOCKING;
        if (state.is(BlockTags.LEAVES)) return false;
        if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN)) return false;
        return !state.getCollisionShape(level, pos).isEmpty() || (roof && state.canOcclude());
    }
}
