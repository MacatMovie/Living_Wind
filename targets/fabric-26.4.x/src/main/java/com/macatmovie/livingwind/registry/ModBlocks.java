package com.macatmovie.livingwind.registry;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.block.RedstoneWindVaneBlock;
import com.macatmovie.livingwind.block.WindVaneBlock;
import com.macatmovie.livingwind.block.PinwheelBlock;
import com.macatmovie.livingwind.block.WindmillBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static final RegistryHandle<WindVaneBlock> WIND_VANE = new RegistryHandle<>();
    public static final RegistryHandle<com.macatmovie.livingwind.flag.FlagBlock> FLAG = new RegistryHandle<>();
    public static final RegistryHandle<com.macatmovie.livingwind.block.BalloonBunchBlock> BALLOON_BUNCH = new RegistryHandle<>();
    public static final RegistryHandle<PinwheelBlock> PINWHEEL = new RegistryHandle<>();
    public static final RegistryHandle<PinwheelBlock> WIND_COMPASS = new RegistryHandle<>();
    public static final RegistryHandle<PinwheelBlock> ANEMOMETER = new RegistryHandle<>();
    public static final RegistryHandle<WindVaneBlock> BIRD_WIND_VANE = new RegistryHandle<>();
    public static final RegistryHandle<RedstoneWindVaneBlock> REDSTONE_WIND_VANE = new RegistryHandle<>();
    public static final RegistryHandle<WindmillBlock> WINDMILL = new RegistryHandle<>();
    public static final RegistryHandle<WindmillBlock> REDSTONE_WINDMILL = new RegistryHandle<>();
    private ModBlocks() {}
    public static void register() {
        WIND_VANE.set(Registry.register(BuiltInRegistries.BLOCK, LivingWind.id("wind_vane"),
            new WindVaneBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("wind_vane"))).strength(0.8F).sound(BlockSoundSets.METAL).noOcclusion())));
        FLAG.set(Registry.register(BuiltInRegistries.BLOCK, LivingWind.id("flag"),
            new com.macatmovie.livingwind.flag.FlagBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("flag"))).strength(.15F).noCollision().sound(BlockSoundSets.WOOL).noOcclusion())));
        BALLOON_BUNCH.set(Registry.register(BuiltInRegistries.BLOCK, LivingWind.id("balloon_bunch"),
            new com.macatmovie.livingwind.block.BalloonBunchBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("balloon_bunch"))).strength(.15F).noCollision().sound(BlockSoundSets.WOOL).noOcclusion())));
        PINWHEEL.set(Registry.register(BuiltInRegistries.BLOCK, LivingWind.id("pinwheel"),
            new PinwheelBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("pinwheel"))).strength(0.4F).sound(BlockSoundSets.WOOD).noOcclusion())));
        ANEMOMETER.set(Registry.register(BuiltInRegistries.BLOCK, LivingWind.id("anemometer"),
            new PinwheelBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("anemometer"))).strength(0.4F).sound(BlockSoundSets.WOOD).noOcclusion(), 2)));
        WIND_COMPASS.set(Registry.register(BuiltInRegistries.BLOCK, LivingWind.id("wind_compass"),
            new PinwheelBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("wind_compass"))).strength(0.4F).sound(BlockSoundSets.WOOD).noOcclusion(), 1)));
        BIRD_WIND_VANE.set(Registry.register(BuiltInRegistries.BLOCK, LivingWind.id("bird_wind_vane"),
            new WindVaneBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("bird_wind_vane"))).strength(0.8F).sound(BlockSoundSets.METAL).noOcclusion())));
        REDSTONE_WIND_VANE.set(Registry.register(BuiltInRegistries.BLOCK, LivingWind.id("redstone_wind_vane"),
            new RedstoneWindVaneBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("redstone_wind_vane"))).strength(1.0F).sound(BlockSoundSets.METAL).noOcclusion())));
        WINDMILL.set(Registry.register(BuiltInRegistries.BLOCK, LivingWind.id("windmill"),
            new WindmillBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("windmill"))).strength(1.0F).sound(BlockSoundSets.METAL).noOcclusion(), false)));
        REDSTONE_WINDMILL.set(Registry.register(BuiltInRegistries.BLOCK, LivingWind.id("redstone_windmill"),
            new WindmillBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("redstone_windmill"))).strength(1.0F).sound(BlockSoundSets.METAL).noOcclusion(), true)));
    }
}
