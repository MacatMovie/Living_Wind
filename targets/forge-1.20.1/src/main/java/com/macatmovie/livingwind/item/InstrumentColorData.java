package com.macatmovie.livingwind.item;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
public final class InstrumentColorData {
    private InstrumentColorData(){}
    public static int read(ItemStack stack){CompoundTag tag=stack.getTagElement("BlockEntityTag");return tag!=null&&tag.contains(PinwheelColors.KEY,99)?PinwheelColors.valid(tag.getInt(PinwheelColors.KEY)):-1;}
    public static void write(ItemStack stack,int colors){if(colors>=0) stack.getOrCreateTagElement("BlockEntityTag").putInt(PinwheelColors.KEY,colors);}
    public static int readTag(CompoundTag tag){return PinwheelColors.valid(tag.contains(PinwheelColors.KEY,99)?tag.getInt(PinwheelColors.KEY):-1);}
    public static CompoundTag tag(int colors){CompoundTag tag=new CompoundTag();if(colors>=0)tag.putInt(PinwheelColors.KEY,colors);return tag;}
}
