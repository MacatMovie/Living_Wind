package com.macatmovie.livingwind.client.shader;

/** Original Living Wind geometry lookup. Shader source exists only in the EP adapter. */
public final class SpatialMotion {
    private SpatialMotion() {}
    private static final String HEADER = """
        uniform sampler2D livingWindAnchors;
        uniform float livingWindAtlasReady;
        int lwAddress(ivec2 pixel) {
            ivec4 key = ivec4(texelFetch(livingWindAnchors, pixel, 0) * 255.0 + 0.5);
            if (key.w != 91) return 16777216;
            return key.x + 256*key.y + 65536*key.z - (key.z >= 128 ? 16777216 : 0);
        }
        ivec4 lwAnchor(vec3 center, float vertexY, out float blend) {
            blend = 0.0;
            if (livingWindAtlasReady < 0.5) return ivec4(0);
            ivec2 extent = textureSize(livingWindAnchors,0);
            int side = int(sqrt(float(extent.x)/16.0)+0.5);
            if (extent.y != 1028 || side < 2 || side > 12 || side*side*16 != extent.x) return ivec4(0);
            ivec3 cell = ivec3(floor(center));
            ivec3 section = ivec3(floor(center * 0.0625));
            ivec2 slot = ivec2(mod(vec2(section.xz),float(side)));
            ivec2 tile = ivec2((slot.x + side*slot.y)*16, (section.y & 3)*257);
            if (lwAddress(tile) != section.x || lwAddress(tile+ivec2(1,0)) != section.y
                    || lwAddress(tile+ivec2(2,0)) != section.z) return ivec4(0);
            vec4 meta = floor(texelFetch(livingWindAnchors,tile+ivec2(3,0),0)*255.0+0.5);
            float born = dot(meta.xyz,vec3(1.0,256.0,65536.0));
            float age = livingWindAtlasReady - 1.0 - born;
            // Keep the entire blend inside the guaranteed coverage of the section ring.
            float outer = float(side)*8.0-8.0;
            float radius = length(floor(center.xz)+0.5-cameraPosition.xz);
            float edge = 1.0-smoothstep(max(outer*0.5,outer-meta.w),outer,radius);
            float vertical = 1.0-smoothstep(18.0,24.0,abs(vertexY-cameraPosition.y));
            blend = edge*vertical*smoothstep(0.0,7.0,age);
            ivec3 localCell = cell & ivec3(15);
            ivec2 offset = ivec2(localCell.x, 1 + localCell.z + 16*localCell.y);
            return ivec4(texelFetch(livingWindAnchors, tile+offset, 0)*255.0+0.5);
        }
        """;
    private static final String BODY = """
        // LW_ANCHORS_RUNTIME
        #if defined LW_EP_MCWIND_AVAILABLE && !defined MCWIND && !defined MCWIND_INTERNAL
            float lwBlend = 0.0;
            vec2 lwTarget = playerPos.xz;
            bool lwPlant = false;
            #ifdef MCWIND_STALKS
                lwPlant = MAT_STALK;
            #endif
            #ifdef MCWIND_VINES
                lwPlant = lwPlant || mat == 11009 || MAT_VINE_CEILING || MAT_WEEPING_VINES || MAT_TWISTING_VINES;
            #endif
            if (lwPlant) {
                float coverage;
                ivec4 info = lwAnchor(blockCenter,worldPos.y,coverage);
                int kind = info.x;
                if (mat == 11009 && kind == 8 && @MATCH@) lwBlend = coverage;
                if (mat == 11009 && kind == 7 && !@MATCH@) kind = 6;
                bool valid = (mat == 10039 && kind == 1) || (mat == 10753 && kind == 2)
                    || (MAT_VINE_CEILING && kind == 3) || (MAT_WEEPING_VINES && kind == 4)
                    || (MAT_TWISTING_VINES && kind == 5) || (mat == 11009 && kind == 6);
                if (valid) {
                    bool rise = kind == 1 || kind == 2 || kind == 5;
                    float pin = floor(blockCenter.y) + (rise ? -float(info.y) : 1.0 + float(info.y));
                    float arm = max(0.0, (worldPos.y-pin) * (rise ? 1.0 : -1.0));
                    vec2 column = floor(blockCenter.xz) + vec2(0.5);
                    float t = livingWindTime * WAVING_SPEED;
                    float seed = dot(column, vec2(0.63,0.41)) + pin*0.17;
                    // Bamboo shares one heading and phase from root to tip.
                    float phaseArm = kind == 2 ? 0.0 : arm;
                    float wave = sin(t*1.65 + seed - 0.20*phaseArm);
                    float ripple = sin(t*2.35 - seed - 0.37*phaseArm);
                    vec2 dir = lwMcwDirection();
                    float response = min(2.4, lwMcwEnergy()*lwAnchorAmplitude(float(info.z)/255.0));
                    bool stalk = kind <= 2;
                    float span = kind == 2 ? 10.0 : (stalk ? 4.0 : 6.0);
                    float weight = arm / (arm + span);
                    float bend = stalk ? weight*weight : weight;
                    float amount = stalk ? @STALKS@ * (kind==2 ? 1.2 : 0.84) : @VINES@ * 0.93;
                    vec2 push = dir*(0.62+0.28*wave+0.10*ripple) + vec2(-dir.y,dir.x)*0.15*ripple;
                    vec2 delta = push * min(1.45, amount * bend * response);
                    if (kind == 2) {
                        float arc = arm*arm / (150.0 + arm*arm);
                        float tip = smoothstep(7.0,18.0,arm);
                        vec2 axis = dir*(0.68+0.26*wave) + vec2(-dir.y,dir.x)*(0.065*ripple);
                        delta = axis * arc * min(1.85, 0.88 * @STALKS@ * response)
                                * (1.0 + 0.035*tip*ripple);
                    }
                    lwTarget += delta;
                    lwBlend = coverage;
                }
                if (lwBlend >= 1.0) {
                    playerPos.xz = lwTarget;
                    return true;
                }
            }
        #endif
        """;

