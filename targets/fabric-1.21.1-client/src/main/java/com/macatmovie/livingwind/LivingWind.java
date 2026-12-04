package com.macatmovie.livingwind;
import net.minecraft.resources.ResourceLocation;
public final class LivingWind {
    public static final String MOD_ID = "livingwind_client";
    public static final String RESOURCE_NAMESPACE = "livingwind";
    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(RESOURCE_NAMESPACE, path); }
}
