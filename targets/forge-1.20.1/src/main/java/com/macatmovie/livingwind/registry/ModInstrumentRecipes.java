package com.macatmovie.livingwind.registry;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.item.PinwheelDyeRecipe;
import net.minecraft.world.item.crafting.*;
public final class ModInstrumentRecipes {
    private static final net.minecraftforge.registries.DeferredRegister<RecipeSerializer<?>> TYPES=net.minecraftforge.registries.DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.RECIPE_SERIALIZERS,LivingWind.MOD_ID);
    private static final java.util.function.Supplier<RecipeSerializer<PinwheelDyeRecipe>> SERIALIZER=TYPES.register("pinwheel_dye",()->new SimpleCraftingRecipeSerializer<>(PinwheelDyeRecipe::new));
    public static RecipeSerializer<PinwheelDyeRecipe> serializer(){return SERIALIZER.get();}
    private static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.BalloonDyeRecipe>> BALLOON=TYPES.register("balloon_dye",()->new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.BalloonDyeRecipe::new));
    public static RecipeSerializer<com.macatmovie.livingwind.item.BalloonDyeRecipe> balloon(){return BALLOON.get();}
    private static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.item.KiteDyeRecipe>> KITE=TYPES.register("kite_dye",()->new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.item.KiteDyeRecipe::new));
    public static RecipeSerializer<com.macatmovie.livingwind.item.KiteDyeRecipe> kite(){return KITE.get();}
    private static final java.util.function.Supplier<RecipeSerializer<com.macatmovie.livingwind.flag.FlagRecipe>> FLAG=TYPES.register("flag_wool",()->new SimpleCraftingRecipeSerializer<>(com.macatmovie.livingwind.flag.FlagRecipe::new));
    public static RecipeSerializer<com.macatmovie.livingwind.flag.FlagRecipe> flag(){return FLAG.get();}
    public static void register(net.minecraftforge.eventbus.api.IEventBus bus){TYPES.register(bus);}
}
