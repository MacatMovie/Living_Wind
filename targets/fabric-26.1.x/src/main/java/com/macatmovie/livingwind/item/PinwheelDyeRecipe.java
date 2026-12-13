package com.macatmovie.livingwind.item;
import com.macatmovie.livingwind.registry.ModItems;
import com.macatmovie.livingwind.registry.ModInstrumentRecipes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
public final class PinwheelDyeRecipe extends ShapedRecipe {
    public PinwheelDyeRecipe(){super(new Recipe.CommonInfo(true),new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC,""),pattern(),new ItemStackTemplate(ModItems.PINWHEEL.get()));}
    private static ShapedRecipePattern pattern(){return ShapedRecipePattern.of(java.util.Map.of('D',allDyes(),'P',Ingredient.of(Items.PAPER),'C',Ingredient.of(Items.COPPER_INGOT),'S',Ingredient.of(Items.STICK)),"DPD","PCP","DSD");}
    private static int depotId(Item item){
        var key=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
        return key==null?-1:PinwheelColors.depotId(key.getNamespace(),key.getPath());
    }
    static Ingredient tetherDyes() {
        return dyeIngredient(true);
    }

    private static Ingredient allDyes() {
        return dyeIngredient(false);
    }

    // Recipes load before item components are bound. Use registry IDs only here.
    // Read the dye component from the actual stack at crafting time.
    private static Ingredient dyeIngredient(boolean includeCommonTag) {
        var registry = net.minecraft.core.registries.BuiltInRegistries.ITEM;
        var dyes = new java.util.LinkedHashSet<Item>();
        for (DyeColor color : DyeColor.values()) {
            var id = net.minecraft.resources.Identifier.fromNamespaceAndPath(
                "minecraft", color.getSerializedName() + "_dye");
            registry.getOptional(id).ifPresent(dyes::add);
        }
        for (Item item : registry) {
            if (depotId(item) >= 0) dyes.add(item);
        }
        if (includeCommonTag) {
            var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "dyes"));
            for (var holder : registry.getTagOrEmpty(tag)) dyes.add(holder.value());
        }
        return Ingredient.of(dyes.toArray(new Item[0]));
    }

    // Keep the original serializers for packs referencing the old recipe types.
    // Vanilla shaped recipes handle matching and recipe viewer synchronization.
    public static void tintCraftedStack(CraftingInput input, ItemStack result) {
        if (result.is(ModItems.BALLOON.get())) {
            if (input.width()==1 && input.height()==3 && input.getItem(1).is(Items.LEATHER)
                    && input.getItem(2).is(Items.LEAD)) {
                BalloonItem.setColor(result, BalloonDyeRecipe.rgb(input.getItem(0)));
            }
        } else if (result.is(ModItems.KITE.get())) {
            if (input.width()==3 && input.height()==3 && input.getItem(1).is(Items.STICK)
                    && input.getItem(4).is(Items.STICK) && input.getItem(3).is(Items.LEATHER)
                    && input.getItem(5).is(Items.LEATHER)
                    && (input.getItem(6).is(Items.LEAD) || input.getItem(8).is(Items.LEAD))) {
                com.macatmovie.livingwind.kite.KiteItem.setColors(result,
                    BalloonDyeRecipe.rgb(input.getItem(0)), BalloonDyeRecipe.rgb(input.getItem(2)),
                    BalloonDyeRecipe.rgb(input.getItem(7)));
            }
        } else if (result.is(ModItems.PINWHEEL.get()) && valid(input)) {
            InstrumentColorData.write(result, PinwheelColors.pack(dye(input.getItem(0)),
                dye(input.getItem(2)), dye(input.getItem(6)), dye(input.getItem(8))));
        }
    }

    static int dye(ItemStack stack){int extra=depotId(stack.getItem());if(extra>=0)return extra;var color=stack.get(net.minecraft.core.component.DataComponents.DYE); int id=color==null?-1:color.getId(); return id>=0 && id<16 ? id : -1;}
    private static boolean valid(CraftingInput input){
        return input.width()==3 && input.height()==3 && dye(input.getItem(0))>=0 && dye(input.getItem(2))>=0 && dye(input.getItem(6))>=0 && dye(input.getItem(8))>=0 && input.getItem(1).is(Items.PAPER) && input.getItem(3).is(Items.PAPER) && input.getItem(5).is(Items.PAPER) && input.getItem(4).is(Items.COPPER_INGOT) && input.getItem(7).is(Items.STICK);
    }
    @Override public boolean matches(CraftingInput input,Level level){return valid(input);}
    @Override public ItemStack assemble(CraftingInput input){
        if(!valid(input))return ItemStack.EMPTY;
        ItemStack result=new ItemStack(ModItems.PINWHEEL.get());InstrumentColorData.write(result,PinwheelColors.pack(dye(input.getItem(0)),dye(input.getItem(2)),dye(input.getItem(6)),dye(input.getItem(8))));return result;
    }
    @Override public RecipeSerializer<ShapedRecipe> getSerializer(){return ModInstrumentRecipes.serializer();}
}
