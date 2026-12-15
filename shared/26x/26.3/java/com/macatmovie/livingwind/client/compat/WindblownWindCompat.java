package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slf4j.LoggerFactory;

import java.nio.ByteBuffer;

/**
 * Bridge to Windblown's per-frame GPU uniforms. No plant/block/chunk scans.
 * Changes FRAME[1], [8], [9] for atmospheric foliage and uses the unused
 * camera.w float in FRAME[7] to preserve the original water direction.
 * Windblown retains its native time, procedural gusts, sky attenuation, models,
 * plant categories and rustling sounds.
 */
public final class WindblownWindCompat {
    private static volatile boolean aquaticShaderSeparated;
    private static boolean warnedShader;
    private WindblownWindCompat() {}

    // Native wave height already includes Windblown's settings. Apply only the
    // relative Living Wind response, keeping the native zero (waves disabled).
    private static volatile boolean surfacePatched;
    private static boolean warnedSurface;
    private static Object waveDimension;
    private static float lastTime;
    private static double phaseSeconds, response;

    private static double curve(double s, double calm, double light, double mild,
                                double normal, double strong, double extreme) {
        if (s < .25) return calm + (light - calm) * (4 * s);
        if (s < .5) return light + (mild - light) * (4 * s - 1);
        if (s < 1) return mild + (normal - mild) * (2 * s - 1);
        if (s < 1.5) return normal + (strong - normal) * (2 * s - 2);
        return strong + (extreme - strong) * (2 * s - 3);
    }

    private static void updateSurface(float[] frame, ByteBuffer buffer, Object dimension, float wind) {
        // Only use the verified unused fourth component of WindblownMore.
        if (!surfacePatched || frame.length < 16 || buffer.limit() < 64 || frame[15] != 0f
                || !(frame[14] > 0) || !ClientWindConfig.WINDBLOWN_WATER_WAVES.get()) {
            waveDimension = null;
            return;
        }
        float now = frame[0];
        if (!Float.isFinite(now) || !Float.isFinite(wind)) return;
        double dt = (double)now - lastTime;
        if (dt < -1800) dt += 3600;
        double target = Math.max(0, Math.min(2, wind));
        if (waveDimension != dimension || dt < 0 || dt > 5) {
            waveDimension = dimension;
            phaseSeconds = now;
            response = target;
        } else {
            // Integrate speed rather than rescaling absolute time when gusts change.
            response += (target - response) * (1 - Math.exp(-dt * 2));
            phaseSeconds += dt * curve(response, .70, .80, .90, 1, 1.05, 1.10);
            if (phaseSeconds >= 3600) phaseSeconds -= 3600;
        }
        lastTime = now;
        frame[14] *= (float)curve(response, .03, .20, .45, .80, 1.05, 1.25);
        frame[15] = -1f - (float)phaseSeconds;
        buffer.putFloat(56, frame[14]);
        buffer.putFloat(60, frame[15]);
    }

    private static String patchSurface(String source) {
        // Restrict edits to the water function. Unrecognized layouts keep the plant bridge.
        surfacePatched = false;
        int start = source.indexOf("vec3 windblown_water(vec2 p, float w) {");
        if (start < 0) return source;
        int end = source.indexOf("\n}", start);
        if (end < 0) return source;
        String water = source.substring(start, end);
        String time = "float t = WindblownInfo.x;";
        String direction = "vec2 dir = WindblownWind.xy;";
        int axes = water.indexOf("vec4 ax =");
        int total = water.indexOf("float total =");
        if (axes < 0 || total <= axes || !water.contains("WindblownMore.z * w")
                || source.contains("WindblownMore.w") || !water.contains(time)
                || !water.contains(direction) || !water.contains("vec4 ap = q.x * ax")
                || !water.contains("vec4 bp = q.x * bx") || !water.contains("dot(ac, ax)")
                || !water.contains("dot(bc, bz)") || !water.contains("0.0017453293")) {
            if (!warnedSurface) {
                warnedSurface = true;
                LoggerFactory.getLogger("Living Wind / Windblown").warn("Unrecognized wave layout. Keeping Windblown surface motion.");
            }
            return source;
        }
        // Keep the stock axes and weights in the disabled branch. Integer harmonics
        // repeat over Windblown's 1024-block origin shifts. No rotated world coordinates.
        String stock = water.substring(axes, total);
        for (String id : new String[]{"ax","az","bx","bz","aa","ba"}) {
            if (!stock.contains("vec4 " + id + " =")) return source;
            stock = stock.replace("vec4 " + id + " =", id + " =");
        }
        String weights = """
            vec4 ax, az, bx, bz, aa, ba;
            if (lwSurface) {
                ax = vec4(104.0, 0.0, -117.0, 0.0);
                az = vec4(0.0, 129.0, 0.0, -111.0);
                bx = vec4(103.0, -119.0, -128.0, 111.0);
                bz = vec4(103.0, 119.0, -128.0, -111.0);
                vec4 lwCardinal = vec4(dir.x, dir.y, -dir.x, -dir.y);
                vec4 lwDiagonal = (lwCardinal + lwCardinal.yzwx) * 0.70710678;
                aa = 1.0 + 0.78 * lwCardinal;
                ba = 0.8 * (1.0 + 0.78 * lwDiagonal);
            } else {
            """ + stock + "\n}\n";
        water = (water.substring(0, axes) + weights + water.substring(total))
                .replace(time, "bool lwSurface = WindblownMore.w <= -1.0 && WindblownCamera.w > 8.0;\n"
                        + "float t = lwSurface ? -WindblownMore.w - 1.0 : WindblownInfo.x;")
                .replace("axis.x)), t));", "axis.x)), WindblownInfo.x));")
                .replace(direction, direction + "\nif (!lwSurface && WindblownCamera.w > 8.0) {\n"
                        + "float lwNative = WindblownCamera.w - 16.0; dir = vec2(cos(lwNative), sin(lwNative));\n}");
        surfacePatched = true;
        return source.substring(0, start) + water + source.substring(end);
    }


