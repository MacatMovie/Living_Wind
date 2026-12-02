package com.macatmovie.livingwind.wind;

import com.macatmovie.livingwind.config.WindConfig;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;

/** Cached general entity filter, used by server-side wind and per-player sync.
 * Config is combined into a hash set only when the config lists change, rather than
 * scanning user entries or allocating collections for every entity tick.
 */
public final class EntityWindFilter {
    private static volatile List<? extends String> lastAdded;
    private static volatile List<? extends String> lastExceptions;
    private static volatile List<? extends String> lastMultipliers;
    private record Rules(Set<String> excluded, Map<String, Double> multipliers) {}
    private static volatile Rules rules = new Rules(Set.copyOf(BuiltinEntityBlacklist.IDS), Map.of());

    private EntityWindFilter() {}

    public static double multiplier(Entity entity) {
        return entity == null ? 1.0 : multiplier(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
    }

    public static double multiplier(String id) {
        List<? extends String> added = WindConfig.ENTITY_WIND_BLACKLIST.get();
        List<? extends String> exceptions = WindConfig.ENTITY_WIND_BLACKLIST_EXCEPTIONS.get();
        List<? extends String> multipliers = WindConfig.ENTITY_WIND_MULTIPLIERS.get();
        if (added != lastAdded || exceptions != lastExceptions || multipliers != lastMultipliers)
            refresh(added, exceptions, multipliers);
        Rules current = rules;
        return current.excluded().contains(id) ? 0.0 : current.multipliers().getOrDefault(id, 1.0);
    }

    /** Explicitly invalidated on GUI save, and lazily after external TOML reload. */
    public static synchronized void refresh() {
        refresh(WindConfig.ENTITY_WIND_BLACKLIST.get(),
            WindConfig.ENTITY_WIND_BLACKLIST_EXCEPTIONS.get(), WindConfig.ENTITY_WIND_MULTIPLIERS.get());
    }

    private static synchronized void refresh(List<? extends String> added, List<? extends String> exceptions, List<? extends String> multipliers) {
        Set<String> updated = new HashSet<>(BuiltinEntityBlacklist.IDS);
        for (String id : exceptions) if (id != null) updated.remove(id.trim().toLowerCase(Locale.ROOT));
        for (String id : added) if (id != null) updated.add(id.trim().toLowerCase(Locale.ROOT));
        Map<String, Double> values = new HashMap<>();
        for (String entry : multipliers) {
            if (entry == null) continue;
            int eq = entry.lastIndexOf('=');
            if (eq <= 0) continue;
            try {
                double value = Double.parseDouble(entry.substring(eq + 1).trim());
                if (Double.isFinite(value) && value >= 0.0 && value <= 10.0)
                    values.put(entry.substring(0, eq).trim().toLowerCase(Locale.ROOT), value);
            } catch (NumberFormatException ignored) {}
        }
        rules = new Rules(Set.copyOf(updated), Map.copyOf(values));
        lastMultipliers = multipliers;
        lastAdded = added;
        lastExceptions = exceptions;
    }
}
