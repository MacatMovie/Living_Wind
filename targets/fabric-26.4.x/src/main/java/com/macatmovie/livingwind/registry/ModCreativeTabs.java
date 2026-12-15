package com.macatmovie.livingwind.registry;
import com.macatmovie.livingwind.LivingWind;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import com.macatmovie.livingwind.item.InstrumentColorData;
import com.macatmovie.livingwind.item.PinwheelColors;
import net.minecraft.world.item.DyeColor;

public final class ModCreativeTabs {
    private static ItemStack pinwheel() {
        ItemStack stack = new ItemStack(ModItems.PINWHEEL.get());
        int white = DyeColor.WHITE.getId();
        int blue = DyeColor.LIGHT_BLUE.getId();
        InstrumentColorData.write(stack, PinwheelColors.pack(white, blue, blue, white));
        return stack;
    }

    public static void register(){net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB,LivingWind.id("instruments"),net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab.builder().title(Component.translatable("itemGroup.livingwind.instruments")).icon(ModCreativeTabs::pinwheel).displayItems((params,output)->{
            output.accept(ModItems.WIND_VANE.get());
            output.accept(ModItems.REDSTONE_WIND_VANE.get());
            output.accept(ModItems.WINDMILL.get());
            output.accept(ModItems.REDSTONE_WINDMILL.get());
            output.accept(ModItems.WIND_COMPASS.get());
            output.accept(ModItems.ANEMOMETER.get());
            output.accept(pinwheel());
            output.accept(ModItems.BALLOON.get());
            output.accept(new net.minecraft.world.item.ItemStack(ModItems.CONFETTI.get()));
            var paperMix=new net.minecraft.world.item.ItemStack(ModItems.CONFETTI.get());
            com.macatmovie.livingwind.balloon.ConfettiData.write(paperMix,new int[]{0x05FF425B,0xFFCF34,0x45E6BC,0x52ACFF,0xD584FF});
            output.accept(paperMix);
            output.accept(ModItems.KITE.get());
            output.accept(ModItems.FLAG.get());
        }).build());}
}
