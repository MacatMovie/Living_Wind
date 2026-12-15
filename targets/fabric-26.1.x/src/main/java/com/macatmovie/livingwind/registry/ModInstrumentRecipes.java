package com.macatmovie.livingwind.registry;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.item.PinwheelDyeRecipe;
import net.minecraft.world.item.crafting.*;
public final class ModInstrumentRecipes {
    private static RecipeSerializer<ShapedRecipe> serializer;
    private static RecipeSerializer<ShapedRecipe> balloon;
    private static RecipeSerializer<ShapelessRecipe> fill_balloon;
    private static RecipeSerializer<ShapelessRecipe> mix_confetti;
    private static RecipeSerializer<ShapelessRecipe> confetti;
    private static RecipeSerializer<ShapedRecipe> kite;
    public static RecipeSerializer<ShapedRecipe> serializer(){return serializer;}
    public static RecipeSerializer<ShapedRecipe> balloon(){return balloon;}
    public static RecipeSerializer<ShapelessRecipe> fill_balloon(){return fill_balloon;}
    public static RecipeSerializer<ShapelessRecipe> mix_confetti(){return mix_confetti;}
    public static RecipeSerializer<ShapelessRecipe> confetti(){return confetti;}
    public static RecipeSerializer<ShapedRecipe> kite(){return kite;}
    public static void register(){kite=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("kite_dye"),new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.KiteDyeRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.KiteDyeRecipe())));
        balloon=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("balloon_dye"),new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.BalloonDyeRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.BalloonDyeRecipe())));
        fill_balloon=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("fill_balloon"),new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.FillBalloonRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.FillBalloonRecipe())));
        mix_confetti=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("mix_confetti"),new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.MixConfettiRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.MixConfettiRecipe())));
        confetti=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("confetti"),new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.ConfettiRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.ConfettiRecipe())));
        serializer=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("pinwheel_dye"),new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(PinwheelDyeRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new PinwheelDyeRecipe())));}
}
