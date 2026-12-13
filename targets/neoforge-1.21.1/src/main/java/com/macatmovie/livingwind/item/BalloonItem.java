package com.macatmovie.livingwind.item;

import com.macatmovie.livingwind.block.entity.BalloonBunchEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

public final class BalloonItem extends BlockItem {
    public static final int DEFAULT_RGB = 0xB02E26;

    public BalloonItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static int color(ItemStack stack) {
        var dye = stack.get(DataComponents.DYED_COLOR);
        return dye == null ? DEFAULT_RGB : dye.rgb() & 0xFFFFFF;
    }

    public static void setColor(ItemStack stack, int rgb) {
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb, false));
    }

    @Override public String getDescriptionId() {
        return "item.livingwind.balloon";
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        if (com.macatmovie.livingwind.balloon.TetherSettings.canTie(level.getBlockState(pos), level.isClientSide())) pos = pos.above();
        else if (!level.getBlockState(pos).is(getBlock())) return InteractionResult.PASS;

        var player = context.getPlayer();
        var stack = context.getItemInHand();
        if (!level.getWorldBorder().isWithinBounds(pos) || level.isOutsideBuildHeight(pos)
                || (player != null && (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, stack)))) {
            return InteractionResult.FAIL;
        }
        if (level.getBlockEntity(pos) instanceof BalloonBunchEntity bunch) {
            if (!level.isClientSide) {
                if (!bunch.add(color(stack))) {
                    if (player != null) player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable("message.livingwind.balloon_fence_full"), true);
                    return InteractionResult.FAIL;
                }
                stack.consume(1, player);
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.LEASH_KNOT_PLACE,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.45F, 1.15F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isEmptyBlock(pos)) return InteractionResult.FAIL;
        return place(BlockPlaceContext.at(new BlockPlaceContext(context), pos, Direction.UP));
    }
}
