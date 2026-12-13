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
    @Override protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries){super.loadAdditional(tag,registries);colors=PinwheelColors.valid(InstrumentColorData.readTag(tag));}
    @Override protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries){super.saveAdditional(tag,registries);if(colors>=0)tag.putInt(PinwheelColors.KEY,colors);}
    @Override public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries){return InstrumentColorData.tag(colors);}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
    @Override protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        var data=input.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if(data!=null) colors=InstrumentColorData.readTag(data.copyTag());
    }
    @Override protected void collectImplicitComponents(net.minecraft.core.component.DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if(colors>=0) builder.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,InstrumentColorData.component(colors));
    }
}
