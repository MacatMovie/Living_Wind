package com.macatmovie.livingwind.item;

import com.macatmovie.livingwind.registry.ModInstrumentRecipes;
import com.macatmovie.livingwind.registry.ModItems;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;


public final class ConfettiRecipe extends ShapelessRecipe {
    public ConfettiRecipe() {
        super(new Recipe.CommonInfo(true),new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC,""),
            new net.minecraft.world.item.ItemStackTemplate(ModItems.CONFETTI.get(),8),java.util.List.of(Ingredient.of(Items.PAPER),PinwheelDyeRecipe.tetherDyes(),Ingredient.of(Items.SHEARS)));
    }

    @Override public boolean matches(CraftingInput input,net.minecraft.world.level.Level level) {
        int p=0,d=0,h=0;
        for(int i=0;i<input.size();i++) {
            var v=input.getItem(i);
            if(v.isEmpty())continue;
            if(v.is(Items.PAPER))p++;else if(v.is(Items.SHEARS))h++;
            else if(PinwheelDyeRecipe.dye(v)>=0)d++;else return false;
        }
        return p==1 && d==1 && h==1;
    }
    @Override public ItemStack assemble(CraftingInput input) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack dye = input.getItem(i);
            if (PinwheelDyeRecipe.dye(dye)>=0) {
                ItemStack result = new ItemStack(ModItems.CONFETTI.get(),8);
                BalloonItem.setColor(result, BalloonDyeRecipe.rgb(dye));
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

    @Override public RecipeSerializer<ShapelessRecipe> getSerializer() { return ModInstrumentRecipes.confetti(); }
}
