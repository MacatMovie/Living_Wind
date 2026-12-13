package com.macatmovie.livingwind.flag;

import com.macatmovie.livingwind.registry.ModBlockEntities;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FlagEntity extends BlockEntity {
    private int color = 0xFFFFFF;
    private int[] extensions = new int[0];
    private int[] palette;

    private void readExtensions(int[] saved) {
        extensions = java.util.Arrays.copyOf(saved, Math.min(2,saved.length));
        palette = null;
    }

    public int count() { return extensions.length + 1; }

    public void extend(int rgb) {
        if (level == null || level.isClientSide() || count() >= 3) return;
        extensions = java.util.Arrays.copyOf(extensions, count());
        extensions[extensions.length-1] = rgb & 0xFFFFFF;
        palette = null;
        setChanged();
        level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);
    }

    // Render states retain this snapshot until the next extraction.
    public int[] palette() {
        if (palette == null || palette[0] != color()) {
            palette = new int[count()];
            palette[0] = color();
            System.arraycopy(extensions,0,palette,1,extensions.length);
        }
        return palette;
    }

    public FlagEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.FLAG.get(),pos,state); }
    public int color() { return color; }
    public void setColor(int value) {
        color = value & 0xFFFFFF;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider access) {
        super.loadAdditional(tag,access);
        readExtensions(tag.getIntArray("Extensions"));
        color = tag.contains("Color",99) ? tag.getInt("Color") & 0xFFFFFF : 0xFFFFFF;
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider access) {
        super.saveAdditional(tag,access);
        tag.putInt("Color",color);
        tag.putIntArray("Extensions",extensions);
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider access) { return saveWithoutMetadata(access); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
