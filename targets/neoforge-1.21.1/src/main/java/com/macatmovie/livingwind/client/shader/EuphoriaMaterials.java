package com.macatmovie.livingwind.client.shader;

/** Runs only on the already fingerprinted EP foliage adapter. */
public final class EuphoriaMaterials {
    private EuphoriaMaterials() {}

    // Material controls are baked on reload.
    public record Settings(double foliage, double leaves, double vines, double fire,
                           double lilies, double stalks, double lanterns, double weather) {}
    public static final Settings DEFAULTS = new Settings(1,1,1,1,1,1,0,0);
    static String value(double number) {
        return Double.toString(Double.isFinite(number) ? Math.max(0, Math.min(3, number)) : 1);
    }
    public static String tuneHeader(String source, Settings settings) {
        if (!source.contains("#define LW_EP_MCWIND_AVAILABLE 1") || source.contains("LW_EP_TUNED")) return source;
        String grass = "0.14 * lwMcwEnergy()";
        String leaves = "0.075 * lwMcwEnergy()";
        if (!source.contains(grass) || !source.contains(leaves)) return source;
        return source
            .replace(grass, "0.14 * " + value(settings.foliage()) + " * lwMcwEnergy()")
            .replace(leaves, "0.075 * " + value(settings.leaves()) + " * lwMcwEnergy()")
            + "\n// LW_EP_TUNED\n";
    }
    private static final String INSERT = "#if defined MCWIND_LEAVES && (defined MCWIND_INTERNAL || defined WAVING_LEAVES_ENABLED)";
    private static final String EXTENSION = """
        // LW_EP_EXTRA_MATERIALS
        #if defined LW_EP_MCWIND_AVAILABLE && !defined MCWIND && !defined MCWIND_INTERNAL
            #ifdef MCWIND_VINES
                // The wall ID also covers unsupported lengths of ordinary vine.
                // Keep the leaf phase unless the player opts into free sway.
                if (mat == 11009 || MAT_VINE_CEILING || MAT_WEEPING_VINES || MAT_TWISTING_VINES) {
                    #if defined MCWIND_LEAVES && defined WAVING_LEAVES_ENABLED
                        if (mat == 11009 && @WELD@) {
                            playerPos += mcw_leafSway(worldPos, blockCenter, 1.0) * @VINES@;
                            return true;
                        }
                    #endif
                    // No occupancy volume is available. Sample the same smooth displacement
                    // at both sides of each joint. Reverse wave travel for upward growth.
                    vec2 column = floor(blockCenter.xz) + vec2(0.5);
                    float heightPhase = worldPos.y * (MAT_TWISTING_VINES ? -0.46 : 0.46);
                    float phase = dot(column, vec2(0.37, 0.21)) + heightPhase;
                    float t = livingWindTime * WAVING_SPEED;
                    vec2 dir = lwMcwDirection();
                    float gain = min(0.46, 0.185 * @VINES@ * lwMcwEnergy() * lwMcwAmplitude());
                    float lean = 0.61 + 0.31 * sin(t * 1.65 + phase)
                        + 0.08 * sin(t * 2.67 - phase * 0.64);
                    playerPos.xz += gain * (dir * lean + vec2(-dir.y, dir.x)
                        * (0.18 * sin(t * 1.23 + phase)));
                    return true;
                }
            #endif
            #ifdef MCWIND_STALKS
                if (MAT_STALK) {
                    vec2 column = floor(blockCenter.xz) + vec2(0.5);
                    float phase = dot(column, vec2(0.49, 0.28));
                    float t = livingWindTime * WAVING_SPEED;
                    float y = worldPos.y * (mat == 10753 ? 0.29 : 0.59);
                    float wave = sin(1.48 * t + phase - y);
                    float flex = 0.55 + 0.36 * wave + 0.09 * sin(2.31 * t - y + phase);
                    float gain = min(0.31, (mat == 10753 ? 0.105 : 0.135)
                        * @STALKS@ * lwMcwEnergy() * lwMcwAmplitude());
                    vec2 dir = lwMcwDirection();
                    playerPos.xz += gain * (dir * flex + vec2(-dir.y, dir.x)
                        * (0.10 * sin(1.12 * t - y + phase)));
                    return true;
                }
            #endif
            @LANTERNS@
            #ifdef MCWIND_FIRE
                if (MAT_FIRE || MAT_CAMPFIRE_LIT) {
                    // Only displace tips above the campfire logs or fire base.
                    float tip = smoothstep(0.0, 0.48, worldPos.y - blockCenter.y);
                    float gain = min(0.20, 0.105 * @FIRE@ * lwMcwEnergy() * lwMcwAmplitude());
                    playerPos.xz += lwMcwBend(blockCenter.xz, 2.7, 0.43) * gain * tip;
                    return true;
                }
            #endif
            #ifdef MCWIND_LILY_PAD
                if (MAT_LILY_PAD) {
                    float phase = dot(floor(blockCenter.xz), vec2(0.73, 1.17));
                    float gain = min(0.012, 0.006 * @LILIES@ * lwMcwEnergy() * lwMcwAmplitude());
                    playerPos.y += (1.0 + sin(phase + livingWindTime * WAVING_SPEED * 1.6)) * gain;
                    return true;
                }
            #endif
        #endif
        """;
    private static final String PENDANT = """
        #ifdef MCWIND_PENDANTS
            // EP 10562 specifically identifies hanging lanterns. Soul lanterns
            // and chains lack an unambiguous attachment, so leave those alone.
            if (mat == 10562) {
                vec3 pivot = floor(blockCenter) + vec3(0.5, 1.0, 0.5);
                vec3 arm = worldPos - pivot;
                vec2 dir = lwMcwDirection();
                float phase = dot(pivot.xz, vec2(0.57, 0.33));
                float a = min(0.24, 0.14 * @PENDANT@ * lwMcwEnergy() * lwMcwAmplitude())
                        * (0.41 + 0.59 * sin(2.25 * livingWindTime * WAVING_SPEED + phase));
                float along = dot(arm.xz, dir);
                float sn = sin(a);
                float cm = cos(a) - 1.0;
                playerPos.xz += dir * (cm * along - sn * arm.y);
                playerPos.y += sn * along + cm * arm.y;
                return true;
            }
        #endif
        """;

