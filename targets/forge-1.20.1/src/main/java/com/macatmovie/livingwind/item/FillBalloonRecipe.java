package com.macatmovie.livingwind.item;

import com.macatmovie.livingwind.balloon.ConfettiData;
import com.macatmovie.livingwind.registry.ModInstrumentRecipes;
import com.macatmovie.livingwind.registry.ModItems;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public final class FillBalloonRecipe extends ShapelessRecipe {
    public FillBalloonRecipe(net.minecraft.resources.ResourceLocation id,CraftingBookCategory category) {
        super(id,"", category, example(), NonNullList.of(Ingredient.EMPTY,
                Ingredient.of(ModItems.BALLOON.get()), Ingredient.of(ModItems.CONFETTI.get())));
    }

    private static ItemStack example() {
        var stack = new ItemStack(ModItems.BALLOON.get());
        ConfettiData.write(stack, new int[]{BalloonItem.DEFAULT_RGB});
        return stack;
    }

    private static ItemStack balloon(net.minecraft.world.inventory.CraftingContainer input) {
        ItemStack balloon = ItemStack.EMPTY;
        int pieces = 0;
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(ModItems.CONFETTI.get())) pieces++;
            else if (stack.is(ModItems.BALLOON.get()) && balloon.isEmpty()) balloon = stack;
            else return ItemStack.EMPTY;
        }
        if (pieces == 0 || balloon.isEmpty() || pieces + com.macatmovie.livingwind.balloon.PaperPalette.portions(ConfettiData.read(balloon)) > ConfettiData.CAPACITY)
            return ItemStack.EMPTY;
        return balloon;
    }

    @Override public boolean matches(net.minecraft.world.inventory.CraftingContainer input, Level level) { return !balloon(input).isEmpty(); }

    @Override public ItemStack assemble(net.minecraft.world.inventory.CraftingContainer input, net.minecraft.core.RegistryAccess access) {
        ItemStack base = balloon(input);
        if (base.isEmpty()) return ItemStack.EMPTY;
        var result=base.copy();result.setCount(1);
        int[] old = ConfettiData.read(base);
        int[] colors = java.util.Arrays.copyOf(old, ConfettiData.MAX_VALUES);
        int count = old.length;
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.is(ModItems.CONFETTI.get())) {
                int[] portion = ConfettiItem.palette(stack);
                System.arraycopy(portion, 0, colors, count, portion.length);
                count += portion.length;
            }
        }
        ConfettiData.write(result, java.util.Arrays.copyOf(colors, count));
        return result;
    }

    @Override public RecipeSerializer<?> getSerializer() { return ModInstrumentRecipes.fill_balloon(); }
}
