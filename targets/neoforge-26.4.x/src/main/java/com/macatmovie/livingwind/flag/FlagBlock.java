package com.macatmovie.livingwind.flag;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.*;

public final class FlagBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACE = BlockStateProperties.HORIZONTAL_FACING;
    private static final net.minecraft.tags.TagKey<Block> POSTS = net.minecraft.tags.TagKey.create(
        net.minecraft.core.registries.Registries.BLOCK, LivingWind.id("flag_posts"));
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.item.DyeColor> COLOR =
        net.minecraft.world.level.block.state.properties.EnumProperty.create("color", net.minecraft.world.item.DyeColor.class);
    public FlagBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACE, Direction.NORTH).setValue(COLOR,net.minecraft.world.item.DyeColor.WHITE));
    }
    public boolean accepts(BlockState support) {
        return support.is(POSTS) || support.is(BlockTags.WALLS);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) { builder.add(FACE,COLOR); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction face = ctx.getClickedFace();
        return face.getAxis().isHorizontal() ? defaultBlockState().setValue(FACE, face).setValue(COLOR,FlagItem.woolColor(ctx.getItemInHand())) : null;
    }
    @Override public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        return accepts(world.getBlockState(pos.relative(state.getValue(FACE).getOpposite())));
    }
    @Override public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side,
                                           BlockPos neighborPos, BlockState neighbor, net.minecraft.util.RandomSource random) {
        if (side == state.getValue(FACE).getOpposite() && !accepts(neighbor)) ticks.scheduleTick(pos,this,1);
        return super.updateShape(state,level,ticks,pos,side,neighborPos,neighbor,random);
    }
    @Override public void tick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!canSurvive(state,level,pos)) level.destroyBlock(pos,true);
    }
    @Override public BlockState rotate(BlockState state, Rotation rot) { return state.setValue(FACE,rot.rotate(state.getValue(FACE))); }
    @Override public BlockState mirror(BlockState state, Mirror mirror) { return rotate(state,mirror.getRotation(state.getValue(FACE))); }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new FlagEntity(pos,state); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                                      net.minecraft.world.entity.LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level,pos,state,placer,stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FlagEntity flag)
            flag.setColor(FlagItem.color(stack));
    }
    @Override public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder loot) {
        var entity = loot.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY);
        int[] colors = entity instanceof FlagEntity flag ? flag.palette() : new int[]{FlagItem.rgb(state.getValue(COLOR))};
        var drops = new java.util.ArrayList<ItemStack>(colors.length);
        for (int rgb : colors) {
            ItemStack stack = new ItemStack(asItem());
            FlagItem.color(stack,rgb & 0xFFFFFF);
            drops.add(stack);
        }
        return drops;
    }
}
