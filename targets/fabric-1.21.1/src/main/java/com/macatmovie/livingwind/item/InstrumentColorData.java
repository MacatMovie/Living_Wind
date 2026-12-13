package com.macatmovie.livingwind.item;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
public final class InstrumentColorData {
    private InstrumentColorData(){}
    public static int read(ItemStack stack){CustomData data=stack.get(DataComponents.CUSTOM_DATA);return data==null?-1:readTag(data.copyTag());}
    public static void write(ItemStack stack,int colors){if(colors>=0) stack.set(DataComponents.CUSTOM_DATA,component(colors));}
    public static int readTag(CompoundTag tag){return PinwheelColors.valid(tag.contains(PinwheelColors.KEY,99)?tag.getInt(PinwheelColors.KEY):-1);}
    public static CompoundTag tag(int colors){CompoundTag tag=new CompoundTag();if(colors>=0)tag.putInt(PinwheelColors.KEY,colors);return tag;}
    public static CustomData component(int colors){return CustomData.of(tag(colors));}
}
