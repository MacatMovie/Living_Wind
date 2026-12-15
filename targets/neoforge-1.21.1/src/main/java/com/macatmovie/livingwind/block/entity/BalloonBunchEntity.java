package com.macatmovie.livingwind.block.entity;

import com.macatmovie.livingwind.balloon.ConfettiData;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.registry.ModBlockEntities;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class BalloonBunchEntity extends BlockEntity {
    private int[] colors = new int[0];

    public BalloonBunchEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BALLOON_BUNCH.get(), pos, state);
    }

    @Override public void onLoad() {
        super.onLoad();
        liftCount(count());
        if (level instanceof net.minecraft.server.level.ServerLevel server)
            com.macatmovie.livingwind.balloon.BalloonHits.track(server, this, worldPosition);
    }

    private void liftCount(int n) {
        if (level instanceof net.minecraft.server.level.ServerLevel server && com.macatmovie.livingwind.server.SableWindIntegration.lift != null)
            com.macatmovie.livingwind.server.SableWindIntegration.lift.accept(server, worldPosition, n);
    }

    private void untrack() {
        liftCount(0);
        if (level instanceof net.minecraft.server.level.ServerLevel server)
            com.macatmovie.livingwind.balloon.BalloonHits.remove(server, this);
    }
    @Override public void setRemoved() { untrack(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { untrack(); super.onChunkUnloaded(); }

    public int[] colors() { return colors; }
    public void removeBalloon(int index) {
        if (level == null || level.isClientSide || index < 0 || index >= count()) return;
        colors = com.macatmovie.livingwind.balloon.BalloonIds.without(colors, index, this);
        setChanged();
        liftCount(count());
        if (count() == 0) level.removeBlock(worldPosition, false);
        else level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
    public int count() { return colors.length; }
    public int color(int index) { return colors[index] & 0xFFFFFF; }

    public boolean add(int color) { return add(color, new int[0]); }
    public boolean add(int color, int[] filling) {
        if (level == null || level.isClientSide || count() >= WindConfig.BALLOONS_PER_FENCE.get()) return false;
        ConfettiData.add(this, count(), filling);
        colors = com.macatmovie.livingwind.balloon.BalloonIds.append(colors, color);
        setChanged();
        liftCount(count());
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        return true;
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider access) {
        super.loadAdditional(tag, access);
        int[] saved = tag.getIntArray("Colors");
        colors = com.macatmovie.livingwind.balloon.BalloonIds.restore(saved);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider access) {
        super.saveAdditional(tag, access);
        tag.putIntArray("Colors", colors);
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider access) {
        return saveWithoutMetadata(access);
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
