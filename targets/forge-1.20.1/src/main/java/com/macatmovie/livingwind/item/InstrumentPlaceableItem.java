package com.macatmovie.livingwind.item;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import com.macatmovie.livingwind.block.PinwheelBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
public final class InstrumentPlaceableItem extends InstrumentBlockItem {
    public InstrumentPlaceableItem(Block block,Properties properties){super(block,properties);}
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level level, java.util.List<net.minecraft.network.chat.Component> lines, TooltipFlag flag){
        int kind=((PinwheelBlock)getBlock()).kind();
        if(kind!=0) lines.add(Component.translatable(kind==1?"instrument.livingwind.tooltip.direction":"instrument.livingwind.tooltip.strength").withStyle(ChatFormatting.GRAY));
    }
}
