package com.macatmovie.livingwind;

import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.network.WindNetworking;
import com.macatmovie.livingwind.registry.ModParticles;
import com.macatmovie.livingwind.registry.ModBlocks;
import com.macatmovie.livingwind.registry.ModItems;
import com.macatmovie.livingwind.registry.ModBlockEntities;
import com.macatmovie.livingwind.server.ServerWindCommands;
import com.macatmovie.livingwind.server.ServerWindEvents;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(LivingWind.MOD_ID)
public final class LivingWind {
    public static final String MOD_ID = "livingwind";

    public LivingWind(IEventBus modBus, ModContainer container) {
        modBus.addListener(com.macatmovie.livingwind.item.ConfettiItem::setup);
        modBus.addListener(com.macatmovie.livingwind.server.CommonConfigReload::onLoad);
        container.registerConfig(ModConfig.Type.COMMON, WindConfig.SPEC, "livingwind-common.toml");
        container.registerConfig(ModConfig.Type.CLIENT, ClientWindConfig.SPEC, "livingwind-client.toml");
        com.macatmovie.livingwind.balloon.BalloonTypes.register(modBus);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.balloon.MobBalloons::interact);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.balloon.MobBalloons::cutFence);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.balloon.MobBalloons::tick);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.balloon.MobBalloons::fall);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.balloon.MobBalloons::leave);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.balloon.BalloonHits::traveled);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.balloon.BalloonHits::impact);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.balloon.BalloonHits::unload);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.kite.KiteItem::tieMob);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.kite.KiteItem::retrieveFence);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.flag.FlagItem::untie);
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        com.macatmovie.livingwind.registry.ModCreativeTabs.register(modBus);
        com.macatmovie.livingwind.registry.ModInstrumentRecipes.register(modBus);
        ModBlockEntities.register(modBus);

        ModParticles.register(modBus);
        modBus.addListener(WindNetworking::register);
        NeoForge.EVENT_BUS.addListener(ServerWindCommands::register);
        NeoForge.EVENT_BUS.addListener(ServerWindEvents::onLevelTick);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.compat.CreateAtmosphericsWindCompat::onLevelUnload);
        NeoForge.EVENT_BUS.addListener(ServerWindEvents::onPlayerLogin);
        NeoForge.EVENT_BUS.addListener(ServerWindEvents::onPlayerChangedDimension);
        // Register after the regular wind tick so the Sable snapshot sees the
        // just-updated wind state on each server tick.
        com.macatmovie.livingwind.server.SableWindIntegration.start(modBus);
        com.macatmovie.livingwind.compat.SableInstrumentSetup.server();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
