package com.macatmovie.livingwind.registry;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.block.WindVaneBlock;
import com.macatmovie.livingwind.block.PinwheelBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, LivingWind.MOD_ID);
    public static final DeferredHolder<Block, WindVaneBlock> WIND_VANE = BLOCKS.register("wind_vane", id ->
        new WindVaneBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id)).strength(0.8F).sound(BlockSoundSets.METAL).noOcclusion()));
    public static final DeferredHolder<Block, com.macatmovie.livingwind.flag.FlagBlock> FLAG = BLOCKS.register("flag", id ->
        new com.macatmovie.livingwind.flag.FlagBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id)).strength(.15F).noCollision().sound(BlockSoundSets.WOOL).noOcclusion()));
    public static final DeferredHolder<Block, com.macatmovie.livingwind.block.BalloonBunchBlock> BALLOON_BUNCH = BLOCKS.register("balloon_bunch", id ->
        new com.macatmovie.livingwind.block.BalloonBunchBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id)).strength(.15F).noCollision().sound(BlockSoundSets.WOOL).noOcclusion()));
    public static final DeferredHolder<Block, PinwheelBlock> PINWHEEL = BLOCKS.register("pinwheel", id ->
        new PinwheelBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id)).strength(0.4F).sound(BlockSoundSets.WOOD).noOcclusion()));
    public static final DeferredHolder<Block, PinwheelBlock> ANEMOMETER = BLOCKS.register("anemometer", id ->
        new PinwheelBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id)).strength(0.4F).sound(BlockSoundSets.WOOD).noOcclusion(), 2));
    public static final DeferredHolder<Block, PinwheelBlock> WIND_COMPASS = BLOCKS.register("wind_compass", id ->
        new PinwheelBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id)).strength(0.4F).sound(BlockSoundSets.WOOD).noOcclusion(), 1));
    public static final DeferredHolder<Block, WindVaneBlock> BIRD_WIND_VANE = BLOCKS.register("bird_wind_vane", id ->
        new WindVaneBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id)).strength(0.8F).sound(BlockSoundSets.METAL).noOcclusion()));
    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, com.macatmovie.livingwind.block.RedstoneWindVaneBlock> REDSTONE_WIND_VANE = BLOCKS.register("redstone_wind_vane", id ->
        new com.macatmovie.livingwind.block.RedstoneWindVaneBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id)).strength(1.0F).sound(BlockSoundSets.METAL).noOcclusion()));
    public static final DeferredHolder<Block, com.macatmovie.livingwind.block.WindmillBlock> WINDMILL = BLOCKS.register("windmill", id ->
        new com.macatmovie.livingwind.block.WindmillBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id)).strength(1.0F).sound(BlockSoundSets.METAL).noOcclusion(), false));
    public static final DeferredHolder<Block, com.macatmovie.livingwind.block.WindmillBlock> REDSTONE_WINDMILL = BLOCKS.register("redstone_windmill", id ->
        new com.macatmovie.livingwind.block.WindmillBlock(BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id)).strength(1.0F).sound(BlockSoundSets.METAL).noOcclusion(), true));
    private ModBlocks() {}
    public static void register(IEventBus bus) { BLOCKS.register(bus); }
}
