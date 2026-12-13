package com.macatmovie.livingwind.registry;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.item.PinwheelDyeRecipe;
import net.minecraft.world.item.crafting.*;
public final class ModInstrumentRecipes {
    private static RecipeSerializer<ShapedRecipe> serializer;
    private static RecipeSerializer<ShapedRecipe> balloon;
    private static RecipeSerializer<ShapedRecipe> kite;
    public static RecipeSerializer<ShapedRecipe> serializer(){return serializer;}
    public static RecipeSerializer<ShapedRecipe> balloon(){return balloon;}
    public static RecipeSerializer<ShapedRecipe> kite(){return kite;}
    public static void register(){kite=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("kite_dye"),new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.KiteDyeRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.KiteDyeRecipe())));
        balloon=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("balloon_dye"),new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.BalloonDyeRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.BalloonDyeRecipe())));
        serializer=net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,LivingWind.id("pinwheel_dye"),new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(PinwheelDyeRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new PinwheelDyeRecipe())));}
}
