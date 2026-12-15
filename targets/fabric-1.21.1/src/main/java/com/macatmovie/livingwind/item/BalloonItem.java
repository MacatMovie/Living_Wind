package com.macatmovie.livingwind.item;
import com.macatmovie.livingwind.balloon.ConfettiData;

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

    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context,
            java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        int[] fill = ConfettiData.read(stack);
        if (fill.length == 0) return;
        int count = com.macatmovie.livingwind.balloon.PaperPalette.portions(fill);
        var line = net.minecraft.network.chat.Component.translatable("item.livingwind.confetti")
                .withStyle(net.minecraft.ChatFormatting.GRAY).append(" " + count + "/" + ConfettiData.CAPACITY);
        for (int i = 0; i < fill.length;) {
            int n = com.macatmovie.livingwind.balloon.PaperPalette.width(fill, i);
            line.append(" ").append(ConfettiItem.swatches(java.util.Arrays.copyOfRange(fill, i, i + Math.min(n, 3))));
            if (n > 3) line.append("+");
            i += n;
        }
        lines.add(line);
    }

    private InteractionResult releaseLoose(UseOnContext context) {
        var level = context.getLevel();
        var face = context.getClickedFace();
        var target = context.getClickedPos().relative(face);
        var player = context.getPlayer();
        var stack = context.getItemInHand();
        if (player == null || !level.getWorldBorder().isWithinBounds(target) || level.isOutsideBuildHeight(target)
                || !level.mayInteract(player, context.getClickedPos()) || !level.mayInteract(player, target)
                || !player.mayUseItemAt(target, face, stack)) return InteractionResult.FAIL;
        var point = context.getClickLocation().add(face.getStepX() * .34,
                face == Direction.DOWN ? -1.60 : face == Direction.UP ? .01 : -Math.min(.28, context.getClickLocation().y - context.getClickedPos().getY() - .01), face.getStepZ() * .34);
        var bounds = new net.minecraft.world.phys.AABB(point.x-.24, point.y, point.z-.24,
                point.x+.24, point.y+1.59, point.z+.24);
        if (level.getBlockCollisions(null, bounds).iterator().hasNext()) return InteractionResult.FAIL;
        if (level instanceof net.minecraft.server.level.ServerLevel server) {
            var pockets = new net.minecraft.nbt.CompoundTag();
            int[] fill = ConfettiData.read(stack);
            if (fill.length > 0) pockets.putIntArray("0", fill);
            if (!com.macatmovie.livingwind.balloon.LooseBalloons.release(server, point,
                    new int[]{color(stack)}, pockets.isEmpty() ? null : pockets)) return InteractionResult.FAIL;
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        if (com.macatmovie.livingwind.balloon.TetherSettings.canTie(level.getBlockState(pos), level.isClientSide())) pos = pos.above();
        else if (!level.getBlockState(pos).is(getBlock())) return releaseLoose(context);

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
                ConfettiData.add(bunch,bunch.count()-1,ConfettiData.read(stack));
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
