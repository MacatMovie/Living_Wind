package com.macatmovie.livingwind.item;
import com.macatmovie.livingwind.registry.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
public final class KiteDyeRecipe extends ShapedRecipe {
    public KiteDyeRecipe() { super(new Recipe.CommonInfo(true), new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC,""),
        ShapedRecipePattern.of(java.util.Map.of('D',PinwheelDyeRecipe.tetherDyes(),'L',Ingredient.of(Items.LEATHER),'T',Ingredient.of(Items.LEAD),'S',Ingredient.of(Items.STICK)),"DSD","LSL"," DT"), new ItemStackTemplate(ModItems.KITE.get(),1)); }
    private static int rgb(ItemStack stack) {
        var explicit = stack.get(net.minecraft.core.component.DataComponents.DYED_COLOR);
        if (explicit != null) return explicit.rgb();
        int id = PinwheelDyeRecipe.dye(stack);
        if (id < 0) return 0xFFFFFF;
        return PinwheelColors.rgb(PinwheelColors.pack(id,id,id,id),0);
    }
    @Override public ItemStack assemble(CraftingInput input) {
        ItemStack result = new ItemStack(ModItems.KITE.get(),1);
        com.macatmovie.livingwind.kite.KiteItem.setColors(result,rgb(input.getItem(0)),rgb(input.getItem(2)),rgb(input.getItem(7)));
        return result;
    }
    @Override public RecipeSerializer<ShapedRecipe> getSerializer() { return ModInstrumentRecipes.kite(); }
}
