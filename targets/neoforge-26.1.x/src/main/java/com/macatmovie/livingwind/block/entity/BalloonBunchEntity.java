package com.macatmovie.livingwind.block.entity;
import com.macatmovie.livingwind.balloon.ConfettiData;

import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.registry.ModBlockEntities;
import java.util.Arrays;
import net.minecraft.core.BlockPos;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class BalloonBunchEntity extends BlockEntity implements ConfettiData.Holder {
    private CompoundTag paper;
    public CompoundTag paper(){return paper;}
    public void paper(CompoundTag value){paper=value;}
    private int[] colors = new int[0];

    // Client level references must not keep chunks or previous worlds alive.
    private static final java.util.Set<BalloonBunchEntity> clientBunches =
        java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    public static Iterable<BalloonBunchEntity> clientBunches() { return clientBunches; }

    public BalloonBunchEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BALLOON_BUNCH.get(), pos, state);
    }

    public int[] colors() { return colors; }
    public void removeBalloon(int index) {
        if (level == null || level.isClientSide() || index < 0 || index >= count()) return;
        colors = com.macatmovie.livingwind.balloon.BalloonIds.without(colors,index,this);
        setChanged();
        if (count() == 0) level.removeBlock(worldPosition, false);
        else level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
    public int count() { return colors.length; }
    public int color(int index) { return colors[index] & 0xFFFFFF; }

    public boolean add(int color) {
        if (level == null || level.isClientSide() || count() >= WindConfig.BALLOONS_PER_FENCE.get()) return false;
        colors = com.macatmovie.livingwind.balloon.BalloonIds.append(colors, color);
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        return true;
    }

    @Override protected void loadAdditional(net.minecraft.world.level.storage.ValueInput tag) {
        super.loadAdditional(tag);
        ConfettiData.load(this,tag.getIntArray("LivingWindPaper").orElse(new int[0])); int[] saved = tag.getIntArray("Colors").orElseGet(()->new int[0]);
        colors = com.macatmovie.livingwind.balloon.BalloonIds.restore(saved);
    }

    @Override protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput tag) {
        super.saveAdditional(tag);
        tag.putIntArray("Colors", colors); if(paper!=null)tag.putIntArray("LivingWindPaper",ConfettiData.save(this,colors.length));
    }

    @Override public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider access) {
        return saveWithoutMetadata(access);
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override public void setLevel(net.minecraft.world.level.Level world) {
        super.setLevel(world);
        if (world.isClientSide()) clientBunches.add(this);
        if(world instanceof net.minecraft.server.level.ServerLevel server)
            com.macatmovie.livingwind.balloon.BalloonHits.track(server,this);
    }
    @Override public void setRemoved() {
        if(level instanceof net.minecraft.server.level.ServerLevel server)
            com.macatmovie.livingwind.balloon.BalloonHits.remove(server,this);
        super.setRemoved();
    }
}
