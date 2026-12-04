package com.macatmovie.livingwind;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.config.WindConfig;
@Mod(LivingWind.MOD_ID)
public final class LivingWind {
    public static final String MOD_ID = "livingwind_client";
    public static final String RESOURCE_NAMESPACE = "livingwind";
    public LivingWind() {
        if (net.minecraftforge.fml.ModList.get().isLoaded("livingwind")) throw new IllegalStateException("Install only one Living Wind edition.");
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, WindConfig.SPEC, "livingwind-clientedition-wind.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientWindConfig.SPEC, "livingwind-clientedition-client.toml");
    }
    public static ResourceLocation id(String path) { return new ResourceLocation(RESOURCE_NAMESPACE, path); }
}
