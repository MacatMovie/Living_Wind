package com.macatmovie.livingwind.block;
import com.macatmovie.livingwind.balloon.ConfettiData;

import com.macatmovie.livingwind.block.entity.BalloonBunchEntity;
import com.macatmovie.livingwind.item.BalloonItem;
import com.macatmovie.livingwind.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.*;

public final class BalloonBunchBlock extends Block implements EntityBlock {
    private static final VoxelShape TIE = Block.box(6.5, 0, 6.5, 9.5, 7, 9.5);

    public BalloonBunchBlock(Properties properties) { super(properties); }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BalloonBunchEntity(pos, state);
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return TIE;
    }

    @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return com.macatmovie.livingwind.balloon.TetherSettings.canTie(level.getBlockState(pos.below()), level.isClientSide());
    }

    @Override public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos neighborPos, BlockState neighbor, net.minecraft.util.RandomSource random) {
        if (side == Direction.DOWN && !canSurvive(state,level,pos)) ticks.scheduleTick(pos,this,1);
        return super.updateShape(state,level,ticks,pos,side,neighborPos,neighbor,random);
    }
    @Override public void tick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (canSurvive(state, level, pos)) return;
        if (level.getBlockEntity(pos) instanceof BalloonBunchEntity bunch && bunch.count() > 0
                && com.macatmovie.livingwind.balloon.LooseBalloons.release(level,
                    net.minecraft.world.phys.Vec3.atBottomCenterOf(pos), bunch.colors(),ConfettiData.pockets(bunch))) {
            level.removeBlock(pos, false);
        } else level.destroyBlock(pos, true);
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof BalloonBunchEntity bunch) { if(bunch.add(BalloonItem.color(stack))) ConfettiData.add(bunch,bunch.count()-1,ConfettiData.read(stack)); }
    }

    @Override public List<ItemStack> getDrops(BlockState state, LootParams.Builder loot) {
        List<ItemStack> drops = new ArrayList<>();
        if (loot.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof BalloonBunchEntity bunch) {
            for (int i = 0; i < bunch.count(); i++) {
                ItemStack stack = new ItemStack(ModItems.BALLOON.get());
                BalloonItem.setColor(stack, bunch.color(i));
                ConfettiData.write(stack,ConfettiData.at(bunch,i)); drops.add(stack);
            }
        }
        return drops;
    }
}
