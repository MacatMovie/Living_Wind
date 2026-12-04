package com.macatmovie.livingwind;
import net.minecraft.resources.Identifier;
public final class LivingWind {
    public static final String MOD_ID = "livingwind_client";
    public static final String RESOURCE_NAMESPACE = "livingwind";
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(RESOURCE_NAMESPACE, path); }
}
