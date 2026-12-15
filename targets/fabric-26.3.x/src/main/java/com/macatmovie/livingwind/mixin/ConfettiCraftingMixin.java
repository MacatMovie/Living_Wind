package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.item.ConfettiRecipe;
import com.macatmovie.livingwind.item.FillBalloonRecipe;
import com.macatmovie.livingwind.item.MixConfettiRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep vanilla recipe displays for Fabric viewers while retaining dynamic crafting. */
@Mixin(ShapelessRecipe.class)
public abstract class ConfettiCraftingMixin extends NormalCraftingRecipe {
    protected ConfettiCraftingMixin(Recipe.CommonInfo info, CraftingRecipe.CraftingBookInfo book) {
        super(info, book);
    }

    @Unique private ShapelessRecipe livingwind$craft;

    // The original recipe classes have an empty group, so constructing them cannot recurse.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void livingwind$selectRecipe(CallbackInfo ci) {
        livingwind$craft = switch (group()) {
            case "livingwind:confetti" -> new ConfettiRecipe();
            case "livingwind:mix_confetti" -> new MixConfettiRecipe();
            case "livingwind:fill_balloon" -> new FillBalloonRecipe();
            default -> null;
        };
    }

    @Inject(method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z",
            at = @At("HEAD"), cancellable = true)
    private void livingwind$matches(CraftingInput input, Level level, CallbackInfoReturnable<Boolean> cir) {
        if (livingwind$craft != null) cir.setReturnValue(livingwind$craft.matches(input, level));
    }

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true)
    private void livingwind$assemble(CraftingInput input, CallbackInfoReturnable<ItemStack> cir) {
        if (livingwind$craft != null) cir.setReturnValue(livingwind$craft.assemble(input));
    }

    @Override public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return livingwind$craft == null ? super.getRemainingItems(input) : livingwind$craft.getRemainingItems(input);
    }
}
