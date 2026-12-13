package com.macatmovie.livingwind.block.entity;
import com.macatmovie.livingwind.item.PinwheelColors;
import com.macatmovie.livingwind.item.InstrumentColorData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
public abstract class InstrumentEntityPlatform extends BlockEntity {
    public int colors=PinwheelColors.DEFAULT;
    protected InstrumentEntityPlatform(BlockEntityType<?> type,BlockPos pos,BlockState state){super(type,pos,state);}
    @Override public void load(CompoundTag tag){super.load(tag);colors=PinwheelColors.valid(InstrumentColorData.readTag(tag));}
    @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);if(colors>=0)tag.putInt(PinwheelColors.KEY,colors);}
    @Override public CompoundTag getUpdateTag(){return InstrumentColorData.tag(colors);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
}