    public static void adjustFrame(float[] frame, ByteBuffer buffer, Vec3 camera) {
        if (!aquaticShaderSeparated || frame == null || frame.length < 12 || buffer == null
                || camera == null || frame[2] != 4321.5f
                || !ClientWindState.hasServerState()
                || !ClientWindConfig.WINDBLOWN_WIND_COMPAT.get()) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        float strength = ClientWindState.strengthAt(camera.x, camera.y, camera.z);
        strength *= ClientWindConfig.WINDBLOWN_WIND_MULTIPLIER.get().floatValue();
        float surfaceStrength = strength;
        strength *= frame[3];
        if (!Float.isFinite(strength)) return;
        strength = Math.max(0f, Math.min(3.5f, strength));
        // Preserve Windblown's original pre-override direction for its water shader.
        // Camera.w was zero/unused in both tested Windblown versions. Encode the
        // native direction as an angle plus a sentinel offset (0 means unmodified).
        float originalWaterAngle = (float)Math.atan2(frame[9], frame[8]);
        float waterMarker = 16.0f + originalWaterAngle;
        float angle = ClientWindState.directionDegrees();
        float x = WindMath.windX(1f, angle);
        float z = WindMath.windZ(1f, angle);
        // The first 3 uniforms are part of WindblownInfo; values at 8/9 are WindblownWind.xy.
        // Keep Windblown's shadow/cave sky factor and its own wave/gust GPU calculations.
        frame[1] = strength;
        frame[7] = waterMarker;
        frame[8] = x;
        frame[9] = z;
        buffer.putFloat(4, strength);
        buffer.putFloat(28, waterMarker);
        buffer.putFloat(32, x);
        buffer.putFloat(36, z);
        updateSurface(frame, buffer, level.dimension(), surfaceStrength);
    }

    /**
     * Restore Windblown's original independent water current for its shader's water
     * category. This must succeed before we ever change the common GPU wind vector.
     * Both supplied Windblown JARs use exactly this shader layout.
     */
    public static String patchAquaticShader(String source) {
        if (source == null) return null;
        if (source.contains("windblownWaterDir")) {
            aquaticShaderSeparated = true;
            return source;
        }
        String begin = "if (kind > 2.5) {";
        String line = "vec2 xz = (dir * sway.x + side * sway.y)";
        if (!source.contains(begin) || !source.contains(line)
                || !source.contains("vec2 dir = WindblownWind.xy;")) {
            aquaticShaderSeparated = false;
            if (!warnedShader) {
                warnedShader = true;
                LoggerFactory.getLogger("Living Wind / Windblown").warn(
                        "Unknown Windblown water shader; disabled Living Wind foliage override to keep aquatic plants unaffected.");
            }
            return source;
        }
        // Camera.w is unused in Windblown 1.0.4/1.0.5, and is normally zero.
        // When LW integration is active we encode the original Windblown angle
        // there (+16 keeps the full atan2 range above the marker threshold). This preserves the
        // aquatic movement exactly, including its original long-running wind cycle.
        String waterVector = "vec2 windblownWaterDir = dir;\n"
                + "        vec2 windblownWaterSide = side;\n"
                + "        if (WindblownCamera.w > 8.0) {\n"
                + "            float windblownWaterAngle = WindblownCamera.w - 16.0;\n"
                + "            windblownWaterDir = vec2(cos(windblownWaterAngle), sin(windblownWaterAngle));\n"
                + "            windblownWaterSide = vec2(-windblownWaterDir.y, windblownWaterDir.x);\n"
                + "        }\n";
        String patched = source.replace(begin, begin + "\n        " + waterVector);
        patched = patched.replace(line,
                "vec2 xz = (windblownWaterDir * sway.x + windblownWaterSide * sway.y)");
        aquaticShaderSeparated = true;
        return patchSurface(patched);
    }
}
