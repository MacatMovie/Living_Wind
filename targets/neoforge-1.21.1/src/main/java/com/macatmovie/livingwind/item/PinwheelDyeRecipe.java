package com.macatmovie.livingwind.item;
import com.macatmovie.livingwind.registry.ModItems;
import com.macatmovie.livingwind.registry.ModInstrumentRecipes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
public final class PinwheelDyeRecipe extends ShapedRecipe {
    public PinwheelDyeRecipe(CraftingBookCategory category){super("",category,pattern(),new ItemStack(ModItems.PINWHEEL.get()),true);}
    private static ShapedRecipePattern pattern(){return ShapedRecipePattern.of(java.util.Map.of('D',allDyes(),'P',Ingredient.of(Items.PAPER),'C',Ingredient.of(Items.COPPER_INGOT),'S',Ingredient.of(Items.STICK)),"DPD","PCP","DSD");}
    private static int depotId(Item item){
        var key=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
        return key==null?-1:PinwheelColors.depotId(key.getNamespace(),key.getPath());
    }
    private static Ingredient allDyes(){
        var dyes=new java.util.ArrayList<Item>(java.util.List.of(Items.WHITE_DYE, Items.ORANGE_DYE, Items.MAGENTA_DYE, Items.LIGHT_BLUE_DYE, Items.YELLOW_DYE, Items.LIME_DYE, Items.PINK_DYE, Items.GRAY_DYE, Items.LIGHT_GRAY_DYE, Items.CYAN_DYE, Items.PURPLE_DYE, Items.BLUE_DYE, Items.BROWN_DYE, Items.GREEN_DYE, Items.RED_DYE, Items.BLACK_DYE));
        // Constructed when recipes load, never during rendering or ticking.
        for(Item item:net.minecraft.core.registries.BuiltInRegistries.ITEM)if(depotId(item)>=0)dyes.add(item);
        return Ingredient.of(dyes.toArray(new Item[0]));
    }
    private static int dye(ItemStack stack){int extra=depotId(stack.getItem());if(extra>=0)return extra;int id=stack.getItem() instanceof DyeItem dye ? dye.getDyeColor().getId() : -1; return id>=0 && id<16 ? id : -1;}
    private static boolean valid(CraftingInput input){
        return input.width()==3 && input.height()==3 && dye(input.getItem(0))>=0 && dye(input.getItem(2))>=0 && dye(input.getItem(6))>=0 && dye(input.getItem(8))>=0 && input.getItem(1).is(Items.PAPER) && input.getItem(3).is(Items.PAPER) && input.getItem(5).is(Items.PAPER) && input.getItem(4).is(Items.COPPER_INGOT) && input.getItem(7).is(Items.STICK);
    }
    @Override public boolean matches(CraftingInput input,Level level){return valid(input);}
    @Override public ItemStack assemble(CraftingInput input, net.minecraft.core.HolderLookup.Provider access){
        if(!valid(input))return ItemStack.EMPTY;
        ItemStack result=new ItemStack(ModItems.PINWHEEL.get());InstrumentColorData.write(result,PinwheelColors.pack(dye(input.getItem(0)),dye(input.getItem(2)),dye(input.getItem(6)),dye(input.getItem(8))));return result;
    }
    @Override public boolean canCraftInDimensions(int w,int h){return w==3&&h==3;}
    @Override public ItemStack getResultItem(net.minecraft.core.HolderLookup.Provider access){return new ItemStack(ModItems.PINWHEEL.get());}
    @Override public RecipeSerializer<?> getSerializer(){return ModInstrumentRecipes.serializer();}
}
