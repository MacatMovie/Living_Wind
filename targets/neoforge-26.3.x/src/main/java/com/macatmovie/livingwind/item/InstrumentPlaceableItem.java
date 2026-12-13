package com.macatmovie.livingwind.item;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import com.macatmovie.livingwind.block.PinwheelBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
public final class InstrumentPlaceableItem extends BlockItem {
    public InstrumentPlaceableItem(Block block,Properties properties){super(block,properties);}
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> lines, TooltipFlag flag){
        int kind=((PinwheelBlock)getBlock()).kind();
        if(kind!=0) lines.accept(Component.translatable(kind==1?"instrument.livingwind.tooltip.direction":"instrument.livingwind.tooltip.strength").withStyle(ChatFormatting.GRAY));
    }
}
