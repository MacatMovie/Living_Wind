package com.macatmovie.livingwind.item;

import com.macatmovie.livingwind.registry.ModInstrumentRecipes;
import com.macatmovie.livingwind.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;


public final class ConfettiRecipe extends ShapelessRecipe {
    public ConfettiRecipe(CraftingBookCategory category) {
        super("", category, new ItemStack(ModItems.CONFETTI.get(), 8), NonNullList.of(Ingredient.EMPTY,
                Ingredient.of(Items.PAPER), Ingredient.of(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c","dyes"))), Ingredient.of(Items.SHEARS)));
    }

    @Override public ItemStack assemble(CraftingInput input, HolderLookup.Provider access) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack dye = input.getItem(i);
            if (Ingredient.of(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c","dyes"))).test(dye)) {
                ItemStack result = new ItemStack(ModItems.CONFETTI.get(),8);
                BalloonItem.setColor(result, CraftingDye.rgb(dye));
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var result = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            ItemStack tool = input.getItem(i);
            if (!tool.is(Items.SHEARS)) continue;
            var copy = tool.copyWithCount(1);
            if (copy.isDamageableItem()) {
                int damage = copy.getDamageValue() + 1;
                if (damage >= copy.getMaxDamage()) break;
                copy.setDamageValue(damage);
            }
            result.set(i, copy);
            break;
        }
        return result;
    }

    @Override public RecipeSerializer<?> getSerializer() { return ModInstrumentRecipes.confetti(); }
}
