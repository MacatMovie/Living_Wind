package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.GameplayShelter;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Collections;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/** Optional server-only Cold Sweat bridge. Uses its registered SimpleTempModifier rather than
 * registering a new modifier type, so Cold Sweat owns serialization, immunity and client sync.
 * No Cold Sweat classes are linked when the mod is absent. */
public final class ColdSweatWindCompat {
    private static final Logger LOG = LoggerFactory.getLogger("LivingWind/ColdSweat");
    private static final String MARKER = "livingwind_wind_chill";
    private static final int INTERVAL = 20;
    private static final int LIFETIME = 80;
    private static final int REFRESH_AGE = 40;
    private static final Set<ServerPlayer> CLEANED_DISABLED = Collections.newSetFromMap(new WeakHashMap<>());
    private static Api api;
    private static boolean failed;
    private static boolean checkedPresence;
    private static boolean installed;

    private ColdSweatWindCompat() {}

    /** Call on the server level's post tick, after the current wind snapshot is ready. */
    public static void serverTick(ServerLevel level) {
        if (failed || level.getGameTime() % INTERVAL != 0 || level.players().isEmpty()) return;
        if (!checkedPresence) {
            installed = ModList.get().isLoaded("cold_sweat");
            checkedPresence = true;
        }
        if (!installed) return;
        boolean enabled = WindConfig.COLD_SWEAT_WIND_ENABLED.get();
        double multiplier = WindConfig.COLD_SWEAT_WIND_MULTIPLIER.get();
        double maximum = WindConfig.COLD_SWEAT_MAX_CHILL_C.get();
        try {
            for (ServerPlayer player : level.players()) {
                // On disabled configs, clean persisted modifiers once per player. No wind
                // sampling or shelter work unless the integration is enabled.
                if (!enabled && CLEANED_DISABLED.contains(player)) continue;
                if (api == null) api = new Api();
                if (enabled) CLEANED_DISABLED.remove(player);
                double chill = 0.0;
                if (enabled && multiplier > 0 && maximum > 0 && player.isAlive()
                        && !player.isCreative() && !player.isSpectator() && !player.isInWater()
                        && !player.isInLava()) {
                    BlockPos pos = player.blockPosition().above();
                    if (level.hasChunkAt(pos)) {
                        double strength = WindApi.getAt(level, pos).strength();
                        chill = coolingCelsius(strength, multiplier, maximum);
                        if (chill > 0 && !GameplayShelter.entityExposed(level, pos)) chill = 0;
                    }
                }
                boolean clear = api.apply(player, chill);
                if (!enabled && clear) CLEANED_DISABLED.add(player);
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            // Fail closed on incompatible Cold Sweat APIs; previously created modifiers
            // have finite lifetimes and will expire without further refreshes.
            failed = true;
            LOG.warn("Cold Sweat wind chill disabled for this session: incompatible API or calculation failure", e);
        }
    }

    /** A modest wind chill: 3 degrees C per strength unit above the calm dead zone.
     * Round to tenths of a degree to avoid sending tiny changes; never exceed the cap. */
    static double coolingCelsius(double strength, double multiplier, double maximum) {
        if (!Double.isFinite(strength) || !Double.isFinite(multiplier) || !Double.isFinite(maximum)
                || multiplier <= 0 || maximum <= 0 || strength <= 0.05) return 0;
        double raw = Math.min(maximum, (strength - 0.05) * 3.0 * multiplier);
        return Math.min(maximum, Math.round(raw * 10.0) / 10.0);
    }

    private static final class Api {
        private static final String BASE = "com.momosoftworks.coldsweat.api.";
        private final Class<?> simple;
        private final Constructor<?> constructor;
        private final Method getModifiers, addModifier, removeModifiers, updateModifiers;
        private final Method getNbt, expires, getAge, setAge, getTemperature, setTemperature;
        private final Object world, add, last;
        private final double mcPerCelsius;
        private final Predicate<Object> owned = this::isOwned;

        Api() throws ReflectiveOperationException {
            Class<?> temperature = Class.forName(BASE + "util.Temperature");
            Class<?> trait = Class.forName(BASE + "util.Temperature$Trait");
            Class<?> units = Class.forName(BASE + "util.Temperature$Units");
            Class<?> modifier = Class.forName(BASE + "temperature.modifier.TempModifier");
            simple = Class.forName(BASE + "temperature.modifier.SimpleTempModifier");
            Class<?> operation = Class.forName(BASE + "temperature.modifier.SimpleTempModifier$Operation");
            Class<?> placement = Class.forName(BASE + "util.placement.Placement");
            world = trait.getField("WORLD").get(null);
            add = operation.getField("ADD").get(null);
            last = placement.getField("LAST").get(null);
            constructor = simple.getConstructor(double.class, operation);
            getModifiers = temperature.getMethod("getModifiers", LivingEntity.class, trait);
            addModifier = temperature.getMethod("addModifier", LivingEntity.class, modifier, trait, placement);
            removeModifiers = temperature.getMethod("removeModifiers", LivingEntity.class, trait, Predicate.class);
            updateModifiers = temperature.getMethod("updateModifiers", LivingEntity.class);
            getNbt = modifier.getMethod("getNBT");
            expires = modifier.getMethod("expires", int.class);
            getAge = modifier.getMethod("getTicksExisted");
            setAge = modifier.getMethod("setTicksExisted", int.class);
            getTemperature = simple.getMethod("getTemperature");
            setTemperature = simple.getMethod("setTemperature", double.class);
            // A temperature difference, not an absolute Celsius temperature.
            mcPerCelsius = (double) temperature.getMethod("convert", double.class, units, units, boolean.class)
                    .invoke(null, 1.0, units.getField("C").get(null), units.getField("MC").get(null), false);
            if (!(mcPerCelsius > 0) || !Double.isFinite(mcPerCelsius)) {
                throw new IllegalStateException("Invalid Cold Sweat Celsius conversion");
            }
        }

        private CompoundTag tag(Object modifier) throws ReflectiveOperationException {
            return (CompoundTag) getNbt.invoke(modifier);
        }

        private boolean isOwned(Object modifier) {
            if (!simple.isInstance(modifier)) return false;
            try {
                return tag(modifier).contains(MARKER);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot identify Living Wind's Cold Sweat modifier", e);
            }
        }

        private List<Object> ownedModifiers(ServerPlayer player) throws ReflectiveOperationException {
            List<?> all = (List<?>) getModifiers.invoke(null, player, world);
            List<Object> result = new ArrayList<>(1);
            for (Object modifier : all) if (isOwned(modifier)) result.add(modifier);
            return result;
        }

        /** True if no owned modifier remains when asked to clear. Never remove other simple modifiers. */
        boolean apply(ServerPlayer player, double chill) throws ReflectiveOperationException {
            List<Object> existing = ownedModifiers(player);
            if (chill <= 0 || existing.size() > 1) {
                if (!existing.isEmpty()) {
                    removeModifiers.invoke(null, player, world, owned);
                    existing = ownedModifiers(player);
                }
                // Respect removal cancellation; don't append a duplicate or refresh it.
                if (chill <= 0 || !existing.isEmpty()) return existing.isEmpty();
            }
            double offset = -chill * mcPerCelsius;
            if (existing.isEmpty()) {
                Object modifier = constructor.newInstance(offset, add);
                tag(modifier).putBoolean(MARKER, true);
                expires.invoke(modifier, LIFETIME);
                // Cold Sweat syncs additions itself. Use LAST without restricting other
                // SimpleTempModifiers (KubeJS, commands and other integrations may use them).
                addModifier.invoke(null, player, modifier, world, last);
            } else {
                Object modifier = existing.get(0);
                double old = (double) getTemperature.invoke(modifier);
                int age = (int) getAge.invoke(modifier);
                if (Math.abs(old - offset) > 1.0e-8 || age >= REFRESH_AGE) {
                    if (Math.abs(old - offset) > 1.0e-8) setTemperature.invoke(modifier, offset);
                    // Refresh only on a material change or before expiration, and sync
                    // the renewed lifetime using Cold Sweat's own packet API.
                    expires.invoke(modifier, LIFETIME);
                    setAge.invoke(modifier, 0);
                    updateModifiers.invoke(null, player);
                }
            }
            return false;
        }
    }
}
