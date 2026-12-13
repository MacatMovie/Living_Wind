package com.macatmovie.livingwind.flag;
import com.macatmovie.livingwind.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FlagEntity extends BlockEntity {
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
    // Older flags only have a vanilla block-state color.
    private int baseColor = -1;
    public int color() {
        return baseColor < 0 ? FlagItem.rgb(getBlockState().getValue(FlagBlock.COLOR)) : baseColor;
    }
    public void setColor(int rgb) {
        baseColor = rgb & 0xFFFFFF;
        palette = null;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),2);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider access) {
        super.loadAdditional(tag, access);
        int[] saved = tag.getIntArray("Extensions");
        baseColor = tag.contains("Color",99) ? tag.getInt("Color") : -1;
        readExtensions(saved);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider access) {
        super.saveAdditional(tag, access);
        if (baseColor >= 0) tag.putInt("Color",baseColor);
        tag.putIntArray("Extensions",extensions);
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider access) {
        return saveWithoutMetadata(access);
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
