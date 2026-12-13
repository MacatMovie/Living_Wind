package com.macatmovie.livingwind.client.instrument;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
public record InstrumentFrameProperty() implements RangeSelectItemModelProperty {
    public static final MapCodec<InstrumentFrameProperty> CODEC=MapCodec.unit(new InstrumentFrameProperty());
    @Override public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        return InstrumentClient.modelFrame(stack,level,owner instanceof Entity entity ? entity : null);
    }
    @Override public MapCodec<InstrumentFrameProperty> type(){return CODEC;}
}
