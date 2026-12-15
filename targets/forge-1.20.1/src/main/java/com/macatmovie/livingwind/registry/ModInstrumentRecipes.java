package com.macatmovie.livingwind.registry;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.item.PinwheelDyeRecipe;
import net.minecraft.world.item.crafting.*;
public final class ModInstrumentRecipes {
    private static final net.minecraftforge.registries.DeferredRegister<RecipeSerializer<?>> TYPES=net.minecraftforge.registries.DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.RECIPE_SERIALIZERS,LivingWind.MOD_ID);
    private static final java.util.function.Supplier<RecipeSerializer<PinwheelDyeRecipe>> SERIALIZER=TYPES.register("pinwheel_dye",()->new SimpleCraftingRecipeSerializer<>(PinwheelDyeRecipe::new));
    public static RecipeSerializer<PinwheelDyeRecipe> serializer(){return SERIALIZER.get();}
    private static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.BalloonDyeRecipe>> BALLOON=TYPES.register("balloon_dye",()->new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.BalloonDyeRecipe::new));
    private static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.FillBalloonRecipe>> FILL_BALLOON=TYPES.register("fill_balloon",()->new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.FillBalloonRecipe::new));
    private static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.MixConfettiRecipe>> MIX_CONFETTI=TYPES.register("mix_confetti",()->new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.MixConfettiRecipe::new));
    private static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.ConfettiRecipe>> CONFETTI=TYPES.register("confetti",()->new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.ConfettiRecipe::new));
    public static RecipeSerializer<com.macatmovie.livingwind.item.BalloonDyeRecipe> balloon(){return BALLOON.get();}
    public static RecipeSerializer<com.macatmovie.livingwind.item.FillBalloonRecipe> fill_balloon(){return FILL_BALLOON.get();}
    public static RecipeSerializer<com.macatmovie.livingwind.item.MixConfettiRecipe> mix_confetti(){return MIX_CONFETTI.get();}
    public static RecipeSerializer<com.macatmovie.livingwind.item.ConfettiRecipe> confetti(){return CONFETTI.get();}
    private static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.KiteDyeRecipe>> KITE=TYPES.register("kite_dye",()->new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.KiteDyeRecipe::new));
    public static RecipeSerializer<com.macatmovie.livingwind.item.KiteDyeRecipe> kite(){return KITE.get();}
    private static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.flag.FlagRecipe>> FLAG=TYPES.register("flag_wool",()->new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.flag.FlagRecipe::new));
    public static RecipeSerializer<com.macatmovie.livingwind.flag.FlagRecipe> flag(){return FLAG.get();}
    public static void register(net.minecraftforge.eventbus.api.IEventBus bus){TYPES.register(bus);}
}
