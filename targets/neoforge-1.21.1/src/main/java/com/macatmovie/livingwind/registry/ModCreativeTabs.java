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

    private static final net.neoforged.neoforge.registries.DeferredRegister<CreativeModeTab> TABS=net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB,LivingWind.MOD_ID);
    static {TABS.register("instruments",()->CreativeModeTab.builder().title(Component.translatable("itemGroup.livingwind.instruments")).icon(ModCreativeTabs::pinwheel).displayItems((params,output)->{
            output.accept(ModItems.WIND_VANE.get());
            output.accept(ModItems.REDSTONE_WIND_VANE.get());
            output.accept(ModItems.WINDMILL.get());
            output.accept(ModItems.REDSTONE_WINDMILL.get());
            output.accept(ModItems.WIND_COMPASS.get());
            output.accept(ModItems.ANEMOMETER.get());
            output.accept(pinwheel());
            output.accept(ModItems.BALLOON.get());
            int whiteId = DyeColor.WHITE.getId();
            var confetti = new ItemStack(ModItems.CONFETTI.get());
            com.macatmovie.livingwind.item.BalloonItem.setColor(confetti, PinwheelColors.rgb(PinwheelColors.pack(whiteId, whiteId, whiteId, whiteId), 0));
            output.accept(confetti);
            var mixed = new ItemStack(ModItems.CONFETTI.get());
            int[][] strips = {{0xFF425B}, {0xFFCF34}, {0x45E6BC}, {0x52ACFF}, {0xD584FF}};
            com.macatmovie.livingwind.balloon.ConfettiData.write(mixed,
                    com.macatmovie.livingwind.balloon.PaperPalette.mix(strips, strips.length));
            output.accept(mixed);
            output.accept(ModItems.KITE.get());
            output.accept(ModItems.FLAG.get());

        }).build());}
    public static void register(net.neoforged.bus.api.IEventBus bus){TABS.register(bus);}
}
