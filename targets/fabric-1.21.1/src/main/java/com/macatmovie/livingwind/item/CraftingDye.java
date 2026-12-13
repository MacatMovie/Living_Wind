package com.macatmovie.livingwind.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

final class CraftingDye {
    private CraftingDye() {}

    static int rgb(ItemStack stack) {
        var explicit = stack.get(DataComponents.DYED_COLOR);
        if (explicit != null) return explicit.rgb();
        var key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        int id = PinwheelColors.depotId(key.getNamespace(), key.getPath());
        if (id < 0) {
            DyeColor color = stack.getItem() instanceof net.minecraft.world.item.DyeItem dye ? dye.getDyeColor() : null;
            if (color == null) return 0xFFFFFF;
            id = color.getId();
        }
        return PinwheelColors.rgb(PinwheelColors.pack(id, id, id, id), 0);
    }

}
