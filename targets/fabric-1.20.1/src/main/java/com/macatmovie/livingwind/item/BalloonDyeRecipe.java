package com.macatmovie.livingwind.item;
import com.macatmovie.livingwind.registry.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
public final class BalloonDyeRecipe extends ShapedRecipe {
    public BalloonDyeRecipe(net.minecraft.resources.ResourceLocation id,CraftingBookCategory category) { super(id,"",category,1,3,ingredients(),new ItemStack(ModItems.BALLOON.get(),3),true); }
    private static net.minecraft.core.NonNullList<Ingredient> ingredients() {
        Ingredient d=PinwheelDyeRecipe.tetherDyes(),l=Ingredient.of(Items.LEATHER),s=Ingredient.of(Items.STICK),t=Ingredient.of(Items.LEAD);
        return net.minecraft.core.NonNullList.of(Ingredient.EMPTY,d,l,t);
    }
    private static int rgb(ItemStack stack) {
        var display = stack.getTagElement("display");
        if (display != null && display.contains("color")) return display.getInt("color");
        int id = PinwheelDyeRecipe.dye(stack);
        if (id < 0) return 0xFFFFFF;
        return PinwheelColors.rgb(PinwheelColors.pack(id,id,id,id),0);
    }
    @Override public ItemStack assemble(net.minecraft.world.inventory.CraftingContainer input,net.minecraft.core.RegistryAccess access) {
        ItemStack result = new ItemStack(ModItems.BALLOON.get(),3);
        for (int i=0; i<input.getWidth(); i++) {
            if (input.getItem(i).isEmpty()) continue;
            BalloonItem.setColor(result,rgb(input.getItem(i)));
            break;
        }
        return result;
    }
    @Override public RecipeSerializer<?> getSerializer() { return ModInstrumentRecipes.balloon(); }
}
