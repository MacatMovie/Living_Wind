package com.macatmovie.livingwind.registry;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.item.PinwheelDyeRecipe;
import net.minecraft.world.item.crafting.*;
public final class ModInstrumentRecipes {
    private static RecipeSerializer<PinwheelDyeRecipe> serializer;
    private static RecipeSerializer<com.macatmovie.livingwind.item.BalloonDyeRecipe> balloon;
    private static RecipeSerializer<com.macatmovie.livingwind.item.FillBalloonRecipe> fill_balloon;
    private static RecipeSerializer<com.macatmovie.livingwind.item.MixConfettiRecipe> mix_confetti;
    private static RecipeSerializer<com.macatmovie.livingwind.item.ConfettiRecipe> confetti;
    private static RecipeSerializer<com.macatmovie.livingwind.item.KiteDyeRecipe> kite;
    public static RecipeSerializer<PinwheelDyeRecipe> serializer(){return serializer;}
    public static RecipeSerializer<com.macatmovie.livingwind.item.BalloonDyeRecipe> balloon(){return balloon;}
    public static RecipeSerializer<com.macatmovie.livingwind.item.FillBalloonRecipe> fill_balloon(){return fill_balloon;}
    public static RecipeSerializer<com.macatmovie.livingwind.item.MixConfettiRecipe> mix_confetti(){return mix_confetti;}
    public static RecipeSerializer<com.macatmovie.livingwind.item.ConfettiRecipe> confetti(){return confetti;}
    public static RecipeSerializer<com.macatmovie.livingwind.item.KiteDyeRecipe> kite(){return kite;}
    private static RecipeSerializer<com.macatmovie.livingwind.flag.FlagRecipe> flag;
    public static RecipeSerializer<com.macatmovie.livingwind.flag.FlagRecipe> flag(){return flag;}
    public static void register(){flag=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("flag_wool"),new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.flag.FlagRecipe::new));kite=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("kite_dye"),new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.KiteDyeRecipe::new));
        balloon=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("balloon_dye"),new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.BalloonDyeRecipe::new));
        fill_balloon=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("fill_balloon"),new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.FillBalloonRecipe::new));
        mix_confetti=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("mix_confetti"),new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.MixConfettiRecipe::new));
        confetti=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("confetti"),new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.ConfettiRecipe::new));
        serializer=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("pinwheel_dye"),new SimpleCraftingRecipeSerializer<>(PinwheelDyeRecipe::new));}
}
