package com.macatmovie.livingwind.flag;

import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.*;

public final class FlagItem extends BlockItem {
    public FlagItem(FlagBlock block, Properties props) { super(block,props); }
    public static int color(ItemStack stack) {
        var dye = stack.get(DataComponents.DYED_COLOR);
        return dye == null ? 0xFFFFFF : dye.rgb() & 0xFFFFFF;
    }
    public static void color(ItemStack stack,int rgb) {
        if (rgb != 0xFFFFFF) stack.set(DataComponents.DYED_COLOR,new DyedItemColor(rgb,false));
    }
    public static int rgb(DyeColor dye) {
        if (dye == DyeColor.WHITE) return 0xFFFFFF;
        return com.macatmovie.livingwind.item.PinwheelColors.rgb(dye.getId(),0);
    }
    public static DyeColor woolColor(ItemStack stack) {
        int value=color(stack);
        for (DyeColor dye : DyeColor.values()) if (rgb(dye)==value) return dye;
        return DyeColor.WHITE;
    }
    public static boolean untie(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos support) {
        if (!player.isShiftKeyDown() || !player.mayBuild() || player.isSpectator() || !level.mayInteract(player,support)) return false;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            var pos=support.relative(dir);
            var state=level.getBlockState(pos);
            if (!(state.getBlock() instanceof FlagBlock) || state.getValue(FlagBlock.FACE)!=dir || !level.mayInteract(player,pos)) continue;
            if (!level.isClientSide()) level.destroyBlock(pos,!player.isCreative(),player);
            return true;
        }
        return false;
    }
    @Override public InteractionResult useOn(UseOnContext ctx) {
        var level = ctx.getLevel();
        var support = ctx.getClickedPos();
        if (!((FlagBlock)getBlock()).accepts(level.getBlockState(support))) return InteractionResult.PASS;
        Direction side = ctx.getClickedFace();
        if (!side.getAxis().isHorizontal()) side = ctx.getHorizontalDirection().getOpposite();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            var attached = level.getBlockState(support.relative(dir));
            if (!(attached.getBlock() instanceof FlagBlock) || attached.getValue(FlagBlock.FACE) != dir) continue;
            var target = support.relative(dir);
            var player = ctx.getPlayer();
            if (player == null || !player.mayBuild() || player.isSpectator()
                    || !level.mayInteract(player,support) || !level.mayInteract(player,target)
                    || !player.mayUseItemAt(target,dir,ctx.getItemInHand())
                    || !(level.getBlockEntity(target) instanceof FlagEntity flag) || flag.count() >= 3)
                return InteractionResult.FAIL;
            if (!level.isClientSide()) {
                flag.extend(color(ctx.getItemInHand()));
                if (!player.isCreative()) ctx.getItemInHand().shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        var dest = support.relative(side);
        if (!level.getWorldBorder().isWithinBounds(dest) || level.isOutsideBuildHeight(dest)
                || (ctx.getPlayer() != null && (!level.mayInteract(ctx.getPlayer(), dest)
                    || !ctx.getPlayer().mayUseItemAt(dest, side, ctx.getItemInHand())))) return InteractionResult.FAIL;
        var place = BlockPlaceContext.at(new BlockPlaceContext(ctx),dest,side);
        if ((ctx.getPlayer() != null && !level.mayInteract(ctx.getPlayer(), support)) || !level.getBlockState(dest).canBeReplaced(place) || !place.canPlace()) return InteractionResult.FAIL;
        return place(place);
    }
}
