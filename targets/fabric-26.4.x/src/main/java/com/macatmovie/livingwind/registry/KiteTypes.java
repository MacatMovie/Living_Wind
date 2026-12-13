package com.macatmovie.livingwind.registry;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.kite.KiteEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.*;

public final class KiteTypes {
    public static final RegistryHandle<EntityType<KiteEntity>> KITE = new RegistryHandle<>();
    public static void register() {
        KITE.set(Registry.register(BuiltInRegistries.ENTITY_TYPE, LivingWind.id("kite"),
            EntityType.Builder.<KiteEntity>of(KiteEntity::new,MobCategory.MISC).sized(.65F,.8F)
                .clientTrackingRange(8).updateInterval(2).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,LivingWind.id("kite")))));
    }
    private KiteTypes() {}
}
