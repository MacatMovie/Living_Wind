package com.macatmovie.livingwind.client.shader;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Restricted MCWIND foliage adapter for Euphoria's existing DoWave_MCWIND path.
 * Implements the documented grass/leaf function signatures with Living Wind's
 * scalar uniforms. Does not publish the MCWIND provider define or advertise
 * terrain/occupancy/weather channels we do not supply.
 */
public final class EuphoriaMcwindPatch {
    private static final String MARKER = "shaders/mcwind/mcwind.glsl";
    private static final String REQUEST = "LW_EP_MCWIND_REQUEST";
    private static final String AVAILABLE = "LW_EP_MCWIND_AVAILABLE";
    private static final String GUARD = "#if defined MCWIND_INTERNAL && (defined GBUFFERS_TERRAIN || defined SHADOW || defined GBUFFERS_BLOCK)";
    private static final String CALL = "#if defined MCWIND_INTERNAL && (defined GBUFFERS_TERRAIN || defined SHADOW)\n        if (DoWave_MCWIND(playerPos.xyz, worldPos, mat)) return;\n    #endif";
    // Match shader code independently of pack names and release numbers.
    // Unknown executable changes keep the ordinary wave bridge.
    private static final String NORMALIZED_HOOK = "46950cd1ee2c863e2e89d1e1016fb182ff8044d77f4f5913e4de6f4a67e5c68f";
    private static final String HOOK_HASH = "0e4e5dce20b11ea594d04c20ac7c054345d631f1bb9ae07d3e1c93a3a1a0b1ea";
    private static final String HOOK_1_11_6 = "85491c86ac4a5e931379b19f06d0f643dfe518279453f44ad37c30b69aa8a880";
    private static final String HEADER = """
        // Living Wind: scalar-only MCWIND foliage adapter (not a general MCWIND provider).
        // This block is requested only by the recognized Euphoria wavingBlocks include.
        #if defined LW_EP_MCWIND_REQUEST && !defined MCWIND && !defined LW_EP_MCWIND_AVAILABLE
        #define LW_EP_MCWIND_AVAILABLE 1
        uniform float livingWindActive;
        uniform float livingWindStrength;
        uniform float livingWindGust;
        uniform float livingWindDirectionX;
        uniform float livingWindDirectionZ;
        uniform float livingWindAmplitude;
        uniform float livingWindTime;
        
        // No spatial data, draft/occupancy textures, snow canopy data or independent wind simulation.
        float mcw_grassHeight(vec3 worldPos, vec3 blockCenter, float upperHalf) {
            return clamp(worldPos.y - (blockCenter.y - 0.5), 0.0, 1.0) + upperHalf;
        }
        float mcw_leafWeld(vec3 worldPos, vec3 blockCenter) { return 1.0; }
        vec2 mcw_draftPush(vec3 blockCenter, vec3 cameraPos, float heightWeight) { return vec2(0.0); }
        float mcw_draftDown(vec3 blockCenter, vec3 cameraPos) { return 0.0; }
        
        float lwMcwExposure() {
            #if defined NO_WAVING_INDOORS && !defined WAVE_EVERYTHING
                return clamp((lmCoord.y - 0.87) * 10.0, 0.0, 1.0);
            #else
                return 1.0;
            #endif
        }
        float lwMcwAmplitude() {
            return max(0.0, WAVING_I * mix(1.0, WAVING_I_RAIN_MULT * 0.01, rainFactor))
                * clamp(livingWindAmplitude, 0.0, 3.0) * lwMcwExposure();
        }
        vec2 lwMcwDirection() {
            vec2 d = vec2(livingWindDirectionX, livingWindDirectionZ);
            float n = length(d);
            return n > 0.0001 ? d / n : vec2(0.0);
        }
        float lwMcwEnergy() {
            float s = clamp(livingWindStrength, 0.0, 2.5);
            return clamp(s + 0.20 * clamp(livingWindGust, 0.0, 1.5) * min(s, 1.0), 0.0, 2.8);
        }
        // Coherent travelling bands plus a little crosswind flutter. Positive along-wind
        // displacement, rather than a symmetric wobble, makes the bearing visible.
        vec2 lwMcwBend(vec2 pos, float timeScale, float phaseScale) {
            vec2 dir = lwMcwDirection();
            vec2 side = vec2(-dir.y, dir.x);
            float t = livingWindTime * WAVING_SPEED * timeScale;
            // Blend fixed-axis waves by heading. Never multiply large absolute
            // world coordinates by a changing direction: that would jump phase.
            vec2 phase = pos * phaseScale;
            float waves = max(dir.x, 0.0) * sin(t - phase.x)
                        + max(-dir.x, 0.0) * sin(t + phase.x)
                        + max(dir.y, 0.0) * sin(t - phase.y)
                        + max(-dir.y, 0.0) * sin(t + phase.y);
            waves /= max(abs(dir.x) + abs(dir.y), 1.0);
            float band = 0.72 + 0.20 * waves
                              + 0.08 * sin(t * 1.73 - phase.x * 1.4 + phase.y);
            return dir * band + side * (0.10 * sin(t * 1.31 + phase.y - phase.x));
        }
        vec2 mcw_grassPush(vec3 blockCenter, float heightWeight) {
            float h = clamp(heightWeight, 0.0, 2.0);
            float gain = min(0.32, 0.14 * lwMcwEnergy() * lwMcwAmplitude());
            // Same center for all vertices of a blade, same zero at the root.
            return lwMcwBend(blockCenter.xz, 1.6, 0.38) * gain * h;
        }
        vec3 mcw_leafSway(vec3 worldPos, vec3 blockCenter, float weld) {
            float gain = min(0.17, 0.075 * lwMcwEnergy() * lwMcwAmplitude()) * weld;
            // World position makes a shared vertex on two adjacent blocks move identically.
            vec2 bend = lwMcwBend(worldPos.xz + vec2(worldPos.y * 0.13), 1.1, 0.24) * gain;
            return vec3(bend.x, 0.0, bend.y) * (1.0 - clamp(inSnowy, 0.0, 1.0));
        }
        #endif
        """;

