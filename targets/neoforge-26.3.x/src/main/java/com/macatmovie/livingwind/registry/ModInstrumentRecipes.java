package com.macatmovie.livingwind.registry;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.item.PinwheelDyeRecipe;
import net.minecraft.world.item.crafting.*;
public final class ModInstrumentRecipes {
    private static final net.neoforged.neoforge.registries.DeferredRegister<RecipeSerializer<?>> TYPES=net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.RECIPE_SERIALIZER,LivingWind.MOD_ID);
    private static final java.util.function.Supplier<RecipeSerializer<ShapedRecipe>> SERIALIZER=TYPES.register("pinwheel_dye",()->new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(PinwheelDyeRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new PinwheelDyeRecipe())));
    public static RecipeSerializer<ShapedRecipe> serializer(){return SERIALIZER.get();}
    private static final java.util.function.Supplier<RecipeSerializer<ShapedRecipe>> BALLOON=TYPES.register("balloon_dye",()->new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.BalloonDyeRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.BalloonDyeRecipe())));
    private static final java.util.function.Supplier<RecipeSerializer<ShapelessRecipe>> FILL_BALLOON=TYPES.register("fill_balloon",()->new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.FillBalloonRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.FillBalloonRecipe())));
    private static final java.util.function.Supplier<RecipeSerializer<ShapelessRecipe>> MIX_CONFETTI=TYPES.register("mix_confetti",()->new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.MixConfettiRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.MixConfettiRecipe())));
    private static final java.util.function.Supplier<RecipeSerializer<ShapelessRecipe>> CONFETTI=TYPES.register("confetti",()->new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.ConfettiRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.ConfettiRecipe())));
    public static RecipeSerializer<ShapedRecipe> balloon(){return BALLOON.get();}
    public static RecipeSerializer<ShapelessRecipe> fill_balloon(){return FILL_BALLOON.get();}
    public static RecipeSerializer<ShapelessRecipe> mix_confetti(){return MIX_CONFETTI.get();}
    public static RecipeSerializer<ShapelessRecipe> confetti(){return CONFETTI.get();}
    private static final java.util.function.Supplier<RecipeSerializer<ShapedRecipe>> KITE=TYPES.register("kite_dye",()->new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(com.macatmovie.livingwind.item.KiteDyeRecipe::new),net.minecraft.network.codec.StreamCodec.of((buf,recipe)->{},buf->new com.macatmovie.livingwind.item.KiteDyeRecipe())));
    public static RecipeSerializer<ShapedRecipe> kite(){return KITE.get();}
    public static void register(net.neoforged.bus.api.IEventBus bus){TYPES.register(bus);}
}
