package com.macatmovie.livingwind.item;

import com.macatmovie.livingwind.balloon.ConfettiData;
import com.macatmovie.livingwind.balloon.PaperPalette;
import com.macatmovie.livingwind.registry.ModInstrumentRecipes;
import com.macatmovie.livingwind.registry.ModItems;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public final class MixConfettiRecipe extends ShapelessRecipe {
    public MixConfettiRecipe() {
        super(new Recipe.CommonInfo(true),new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC,""),
            new net.minecraft.world.item.ItemStackTemplate(ModItems.CONFETTI.get(),2),java.util.List.of(Ingredient.of(ModItems.CONFETTI.get()),Ingredient.of(ModItems.CONFETTI.get())));
    }


    private static ItemStack combine(CraftingInput input) {
        int count = 0;
        int[][] parts = null;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (!stack.is(ModItems.CONFETTI.get()) || count == 9) return ItemStack.EMPTY;
            if (parts == null) parts = new int[9][];
            parts[count++] = ConfettiItem.palette(stack);
        }
        if (count < 2) return ItemStack.EMPTY;
        int[] mix = PaperPalette.mix(parts, count);
        if (mix.length == 1) return ItemStack.EMPTY;
        var result = new ItemStack(ModItems.CONFETTI.get(), count);
        ConfettiData.write(result, mix);
        return result;
    }

    @Override public boolean matches(CraftingInput input, Level level) { return !combine(input).isEmpty(); }
    @Override public ItemStack assemble(CraftingInput input) { return combine(input); }
    @Override public RecipeSerializer<ShapelessRecipe> getSerializer() { return ModInstrumentRecipes.mix_confetti(); }
}
