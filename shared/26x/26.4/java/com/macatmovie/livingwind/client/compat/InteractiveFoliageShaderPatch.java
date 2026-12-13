package com.macatmovie.livingwind.client.compat;

/**
 * Interactive Foliage 2.2.1 (26.x) uses the same sway include in its different
 * rendering pipelines. Carry direction in the unused precision of its native
 * four-block weather fade rather than a negative sentinel: if an unknown or
 * unpatched backend consumes the value, its native fade changes by less than
 * one hundredth of a block instead of becoming invalid.
 *
 * Adapted from the existing Living Wind/AeroWeather shader patch (MIT,
 * PostMalloy; see THIRD_PARTY_NOTICES.md). No third-party shader is bundled.
 */
public final class InteractiveFoliageShaderPatch {
    private static final float ENCODE_START = 4.001f;
    private static final float ENCODE_RANGE = 0.008f;
    private static final String ENCODED = "(mc2_Weather.w >= 4.0009 && mc2_Weather.w <= 4.0091)";
    private static final String DIRECTION = "const vec2 MC2_WIND_DIRECTION = vec2(-1.0, 0.0);";
    private static final String WIND_START = "vec2 mc2_wind(vec3 world, float phase, float gameTime, float reach, float shake) {";
    private static final String GUST = "float gust = 0.5 + 0.5 * sin(along * MC2_SWAY_SCALE + gameTime * MC2_GUST_SPEED);";
    private static final String FADE = "mc2_Weather.z - mc2_Weather.w";
    private static final String DIRECTION_ENABLED = "bool livingwind_direction_enabled = " + ENCODED + ";";
    private static final String MARKER = "// Living Wind 26.x directional foliage";

    private InteractiveFoliageShaderPatch() {}

    public static float encodeAngle(double travelX, double travelZ) {
        double fraction = (Math.atan2(travelZ, travelX) + Math.PI) / (2.0 * Math.PI);
        return ENCODE_START + (float)(fraction * ENCODE_RANGE);
    }

    /** Strict match; never partially rewrite an unknown shader revision. */
    public static String patch(String source) {
        if (source == null) return null;
        if (source.contains(MARKER)) return source;
        String along = "float along = -dot(world.xz, MC2_WIND_DIRECTION);";
        String across = "vec2 across = vec2(-MC2_WIND_DIRECTION.y, MC2_WIND_DIRECTION.x);";
        String lean = "return (MC2_WIND_DIRECTION * (lean + tug) + across * flutter) * strength;";
        if (!once(source, DIRECTION) || !once(source, WIND_START) || !once(source, GUST)
                || !once(source, FADE) || !once(source, along) || !once(source, across) || !once(source, lean)) {
            return null;
        }
        // Keep IF's exact constant declaration and a fallback reference. Its
        // Sable sublevel shader builder searches for and replaces those itself.
        String start = MARKER + "\n" + WIND_START + "\n"
                + "    " + DIRECTION_ENABLED + "\n"
                + "    float livingwind_angle = livingwind_direction_enabled ? ((mc2_Weather.w - 4.001) / 0.008) * 6.28318530718 - 3.14159265359 : 0.0;\n"
                + "    vec2 livingwind_direction = livingwind_direction_enabled ? vec2(cos(livingwind_angle), sin(livingwind_angle)) : MC2_WIND_DIRECTION;";
        // Two fixed travelling waves crossfaded by angle, as in the older
        // integration. Rotating a world-space wave directly scrambles its phase.
        String gust = "float livingwind_sector = livingwind_angle / 0.3926990817;\n"
                + "    float livingwind_base = floor(livingwind_sector);\n"
                + "    float livingwind_blend = livingwind_sector - livingwind_base;\n"
                + "    vec2 livingwind_axisA = vec2(cos(livingwind_base * 0.3926990817), sin(livingwind_base * 0.3926990817));\n"
                + "    vec2 livingwind_axisB = vec2(cos((livingwind_base + 1.0) * 0.3926990817), sin((livingwind_base + 1.0) * 0.3926990817));\n"
                + "    float gust = livingwind_direction_enabled ? mix(\n"
                + "        0.5 + 0.5 * sin(-dot(world.xz, livingwind_axisA) * MC2_SWAY_SCALE + gameTime * MC2_GUST_SPEED),\n"
                + "        0.5 + 0.5 * sin(-dot(world.xz, livingwind_axisB) * MC2_SWAY_SCALE + gameTime * MC2_GUST_SPEED), livingwind_blend)\n"
                + "        : 0.5 + 0.5 * sin(along * MC2_SWAY_SCALE + gameTime * MC2_GUST_SPEED);";
        return source.replace(WIND_START, start)
                .replace(along, along.replace("MC2_WIND_DIRECTION", "livingwind_direction"))
                .replace(across, across.replace("MC2_WIND_DIRECTION", "livingwind_direction"))
                .replace(lean, lean.replace("MC2_WIND_DIRECTION", "livingwind_direction"))
                .replace(GUST, gust)
                .replace(FADE, "mc2_Weather.z - (" + ENCODED + " ? 4.0 : mc2_Weather.w)");
    }

    /** Called after IF's own sublevel transform, keeping its local-space wind. */
    public static String preserveSublevel(String source) {
        if (source == null || !source.contains(MARKER) || !once(source, DIRECTION_ENABLED)
                || !source.contains("uniform vec3 mc2_SubLevelDown;")
                || !source.contains("vec2 mc2_subLevelWindDirection()")) return source;
        // The native uniform is declared later in the include, so forward
        // declare a function and define it after IF's sublevel declarations.
        return source.replace(MARKER, "bool livingwind_worldFoliage();\n" + MARKER)
                .replace(DIRECTION_ENABLED, "bool livingwind_direction_enabled = " + ENCODED + " && livingwind_worldFoliage();")
                + "\nbool livingwind_worldFoliage() { return mc2_SubLevelDown == vec3(0.0); }\n";
    }

    /**
     * IF 2.2.1 / 26.3 already builds mc2_ModelOffset as region origin minus
     * the full camera position (including its fractional part). New Sodium
     * shaders subtract u_CameraOffset separately for their integer-relative
     * chunk positions. IF removes Sodium's globals block, so that name is
     * also undefined in its adapted shader. Do not bind it to the native
     * mc2_CameraOffset: that would subtract the fractional offset twice.
     * Repair only the exact affected, already-adapted vertex shader.
     */
    public static String repairSodiumCameraOffset(String source) {
        final String oldPosition = "vec3 position = (_vert_position + translation) - u_CameraOffset;";
        if (source == null || !once(source, "u_CameraOffset") || !once(source, oldPosition)
                || !source.contains("#define u_RegionOffset mc2_ModelOffset")
                || !source.contains("vec3 translation = u_RegionOffset + _get_draw_translation(_draw_id);")
                || !source.contains("_vert_position = mc2_sway(Position + mc2_ModelOffset, mc2_ModelOffset, mc2_CameraBlockPos, mc2_CameraOffset,")
                || !source.contains("vec3 mc2_ModelOffset;")) return source;
        return source.replace(oldPosition, "vec3 position = _vert_position + translation;");
    }

    private static boolean once(String source, String target) {
        int first = source.indexOf(target);
        return first >= 0 && source.indexOf(target, first + target.length()) < 0;
    }
}
