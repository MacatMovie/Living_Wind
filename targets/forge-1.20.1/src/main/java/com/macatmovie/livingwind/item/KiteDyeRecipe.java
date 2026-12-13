package com.macatmovie.livingwind.item;
import com.macatmovie.livingwind.registry.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
public final class KiteDyeRecipe extends ShapedRecipe {
    public KiteDyeRecipe(net.minecraft.resources.ResourceLocation id,CraftingBookCategory category) { super(id,"",category,3,3,ingredients(),new ItemStack(ModItems.KITE.get(),1),true); }
    private static net.minecraft.core.NonNullList<Ingredient> ingredients() {
        Ingredient d=PinwheelDyeRecipe.tetherDyes(),l=Ingredient.of(Items.LEATHER),s=Ingredient.of(Items.STICK),t=Ingredient.of(Items.LEAD);
        return net.minecraft.core.NonNullList.of(Ingredient.EMPTY,d,s,d,l,s,l,Ingredient.EMPTY,d,t);
    }
    private static int rgb(ItemStack stack) {
        var display = stack.getTagElement("display");
        if (display != null && display.contains("color")) return display.getInt("color");
        int id = PinwheelDyeRecipe.dye(stack);
        if (id < 0) return 0xFFFFFF;
        return PinwheelColors.rgb(PinwheelColors.pack(id,id,id,id),0);
    }
    @Override public ItemStack assemble(net.minecraft.world.inventory.CraftingContainer input,net.minecraft.core.RegistryAccess access) {
        ItemStack result = new ItemStack(ModItems.KITE.get(),1);
        com.macatmovie.livingwind.kite.KiteItem.setColors(result,rgb(input.getItem(0)),rgb(input.getItem(2)),rgb(input.getItem(7)));
        return result;
    }
    @Override public RecipeSerializer<?> getSerializer() { return ModInstrumentRecipes.kite(); }
}
