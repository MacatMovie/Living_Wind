package com.macatmovie.livingwind.registry;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.item.PinwheelDyeRecipe;
import net.minecraft.world.item.crafting.*;
public final class ModInstrumentRecipes {
    private static RecipeSerializer<PinwheelDyeRecipe> serializer;
    public static RecipeSerializer<PinwheelDyeRecipe> serializer(){return serializer;}
    private static RecipeSerializer<com.macatmovie.livingwind.item.KiteDyeRecipe> kite;
    public static RecipeSerializer<com.macatmovie.livingwind.item.KiteDyeRecipe> kite(){return kite;}
    private static RecipeSerializer<com.macatmovie.livingwind.item.BalloonDyeRecipe> balloon;
    public static RecipeSerializer<com.macatmovie.livingwind.item.BalloonDyeRecipe> balloon(){return balloon;}
    public static void register(){
        balloon=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("balloon_dye"),
            new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.BalloonDyeRecipe::new));
        kite=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("kite_dye"),
            new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.KiteDyeRecipe::new));
        serializer=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("pinwheel_dye"),new SimpleCraftingRecipeSerializer<>(PinwheelDyeRecipe::new));}
}
