package com.macatmovie.livingwind.item;

import com.macatmovie.livingwind.registry.ModInstrumentRecipes;
import com.macatmovie.livingwind.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;

import java.util.Map;

public final class BalloonDyeRecipe extends ShapedRecipe {
    public BalloonDyeRecipe(CraftingBookCategory category) {
        super("", category, ShapedRecipePattern.of(Map.of(
            'D', Ingredient.of(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c","dyes"))), 'L', Ingredient.of(Items.LEATHER),
            'T', Ingredient.of(Items.LEAD)), "D", "L", "T"), new ItemStack(ModItems.BALLOON.get(), 3), true);
    }

    @Override public ItemStack assemble(CraftingInput input, HolderLookup.Provider access) {
        ItemStack balloons = getResultItem(access).copy();
        BalloonItem.setColor(balloons, CraftingDye.rgb(input.getItem(0)));
        return balloons;
    }

    @Override public RecipeSerializer<?> getSerializer() { return ModInstrumentRecipes.balloon(); }
}
