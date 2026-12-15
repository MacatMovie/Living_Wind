package com.macatmovie.livingwind;

import com.macatmovie.livingwind.client.*;
import com.macatmovie.livingwind.client.gui.LivingWindConfigurationSectionScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

final class LivingWindClient {
    private LivingWindClient() {}
    static void start(IEventBus modBus, ModContainer container) {
        com.macatmovie.livingwind.client.ClientWindState.setSupplementariesDirection(
            () -> com.macatmovie.livingwind.config.ClientWindConfig.WIND_VANE_POINTS_DOWNWIND.get());
        container.registerExtensionPoint(IConfigScreenFactory.class, (ignoredContainer, parent) ->
            LivingWindConfigurationSectionScreen.openRoot(parent, container));
        NeoForge.EVENT_BUS.addListener(ClientWindEvents::onClientTick);
        if (net.neoforged.fml.ModList.get().isLoaded("iris"))
        if (net.neoforged.fml.ModList.get().isLoaded("physicsmod"))
            NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.client.PhysicsWind::tick);
        NeoForge.EVENT_BUS.addListener(ClientWindCommands::register);
        NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> LocalEmitterTags.invalidate());
        modBus.addListener((RegisterClientReloadListenersEvent event) ->
            event.registerReloadListener((ResourceManagerReloadListener) manager -> {
                LocalEmitterTags.invalidate();
                LocalWindParticles.invalidate();
                WindFoliageColorCache.clear();
            }));
        modBus.addListener((RegisterGuiLayersEvent event) ->
            event.registerAboveAll(LivingWind.id("debug_hud"), WindDebugHud::render));
        CosyCrittersCompat.register();
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) ->
            event.enqueueWork(() -> {
                com.macatmovie.livingwind.client.compat.FwaSwingDriverCompat.register();
                com.macatmovie.livingwind.client.shader.LivingWindShaderBridge.recoverPreviouslyPatchedPacks(
                    net.minecraft.client.Minecraft.getInstance().gameDirectory.toPath().resolve("shaderpacks"));
            }));
    }
}
