package com.macatmovie.livingwind.client.shader;

/** Runtime-only, signature-gated patches for Complementary r5.10 and Euphoria 1.11.2. */
public final class CloudShaderPatch {
    private static final String UNIFORMS = """
        #ifndef LIVING_WIND_CLOUD_UNIFORMS
        #define LIVING_WIND_CLOUD_UNIFORMS
        uniform float livingWindCloudActive;
        uniform float livingWindCloudOffsetX;
        uniform float livingWindCloudOffsetZ;
        #endif
        """;
    private static final String DRIFT = "vec2(livingWindCloudOffsetX, livingWindCloudOffsetZ) * (float(CLOUD_SPEED_MULT) * 0.01)";
    private CloudShaderPatch() {}
    public static boolean supportedPath(String path) {
        return path.endsWith("shaders/lib/atmospherics/clouds/cloudCoord.glsl")
            || path.endsWith("shaders/lib/atmospherics/clouds/unboundClouds.glsl")
            || path.endsWith("shaders/lib/lighting/cloudShadows.glsl");
    }
    public static String patch(String path, String input) {
        if (!supportedPath(path) || input.contains("LIVING_WIND_CLOUD_UNIFORMS")) return input;
        String s = input.replace("\r\n", "\n");
        if (path.endsWith("cloudCoord.glsl")) {
            String end = "tracePos.xz *= cloudNarrowness;";
            if (!s.contains("vec3 ModifyTracePos(vec3 tracePos, int cloudAltitude)")
                    || !s.contains("tracePos.z -= wind;") || !s.contains(end)) return input;
            boolean layered = s.contains("wind *= CLOUD_LAYER2_SPEED_MULT;");
            s = s.replace("tracePos.z -= wind;", "if (livingWindCloudActive < 0.5) tracePos.z -= wind;")
                 .replace("tracePos.x -= wind;", "if (livingWindCloudActive < 0.5) tracePos.x -= wind;");
            s = s.replace(end, "if (livingWindCloudActive > 0.5) tracePos.xz -= " + DRIFT
                + (layered ? " * (cloudAltitude != cloudAlt1i ? float(CLOUD_LAYER2_SPEED_MULT) : 1.0)" : "") + ";\n        " + end);
        } else if (path.endsWith("unboundClouds.glsl")) {
            String anchor = "vec3 tracePosM = tracePos.xyz * cloudNarrowness;";
            if (!s.contains("float GetCloudNoise(vec3 tracePos,") || !s.contains(anchor)
                    || !s.contains("float wind = 0.0006;")) return input;
            boolean layered = s.contains("wind *= CLOUD_UNBOUND_LAYER2_SIZE * 30.0 * CLOUD_LAYER2_SPEED_MULT / CLOUD_UNBOUND_SIZE_MULT;");
            String layer = layered ? "\n    #ifdef DOUBLE_UNBOUND_CLOUDS\n        if (cloudAltitude != cloudAlt1i) lwCloudOffset *= 3.0 * CLOUD_LAYER2_SPEED_MULT;\n    #endif\n" : "\n";
            s = s.replace(anchor, "vec2 lwCloudOffset = " + DRIFT + ";" + layer
                + "    if (livingWindCloudActive > 0.5) tracePos.xz -= lwCloudOffset;\n    " + anchor);
            s = s.replace("float wind = 0.0006;", "float wind = livingWindCloudActive > 0.5 ? 0.0 : 0.0006;");
            // EP has an extra pixelated world-coordinate sample in its raymarch.
            String pixel = "vec3 cloudTracePos = PixelateUnboundCloudPos(tracePos - cloudWindOffset, PIXELATED_UNBOUND_CLOUDS);";
            if (s.contains(pixel)) {
                s = s.replace(pixel, "if (livingWindCloudActive > 0.5) {\n                vec2 lwCloudOffset = " + DRIFT + ";" + layer
                    + "                cloudWindOffset = vec3(lwCloudOffset.x, 0.0, lwCloudOffset.y);\n            }\n            " + pixel);
            }
        } else {
            String anchor = "vec2 csPos = worldPos.xz + worldPos.y * 0.25;";
            if (!s.contains("float GetCloudShadow(") || !s.contains(anchor) || !s.contains("csPos.y -= wind;")) return input;
            s = s.replace(anchor, anchor + "\n            if (livingWindCloudActive > 0.5) csPos -= " + DRIFT + ";")
                 .replace("csPos.y -= wind;", "if (livingWindCloudActive < 0.5) csPos.y -= wind;");
        }
        return UNIFORMS + "\n" + s;
    }
}