    private EuphoriaMcwindPatch() {}

    public static boolean markerPath(String path) { return path.endsWith(MARKER); }

    public static String patchMarker(String source) {
        if (source.contains(AVAILABLE) || source.length() > 8192 || source.contains("\\")) return source;
        if (!source.lines().allMatch(line -> line.isBlank() || line.stripLeading().startsWith("//"))) return source;
        return source + "\n" + HEADER;
    }

    public static String patchWaving(String source) {
        if (source.contains(REQUEST)) return source;
        String s = source.replace("\r\n", "\n");
        int a = s.indexOf(GUARD), b = s.indexOf("\nvec3 GetRawWave(", Math.max(0, a));
        if (a < 0 || b < 0 || !s.contains(CALL)) return source;
        String original = s.substring(a, b);
        String fingerprint = hash(original);
        boolean newerHook = HOOK_1_11_6.equals(fingerprint);
        if (!newerHook && !HOOK_HASH.equals(fingerprint)) {
            // Accept comment and horizontal whitespace changes only. Preserve
            // directive boundaries and reject line continuations and block comments.
            if (original.length() > 65536 || original.indexOf(92) >= 0 || original.contains("/*")) return source;
            String normalized = original.lines()
                .map(line -> line.split("//", 2)[0].strip().replaceAll("[ \\t]+", " "))
                .filter(line -> !line.isEmpty()).collect(java.util.stream.Collectors.joining("\n"));
            if (!NORMALIZED_HOOK.equals(hash(normalized))) return source;
            newerHook = true;
            // Restore the insertion points used by the guarded replacements below.
            original = normalized.replace("\n#include \"/mcwind/mcwind.glsl\"", "\n    #include \"/mcwind/mcwind.glsl\"")
                .replace("\nif (MAT_SNOW_LAYER) {", "\n        if (MAT_SNOW_LAYER) {")
                .replace("\n#endif\n#if defined MCW_WEBS", "\n    #endif\n\n    #if defined MCW_WEBS") + "\n";
            if (!original.contains("    #endif\n\n    #if defined MCW_WEBS")) return source;
        }
        String declarationStart = "uniform float livingWindActive;";
        String declarationEnd = "uniform float livingWindTime;";
        if (count(s, declarationStart) != 1 || count(s, declarationEnd) != 1) return source;
        // Request the lightweight adapter ONLY for terrain/shadow and only when
        // a real MCWIND provider isn't in control. Other programs stay native.
        String hook = original.replace(GUARD, GUARD + " || (!defined MCWIND && defined MCWIND_USER && (defined GBUFFERS_TERRAIN || defined SHADOW))\n    #ifdef MCWIND_INTERNAL");
        hook = hook.replace("    #include \"/mcwind/mcwind.glsl\"", "    #else\n        #define " + REQUEST + "\n    #endif\n    #include \"/mcwind/mcwind.glsl\"\n    #undef " + REQUEST + "\n    #if defined MCWIND_INTERNAL || defined " + AVAILABLE);
        // These families need world/occupancy data; keep them solely on the
        // original provider path. No global define or fake texture bindings.
        hook = hook.replace("#ifdef MCW_WAVE_LOD", "#if defined MCWIND_INTERNAL && defined MCW_WAVE_LOD")
                   .replace("#ifdef MCWIND_FOLIAGE", "#if defined MCWIND_FOLIAGE && (defined MCWIND_INTERNAL || defined WAVING_FOLIAGE)")
                   .replace("#ifdef MCWIND_LEAVES", "#if defined MCWIND_LEAVES && (defined MCWIND_INTERNAL || defined WAVING_LEAVES_ENABLED)")
                   .replace("        if (MAT_SNOW_LAYER) {", "        #ifdef MCWIND_INTERNAL\n        if (MAT_SNOW_LAYER) {");
        // 1.11.6 inserts cobwebs between canopy snow and vines. Both require
        // the real provider's spatial data. Close the snow guard before either.
        String nextFamily = newerHook ? "MCW_WEBS" : "MCWIND_VINES";
        String familyGuard = "#if defined " + nextFamily;
        hook = hook.replace("    #endif\n\n    " + familyGuard,
            "        #endif\n    #endif\n\n    #if defined MCWIND_INTERNAL && defined " + nextFamily);
        if (newerHook) hook = hook.replace("#if defined MCWIND_VINES", "#if defined MCWIND_INTERNAL && defined MCWIND_VINES");
        for (String family : new String[]{"PENDANTS", "FIRE", "STALKS", "LILY_PAD"}) {
            hook = hook.replace("#ifdef MCWIND_" + family, "#if defined MCWIND_INTERNAL && defined MCWIND_" + family);
        }
        // The extra wrapper is conditional on the marker actually being filled.
        // If a loader doesn't patch the marker, the old wave bridge still works.
        int last = hook.lastIndexOf("#endif");
        hook = hook.substring(0, last) + "    #endif\n" + hook.substring(last);
        s = s.substring(0, a) + hook + s.substring(b);
        s = s.replace(CALL, CALL.replace("    #endif", "    #elif defined " + AVAILABLE + " && (defined GBUFFERS_TERRAIN || defined SHADOW)\n        if (livingWindActive > 0.5 && DoWave_MCWIND(playerPos.xyz, worldPos, mat)) return;\n    #endif"));
        s = s.replace(declarationStart, "#ifndef " + AVAILABLE + "\n" + declarationStart)
             .replace(declarationEnd, declarationEnd + "\n#endif");
        return s;
    }

    private static int count(String s, String token) {
        int n = 0, at = 0;
        while ((at = s.indexOf(token, at)) >= 0) { n++; at += token.length(); }
        return n;
    }

    private static String hash(String source) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }
}