    public static String apply(String source, EuphoriaMaterials.Settings settings, boolean match) {
        if (!AnchorBridge.supported()) return source;
        if (!source.contains("LW_EP_EXTRA_MATERIALS") || source.contains("LW_ANCHORS_RUNTIME")) return source;
        String marker = "bool DoWave_MCWIND(inout vec3 playerPos, vec3 worldPos, int mat)";
        if (!source.contains(marker)) return source;
        String header = "#if defined LW_EP_MCWIND_AVAILABLE && !defined MCWIND && !defined MCWIND_INTERNAL\n"
            + HEADER + """
            float lwAnchorAmplitude(float openAir) {
                float exposure = 1.0;
                #if defined NO_WAVING_INDOORS && !defined WAVE_EVERYTHING
                    exposure = openAir;
                #endif
                return exposure * max(0.0, WAVING_I * mix(1.0, WAVING_I_RAIN_MULT * 0.01, rainFactor))
                    * clamp(livingWindAmplitude,0.0,3.0);
            }
            #endif
            """;
        String code = BODY.replace("@MATCH@",Boolean.toString(match))
            .replace("@STALKS@",EuphoriaMaterials.value(settings.stalks()))
            .replace("@VINES@",EuphoriaMaterials.value(settings.vines()));
        // Blend against the actual legacy path, including the wall-vine leaf option.
        int start = source.indexOf("// LW_EP_EXTRA_MATERIALS");
        int stop = source.indexOf("#ifdef MCWIND_FIRE", start);
        if (stop < 0) return source;
        String old = source.substring(start,stop).replace("return true;",
                "playerPos.xz = mix(playerPos.xz,lwTarget,lwBlend); return true;");
        source = source.substring(0,start) + old + source.substring(stop);
        return source.replace(marker, header+marker)
            .replace("// LW_EP_EXTRA_MATERIALS","// LW_EP_EXTRA_MATERIALS\n"+code)
            .replace("0.14 * "+EuphoriaMaterials.value(settings.lanterns())+" * lwMcwEnergy() * lwMcwAmplitude()",
                "0.14 * "+EuphoriaMaterials.value(settings.lanterns())+" * lwMcwEnergy() * lwPendantPower")
            .replace("vec3 arm = worldPos - pivot;", """
                vec3 arm = worldPos - pivot;
                float lwLampBlend;
                ivec4 lwLamp = lwAnchor(blockCenter,blockCenter.y,lwLampBlend);
                float lwPendantPower = lwLamp.x == 9 ? mix(lwMcwAmplitude(),lwAnchorAmplitude(float(lwLamp.z)/255.0),lwLampBlend) : lwMcwAmplitude();
                """);
    }
}
