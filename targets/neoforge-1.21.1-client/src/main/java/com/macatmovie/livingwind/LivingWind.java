package com.macatmovie.livingwind;

import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.config.WindConfig;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/** No common/server entry point, registries, payloads, or gameplay listeners. */
@Mod(value = LivingWind.MOD_ID, dist = Dist.CLIENT)
public final class LivingWind {
    public static final String MOD_ID = "livingwind_client";
    public static final String RESOURCE_NAMESPACE = "livingwind";

    public LivingWind(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, WindConfig.SPEC, "livingwind-clientedition-wind.toml");
        container.registerConfig(ModConfig.Type.CLIENT, ClientWindConfig.SPEC, "livingwind-clientedition-client.toml");
        LivingWindClient.start(modBus, container);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(RESOURCE_NAMESPACE, path);
    }
}
