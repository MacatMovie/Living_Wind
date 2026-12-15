package com.macatmovie.livingwind.item;

import com.macatmovie.livingwind.registry.ModInstrumentRecipes;
import com.macatmovie.livingwind.registry.ModItems;

import net.minecraft.core.NonNullList;

import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;


public final class ConfettiRecipe extends ShapelessRecipe {
    public ConfettiRecipe(net.minecraft.resources.ResourceLocation id,CraftingBookCategory category) {
        super(id,"", category, new ItemStack(ModItems.CONFETTI.get(), 8), NonNullList.of(Ingredient.EMPTY,
                Ingredient.of(Items.PAPER), PinwheelDyeRecipe.tetherDyes(), Ingredient.of(Items.SHEARS)));
    }

    @Override public ItemStack assemble(net.minecraft.world.inventory.CraftingContainer input, net.minecraft.core.RegistryAccess access) {
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack dye = input.getItem(i);
            if (!dye.isEmpty() && !dye.is(Items.PAPER) && !dye.is(Items.SHEARS)) {
                ItemStack result = new ItemStack(ModItems.CONFETTI.get(),8);
                BalloonItem.setColor(result, BalloonDyeRecipe.rgb(dye));
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override public NonNullList<ItemStack> getRemainingItems(net.minecraft.world.inventory.CraftingContainer input) {
        var result = NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack tool = input.getItem(i);
            if (!tool.is(Items.SHEARS)) continue;
            var copy=tool.copy();copy.setCount(1);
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
