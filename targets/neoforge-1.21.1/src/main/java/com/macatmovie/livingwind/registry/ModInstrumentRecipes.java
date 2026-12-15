package com.macatmovie.livingwind.registry;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.item.PinwheelDyeRecipe;
import com.macatmovie.livingwind.item.BalloonDyeRecipe;
import net.minecraft.world.item.crafting.*;
public final class ModInstrumentRecipes {
    private static final net.neoforged.neoforge.registries.DeferredRegister<RecipeSerializer<?>> TYPES=net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.RECIPE_SERIALIZER,LivingWind.MOD_ID);
    private static final java.util.function.Supplier<RecipeSerializer<PinwheelDyeRecipe>> SERIALIZER=TYPES.register("pinwheel_dye",()->new SimpleCraftingRecipeSerializer<>(PinwheelDyeRecipe::new));
    public static final java.util.function.Supplier<RecipeSerializer<BalloonDyeRecipe>> BALLOON_DYE =
        TYPES.register("balloon_dye", () -> new SimpleCraftingRecipeSerializer<>(BalloonDyeRecipe::new));
    public static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.KiteDyeRecipe>> KITE_DYE =
        TYPES.register("kite_dye", () -> new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.KiteDyeRecipe::new));
    public static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.ConfettiRecipe>> CONFETTI =
        TYPES.register("confetti", () -> new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.ConfettiRecipe::new));
    public static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.FillBalloonRecipe>> FILL_BALLOON =
        TYPES.register("fill_balloon", () -> new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.FillBalloonRecipe::new));
    public static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.MixConfettiRecipe>> MIX_CONFETTI =
        TYPES.register("mix_confetti", () -> new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.MixConfettiRecipe::new));
    public static RecipeSerializer<PinwheelDyeRecipe> serializer(){return SERIALIZER.get();}
    public static void register(net.neoforged.bus.api.IEventBus bus){TYPES.register(bus);}
}
