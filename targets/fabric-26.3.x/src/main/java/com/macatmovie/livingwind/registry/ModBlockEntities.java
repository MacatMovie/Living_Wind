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
            net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(WindVaneBlockEntity::new, ModBlocks.WIND_VANE.get(),
                ModBlocks.BIRD_WIND_VANE.get(), ModBlocks.REDSTONE_WIND_VANE.get()).build()));
        FLAG.set(Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, LivingWind.id("flag"),
            net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(com.macatmovie.livingwind.flag.FlagEntity::new, ModBlocks.FLAG.get()).build()));
        BALLOON_BUNCH.set(Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, LivingWind.id("balloon_bunch"),
            net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(com.macatmovie.livingwind.block.entity.BalloonBunchEntity::new, ModBlocks.BALLOON_BUNCH.get()).build()));
        PINWHEEL.set(Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, LivingWind.id("pinwheel"),
            net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(PinwheelBlockEntity::new, ModBlocks.PINWHEEL.get(), ModBlocks.WIND_COMPASS.get(), ModBlocks.ANEMOMETER.get()).build()));
        WINDMILL.set(Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, LivingWind.id("windmill"),
            net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(WindmillBlockEntity::new, ModBlocks.WINDMILL.get(),
                ModBlocks.REDSTONE_WINDMILL.get()).build()));
    }
}
