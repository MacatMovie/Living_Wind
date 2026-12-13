package com.macatmovie.livingwind.registry;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.block.entity.WindVaneBlockEntity;
import com.macatmovie.livingwind.block.entity.PinwheelBlockEntity;
import com.macatmovie.livingwind.block.entity.WindmillBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    public static final RegistryHandle<BlockEntityType<WindVaneBlockEntity>> WIND_VANE = new RegistryHandle<>();
    public static final RegistryHandle<BlockEntityType<com.macatmovie.livingwind.flag.FlagEntity>> FLAG = new RegistryHandle<>();
    public static final RegistryHandle<BlockEntityType<com.macatmovie.livingwind.block.entity.BalloonBunchEntity>> BALLOON_BUNCH = new RegistryHandle<>();
    public static final RegistryHandle<BlockEntityType<PinwheelBlockEntity>> PINWHEEL = new RegistryHandle<>();
    public static final RegistryHandle<BlockEntityType<WindmillBlockEntity>> WINDMILL = new RegistryHandle<>();
    private ModBlockEntities() {}
    public static void register() {
        WIND_VANE.set(Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, LivingWind.id("wind_vane"),
            BlockEntityType.Builder.of(WindVaneBlockEntity::new, ModBlocks.WIND_VANE.get(),
                ModBlocks.BIRD_WIND_VANE.get(), ModBlocks.REDSTONE_WIND_VANE.get()).build(null)));
        FLAG.set(Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, LivingWind.id("flag"),
            BlockEntityType.Builder.of(com.macatmovie.livingwind.flag.FlagEntity::new, ModBlocks.FLAG.get()).build(null)));
        BALLOON_BUNCH.set(Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, LivingWind.id("balloon_bunch"),
            BlockEntityType.Builder.of(com.macatmovie.livingwind.block.entity.BalloonBunchEntity::new, ModBlocks.BALLOON_BUNCH.get()).build(null)));
        PINWHEEL.set(Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, LivingWind.id("pinwheel"),
            BlockEntityType.Builder.of(PinwheelBlockEntity::new, ModBlocks.PINWHEEL.get(), ModBlocks.WIND_COMPASS.get(), ModBlocks.ANEMOMETER.get()).build(null)));
        WINDMILL.set(Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, LivingWind.id("windmill"),
            BlockEntityType.Builder.of(WindmillBlockEntity::new, ModBlocks.WINDMILL.get(),
                ModBlocks.REDSTONE_WINDMILL.get()).build(null)));
    }
}
