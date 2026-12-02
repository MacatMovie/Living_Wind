package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector4f;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Optional Interactive Foliage 2.2.1 GPU wind bridge. This does not alter SWAY's
 * entity/plant interactions, add particles, or use an IF dependency at compile time.
 *
 * Shader-uniform / provider approach informed by AeroWeather's MIT-licensed
 * Interactive Foliage compatibility (PostMalloy). See THIRD_PARTY_NOTICES.md.
 */
public final class InteractiveFoliageWindCompat {
    private static final Identifier SWAY_INCLUDE = Identifier.fromNamespaceAndPath(
            "mc2_interactivefoliage", "shaders/include/sway.glsl");
    private static volatile boolean shaderPatchApplied;
    private static volatile boolean warnedPatchFailed;
    private static boolean initialized;
    private static boolean weatherEnabled;
    private static long lastFrameNanos;
    private static float strength;
    private static float direction;

    private InteractiveFoliageWindCompat() {}

    public static String patchSway(String original) {
        if (original == null) return null;
        String patched = InteractiveFoliageShaderPatch.patch(original);
        if (patched != null) {
            if (!shaderPatchApplied) {
                shaderPatchApplied = true;
                LoggerFactory.getLogger("Living Wind / Interactive Foliage")
                        .info("Directional foliage sway shader patch applied.");
            }
            return patched;
        }
        if (!warnedPatchFailed) {
            warnedPatchFailed = true;
            LoggerFactory.getLogger("Living Wind / Interactive Foliage")
                    .warn("Unknown Interactive Foliage sway shader revision; leaving native shader intact.");
        }
        return original;
    }

    public static Identifier swayIncludeId() { return SWAY_INCLUDE; }

    public static boolean isSwayInclude(Identifier id) {
        return SWAY_INCLUDE.equals(id);
    }

    public static Resource wrapSwayResource(Resource resource) {
        return new Resource(resource.source(), () -> {
            try (InputStream in = resource.open()) {
                String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                return new ByteArrayInputStream(patchSway(text).getBytes(StandardCharsets.UTF_8));
            }
        });
    }

    /** Kept for the unregistered legacy 1.20/1.21 provider hooks in this port. */
    public static ResourceProvider wrapLegacyProvider(ResourceProvider original) {
        return original;
    }

    private static boolean enabled() {
        return ClientWindConfig.INTERACTIVE_FOLIAGE_WIND_COMPAT.get()
                && ClientWindState.hasServerState()
                && Minecraft.getInstance().level != null;
    }

    /**
     * Applies while the IF compatibility option is enabled. IF bakes exposure
     * into foliage meshes, possibly before server wind has been received, so
     * this uses the configured preference rather than the live sync state.
     * Returning zero prevents atmospheric wind
     * on seagrass, kelp and waterlogged vegetation, while leaving their native
     * calm sway, pushing and rendering untouched.
     */
    public static boolean excludeSubmergedFoliage(BlockState state) {
        return state != null && ClientWindConfig.INTERACTIVE_FOLIAGE_WIND_COMPAT.get()
                && state.getFluidState().is(FluidTags.WATER);
    }

    public static Vector4f adjustWeather(Vector4f original) {
        if (!enabled()) {
            initialized = false;
            weatherEnabled = false;
            return original;
        }
        // Respect IF's own Weather Wind toggle. A zero reach also means there is
        // no GPU wind field to modify; don't force its animation on.
        weatherEnabled = original.z > 0.0f;
        if (!weatherEnabled) return original;
        updateSmoothedWind();
        float lean = Math.min(1.0f, Math.max(0.0f, strength));
        float storm = Math.min(1.0f, Math.max(0.0f, strength - 1.0f));
        float fourth = !shaderPatchApplied || original.w != 4.0f || !Float.isFinite(direction) ? original.w
                : InteractiveFoliageShaderPatch.encodeAngle(
                        WindMath.windX(1.0f, direction), WindMath.windZ(1.0f, direction));
        return new Vector4f(lean, storm, original.z, fourth);
    }

    public static float adjustCalmSway(float original) {
        if (!enabled() || !weatherEnabled) return original;
        // Calm means calm: no perpetual idle bending at Living Wind strength zero.
        return original * Math.min(1.0f, Math.max(0.0f, strength));
    }

    public static float shelterRainLevel(float original) {
        // IF's native weather-wind shelter assumes a fixed westward wind. With
        // our variable direction it would shelter the wrong side of a wall.
        return enabled() && shaderPatchApplied && !warnedPatchFailed ? 0.0f : original;
    }

    /** Render-thread time-based easing avoids 20 FPS steps on a 60+ FPS GPU shader. */
    private static void updateSmoothedWind() {
        long now = System.nanoTime();
        float targetStrength = Math.max(0.0f, ClientWindState.strength());
        float targetDirection = ClientWindState.directionDegrees();
        if (!initialized || !Float.isFinite(strength) || !Float.isFinite(direction)) {
            strength = targetStrength;
            direction = targetDirection;
            initialized = true;
            lastFrameNanos = now;
            return;
        }
        float dt = Math.min(0.1f, Math.max(0.0f, (now - lastFrameNanos) * 1.0e-9f));
        lastFrameNanos = now;
        if (Minecraft.getInstance().isPaused()) return;
        float rate = 1.0f - (float)Math.exp(-6.0f * dt);
        strength += (targetStrength - strength) * rate;
        float delta = WindMath.shortestDeltaDegrees(direction, targetDirection) * rate;
        float maxStep = 180.0f * dt; // smooth even during a forced 180-degree reversal
        direction = WindMath.normalizeDegrees(direction + Math.max(-maxStep, Math.min(maxStep, delta)));
    }
}
