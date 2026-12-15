package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.shader.LivingWindShaderBridge;
import java.nio.file.Path;
import com.macatmovie.livingwind.client.shader.EuphoriaMaterials;
import com.macatmovie.livingwind.config.ClientWindConfig;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Optional Iris hook: apply GLSL only to the in-memory IncludeGraph source. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.shaderpack.include.IncludeGraph", remap = false)
public abstract class IrisIncludeGraphShaderMixin {
    @Unique
    private static EuphoriaMaterials.Settings livingwind$epSettings() {
        if (!ClientWindConfig.SPEC.isLoaded()) return EuphoriaMaterials.DEFAULTS;
        if (!ClientWindConfig.EXTENDED_EUPHORIA.get()) return null;
        double lanterns = ClientWindConfig.EP_LANTERNS.get();
        var mode = ClientWindConfig.EP_LANTERN_MODE.get();
        if (mode == ClientWindConfig.EpLanternMode.DISABLED) lanterns = 0;
        else if (mode == ClientWindConfig.EpLanternMode.ENABLED && lanterns == 0) lanterns = 1;
        else if (mode == ClientWindConfig.EpLanternMode.AUTOMATIC && lanterns > 0) {
            var mods = net.minecraftforge.fml.ModList.get();
            if (mods == null || mods.isLoaded("swinginglanterns") || mods.isLoaded("amendments")
                    || mods.isLoaded("fwa") || mods.isLoaded("fancyworldanimations")
                    || mods.isLoaded("fancy_world_animations")) lanterns = 0;
        }
        return new EuphoriaMaterials.Settings(ClientWindConfig.EP_FOLIAGE.get(), ClientWindConfig.EP_LEAVES.get(),
            ClientWindConfig.EP_VINES.get(), ClientWindConfig.EP_FIRE.get(), ClientWindConfig.EP_LILIES.get(),
            ClientWindConfig.EP_STALKS.get(), lanterns, ClientWindConfig.EP_WEATHER.get());
    }

    @Inject(method = "readFile(Ljava/nio/file/Path;)Ljava/lang/String;", at = @At("RETURN"),
            cancellable = true, require = 0, remap = false)
    private static void livingwind$patchShaderSource(Path path, CallbackInfoReturnable<String> cir) {
        String original = cir.getReturnValue();
        if (original == null || path == null || path.getFileName() == null) return;
        String file = path.getFileName().toString();
        boolean material = "wavingBlocks.glsl".equals(file) || "mcwind.glsl".equals(file)
            || "gbuffers_weather.glsl".equals(file);
        if (material && ClientWindConfig.SPEC.isLoaded() && !ClientWindConfig.SHADER_AUTO_PATCH.get()) return;
        String patched = LivingWindShaderBridge.patchLoadedSource(path, original);
        if (path != null && patched != null) {
            String name = path.getFileName().toString();
            if ("wavingBlocks.glsl".equals(name) && patched.contains("GetRawWave(")) {
                boolean prepared = patched.contains("LW_EP_MCWIND_REQUEST");
                var settings = prepared ? livingwind$epSettings() : null;
                if (settings != null) {
                    boolean loaded = ClientWindConfig.SPEC.isLoaded();
                    boolean match = !loaded || ClientWindConfig.EP_MATCH_WALL_VINES.get();
                    patched = EuphoriaMaterials.extend(patched, settings, match);
                    if (!loaded || ClientWindConfig.EP_SPATIAL_MODE.get() == ClientWindConfig.EpSpatialMode.SPATIAL)
                        patched = com.macatmovie.livingwind.client.shader.SpatialMotion.apply(patched, settings, match);
                }
            } else if ("gbuffers_weather.glsl".equals(name) && patched.contains("mcw_rainLean(")) {
                var settings = livingwind$epSettings();
                if (settings != null && settings.weather() > 0) {
                    patched = EuphoriaMaterials.weather(patched, settings);
                }
            } else if ("mcwind.glsl".equals(name)) {
                boolean marker = patched.contains("#define LW_EP_MCWIND_AVAILABLE 1");
                var settings = marker ? livingwind$epSettings() : null;
                if (settings != null) {
                    patched = EuphoriaMaterials.tuneHeader(patched, settings);
                }
            }
        }
        if (patched != original) cir.setReturnValue(patched);
    }
}
