package com.macatmovie.livingwind.registry;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.block.WindVaneBlock;
import com.macatmovie.livingwind.block.PinwheelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, LivingWind.MOD_ID);
    public static final RegistryObject<WindVaneBlock> WIND_VANE = BLOCKS.register("wind_vane", () ->
        new WindVaneBlock(BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<com.macatmovie.livingwind.flag.FlagBlock> FLAG = BLOCKS.register("flag", () ->
        new com.macatmovie.livingwind.flag.FlagBlock(BlockBehaviour.Properties.of().strength(.15F).noCollission().sound(SoundType.WOOL).noOcclusion()));
    public static final RegistryObject<com.macatmovie.livingwind.block.BalloonBunchBlock> BALLOON_BUNCH = BLOCKS.register("balloon_bunch", () ->
        new com.macatmovie.livingwind.block.BalloonBunchBlock(BlockBehaviour.Properties.of().strength(.15F).noCollission().sound(SoundType.WOOL).noOcclusion()));
    public static final RegistryObject<PinwheelBlock> PINWHEEL = BLOCKS.register("pinwheel", () ->
        new PinwheelBlock(BlockBehaviour.Properties.of().strength(0.4F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<PinwheelBlock> ANEMOMETER = BLOCKS.register("anemometer", () ->
        new PinwheelBlock(BlockBehaviour.Properties.of().strength(0.4F).sound(SoundType.WOOD).noOcclusion(), 2));
    public static final RegistryObject<PinwheelBlock> WIND_COMPASS = BLOCKS.register("wind_compass", () ->
        new PinwheelBlock(BlockBehaviour.Properties.of().strength(0.4F).sound(SoundType.WOOD).noOcclusion(), 1));
    public static final RegistryObject<WindVaneBlock> BIRD_WIND_VANE = BLOCKS.register("bird_wind_vane", () ->
        new WindVaneBlock(BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<com.macatmovie.livingwind.block.RedstoneWindVaneBlock> REDSTONE_WIND_VANE = BLOCKS.register("redstone_wind_vane", () ->
        new com.macatmovie.livingwind.block.RedstoneWindVaneBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<com.macatmovie.livingwind.block.WindmillBlock> WINDMILL = BLOCKS.register("windmill", () ->
        new com.macatmovie.livingwind.block.WindmillBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.METAL).noOcclusion(), false));
    public static final RegistryObject<com.macatmovie.livingwind.block.WindmillBlock> REDSTONE_WINDMILL = BLOCKS.register("redstone_windmill", () ->
        new com.macatmovie.livingwind.block.WindmillBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.METAL).noOcclusion(), true));
    private ModBlocks() {}
    public static void register(IEventBus bus) { BLOCKS.register(bus); }
}
