package com.macatmovie.livingwind.item;

import com.macatmovie.livingwind.kite.KiteItem;
import com.macatmovie.livingwind.registry.ModInstrumentRecipes;
import com.macatmovie.livingwind.registry.ModItems;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.common.Tags;

public final class KiteDyeRecipe extends ShapedRecipe {
    public KiteDyeRecipe(CraftingBookCategory category) {
        super("", category, ShapedRecipePattern.of(Map.of(
            'D', Ingredient.of(Tags.Items.DYES), 'S', Ingredient.of(Items.STICK),
            'L', Ingredient.of(Items.LEATHER), 'T', Ingredient.of(Items.LEAD)),
            "DSD", "LSL", " DT"), new ItemStack(ModItems.KITE.get()), true);
    }

    @Override public ItemStack assemble(CraftingInput input, HolderLookup.Provider access) {
        ItemStack kite = getResultItem(access).copy();
        KiteItem.setColors(kite, CraftingDye.rgb(input.getItem(0)),
            CraftingDye.rgb(input.getItem(2)), CraftingDye.rgb(input.getItem(7)));
        return kite;
    }

    @Override public RecipeSerializer<?> getSerializer() { return ModInstrumentRecipes.KITE_DYE.get(); }
}
