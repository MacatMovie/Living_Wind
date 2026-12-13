package com.macatmovie.livingwind.flag;

import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import com.macatmovie.livingwind.registry.*;

public final class FlagRecipe extends ShapedRecipe {
    public FlagRecipe(ResourceLocation id,CraftingBookCategory category) {
        super(id,"",category,2,3,ingredients(id),result(id),true);
    }
    private static String color(ResourceLocation id){return id.getPath().substring(id.getPath().indexOf('/')+1);}
    private static int depot(ResourceLocation id) {
        return com.macatmovie.livingwind.item.PinwheelColors.depotId("dye_depot",color(id)+"_dye");
    }
    private static NonNullList<Ingredient> ingredients(ResourceLocation id) {
        Ingredient wool=Ingredient.of(BuiltInRegistries.ITEM.get(new ResourceLocation(depot(id) >= 0 ? "dye_depot" : "minecraft",color(id)+"_wool")));
        Ingredient empty=Ingredient.EMPTY;
        return NonNullList.of(empty,wool,empty,wool,wool,wool,empty);
    }
    private static ItemStack result(ResourceLocation id){
        ItemStack stack=new ItemStack(ModItems.FLAG.get(),4);
        int depot = depot(id);
        if (depot >= 0) {
            int packed = com.macatmovie.livingwind.item.PinwheelColors.pack(depot,0,0,0);
            FlagItem.color(stack,com.macatmovie.livingwind.item.PinwheelColors.rgb(packed,0));
            return stack;
        }
        DyeColor dye=DyeColor.byName(color(id),DyeColor.WHITE);
        if(dye!=DyeColor.WHITE)stack.getOrCreateTagElement("display").putInt("color",FlagItem.rgb(dye));
        return stack;
    }
    @Override public RecipeSerializer<?> getSerializer(){return ModInstrumentRecipes.flag();}
}
