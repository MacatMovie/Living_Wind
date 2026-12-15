package com.macatmovie.livingwind.registry;

import com.macatmovie.livingwind.LivingWind;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final RegistryHandle<BlockItem> WIND_VANE = new RegistryHandle<>();
    public static final RegistryHandle<BlockItem> FLAG = new RegistryHandle<>();
    public static final RegistryHandle<BlockItem> PINWHEEL = new RegistryHandle<>();
    public static final RegistryHandle<Item> WIND_COMPASS = new RegistryHandle<>();
    public static final RegistryHandle<Item> ANEMOMETER = new RegistryHandle<>();
    public static final RegistryHandle<BlockItem> BIRD_WIND_VANE = new RegistryHandle<>();
    public static final RegistryHandle<BlockItem> REDSTONE_WIND_VANE = new RegistryHandle<>();
    public static final RegistryHandle<BlockItem> WINDMILL = new RegistryHandle<>();
    public static final RegistryHandle<BlockItem> REDSTONE_WINDMILL = new RegistryHandle<>();
    public static final RegistryHandle<Item> KITE = new RegistryHandle<>();
    public static final RegistryHandle<BlockItem> BALLOON = new RegistryHandle<>();
    public static final RegistryHandle<Item> CONFETTI = new RegistryHandle<>();
    private ModItems() {}
    public static void register() {
        BALLOON.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("balloon"),
            new com.macatmovie.livingwind.item.BalloonItem(ModBlocks.BALLOON_BUNCH.get(),new Item.Properties())));
        CONFETTI.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("confetti"),
            new com.macatmovie.livingwind.item.ConfettiItem(new Item.Properties())));
        KITE.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("kite"),
            new com.macatmovie.livingwind.kite.KiteItem(new Item.Properties().stacksTo(1))));
        WIND_VANE.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("wind_vane"), new BlockItem(ModBlocks.WIND_VANE.get(), new Item.Properties())));
        FLAG.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("flag"), new com.macatmovie.livingwind.flag.FlagItem(ModBlocks.FLAG.get(), new Item.Properties())));
        PINWHEEL.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("pinwheel"), new BlockItem(ModBlocks.PINWHEEL.get(), new Item.Properties())));
        WIND_COMPASS.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("wind_compass"), new com.macatmovie.livingwind.item.InstrumentPlaceableItem(ModBlocks.WIND_COMPASS.get(), new Item.Properties().stacksTo(1))));
        ANEMOMETER.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("anemometer"), new com.macatmovie.livingwind.item.InstrumentPlaceableItem(ModBlocks.ANEMOMETER.get(), new Item.Properties().stacksTo(1))));
        BIRD_WIND_VANE.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("bird_wind_vane"), new BlockItem(ModBlocks.BIRD_WIND_VANE.get(), new Item.Properties())));
        REDSTONE_WIND_VANE.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("redstone_wind_vane"), new BlockItem(ModBlocks.REDSTONE_WIND_VANE.get(), new Item.Properties())));
        WINDMILL.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("windmill"), new BlockItem(ModBlocks.WINDMILL.get(), new Item.Properties())));
        REDSTONE_WINDMILL.set(Registry.register(BuiltInRegistries.ITEM, LivingWind.id("redstone_windmill"), new BlockItem(ModBlocks.REDSTONE_WINDMILL.get(), new Item.Properties())));
    }
}