    public static String extend(String source, Settings settings) {
        return extend(source, settings, true);
    }

    public static String extend(String source, Settings settings, boolean matchLeaves) {
        if (!source.contains("LW_EP_MCWIND_REQUEST") || !source.contains("#define MAT_COBWEB_GROUP ")
                || !source.contains("#define MAT_VINE_CEILING ") || !source.contains("#define MAT_TWISTING_VINES ")
                || !source.contains("#define MAT_WEEPING_VINES ") || !source.contains("#define MAT_CAMPFIRE_LIT ")
                || !source.contains("#define MAT_FIRE ") || !source.contains("#define MAT_LILY_PAD ")
                || !source.contains("#define MAT_STALK ") || source.contains("LW_EP_EXTRA_MATERIALS")) return source;
        int at = source.indexOf(INSERT);
        if (at < 0 || at != source.lastIndexOf(INSERT)) return source;
        String extension = EXTENSION.replace("@WELD@", Boolean.toString(matchLeaves)).replace("@VINES@", value(settings.vines()))
            .replace("@FIRE@", value(settings.fire())).replace("@LILIES@", value(settings.lilies()))
            .replace("@STALKS@", value(settings.stalks()))
            .replace("@LANTERNS@", settings.lanterns() > 0
                ? PENDANT.replace("@PENDANT@", value(settings.lanterns())) : "");
        return source.substring(0, at) + extension + source.substring(at);
    }

    // Weather is a separate vertex program. Keep the pack's original fallback
    // intact for disabled wind, other providers and Wave Everything.
    private static final String WEATHER_HASH = "1de51ade6e057ad50c7bdb3b6b763906ba24a2d0cbfcc665b3c932e5c1c84606";
    private static final String WEATHER_DECL = """
        #if defined MCWIND_USER && defined MCWIND_RAIN && defined WAVING_RAIN && !defined MCWIND && !defined MCWIND_INTERNAL && !defined WAVE_EVERYTHING
            #define LW_EP_WEATHER
            uniform float livingWindActive;
            uniform float livingWindStrength;
            uniform float livingWindDirectionX;
            uniform float livingWindDirectionZ;
            uniform float livingWindAmplitude;
        #endif
        """;
    private static final String WEATHER_LEAN = """
            #ifdef LW_EP_WEATHER
                if (livingWindActive > 0.5) {
                    vec2 flow = vec2(livingWindDirectionX, livingWindDirectionZ);
                    float slope = min(0.38, 0.105 * @WEATHER@ * livingWindStrength * livingWindAmplitude);
                    position.xz -= flow * clamp(position.y, -12.0, 12.0) * slope * eyeBrightnessM2;
                } else
            #endif
        """;
    public static String weather(String source, Settings settings) {
        if (settings.weather() <= 0 || source.length() > 65536 || !source.contains("mcw_rainLean(")) return source;
        String normal = source.replace("\r\n", "\n");
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                .digest(normal.strip().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            if (!WEATHER_HASH.equals(java.util.HexFormat.of().formatHex(digest))) return source;
        } catch (java.security.NoSuchAlgorithmException ignored) { return source; }
        int vertex = normal.indexOf("#ifdef VERTEX_SHADER");
        int main = normal.indexOf("void main() {", vertex);
        int start = normal.indexOf("            float rainWavingFactor", main);
        int end = normal.indexOf("        #endif", start);
        if (vertex < 0 || main <= vertex || start <= main || end <= start) return source;
        return normal.substring(0,main) + WEATHER_DECL + normal.substring(main,start)
            + WEATHER_LEAN.replace("@WEATHER@", value(settings.weather())) + "            {\n"
            + normal.substring(start,end) + "            }\n" + normal.substring(end);
    }
}
