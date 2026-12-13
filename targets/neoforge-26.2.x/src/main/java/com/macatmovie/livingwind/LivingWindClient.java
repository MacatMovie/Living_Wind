package com.macatmovie.livingwind;

import com.macatmovie.livingwind.client.ClientWindEvents;
import com.macatmovie.livingwind.client.CreateWindmillTooltip;
import com.macatmovie.livingwind.client.CosyCrittersCompat;
import com.macatmovie.livingwind.client.WindFoliageColorCache;
import com.macatmovie.livingwind.client.WindDebugHud;
import com.macatmovie.livingwind.client.gui.LivingWindConfigurationSectionScreen;
import com.macatmovie.livingwind.client.particle.AmbientPixelParticle;
import com.macatmovie.livingwind.client.particle.WindStreakParticle;
import com.macatmovie.livingwind.client.particle.WindLeafParticle;
import com.macatmovie.livingwind.registry.ModParticles;
import com.macatmovie.livingwind.client.instrument.PinwheelRenderer;
import com.macatmovie.livingwind.client.instrument.InstrumentClient;
import com.macatmovie.livingwind.registry.ModBlockEntities;
import com.macatmovie.livingwind.client.vane.WindVaneRenderer;
import com.macatmovie.livingwind.client.windmill.WindmillRenderer;
import com.macatmovie.livingwind.registry.ModItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = LivingWind.MOD_ID, dist = Dist.CLIENT)
public final class LivingWindClient {
    public LivingWindClient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (ignoredContainer, parent) ->
            new ConfigurationScreen(container, parent, (configScreen, type, modConfig, title) ->
                new LivingWindConfigurationSectionScreen(configScreen, type, modConfig, title)
            )
        );
        NeoForge.EVENT_BUS.addListener(ClientWindEvents::onClientTick);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.client.instrument.BalloonRenderer::includeVisibleBunches);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) -> InstrumentClient.tick(net.minecraft.client.Minecraft.getInstance().gui.screen() != null, message -> net.minecraft.client.Minecraft.getInstance().gui.hud.setOverlayMessage(message, false)));
        NeoForge.EVENT_BUS.addListener(CreateWindmillTooltip::onTooltip);
        modBus.addListener(LivingWindClient::registerParticleProviders);
        modBus.addListener(LivingWindClient::registerBlockEntityRenderers);
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent e) -> e.register(LivingWind.id("instrument"), com.macatmovie.livingwind.client.instrument.InstrumentItemRenderer.Unbaked.CODEC));
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent e) -> e.register(LivingWind.id("instrument_frame"), com.macatmovie.livingwind.client.instrument.InstrumentFrameProperty.CODEC));
        modBus.addListener(LivingWindClient::registerClientReloadListeners);
        modBus.addListener(LivingWindClient::registerGuiLayers);
        CosyCrittersCompat.register();
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) ->
            event.enqueueWork(() -> {
                com.macatmovie.livingwind.client.compat.FwaSwingDriverCompat.register();
                com.macatmovie.livingwind.client.shader.LivingWindShaderBridge.recoverPreviouslyPatchedPacks(
                    net.minecraft.client.Minecraft.getInstance().gameDirectory.toPath().resolve("shaderpacks"));
            }));
    }

    private static void registerClientReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(LivingWind.id("foliage_color_cache"), (ResourceManagerReloadListener) resourceManager -> WindFoliageColorCache.clear());
    }

    private static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.AMBIENT_PIXEL.get(), AmbientPixelParticle.Provider::new);
        event.registerSpriteSet(ModParticles.WIND_STREAK.get(), WindStreakParticle.Provider::new);
        event.registerSpriteSet(ModParticles.WIND_LEAF.get(), WindLeafParticle.Provider::new);
        event.registerSpriteSet(ModParticles.WIND_NEEDLES.get(), WindLeafParticle.NeedlesProvider::new);
        event.registerSpriteSet(ModParticles.WIND_GRASS.get(), WindLeafParticle.GrassProvider::new);
        event.registerSpriteSet(ModParticles.WIND_PETAL.get(), WindLeafParticle.PetalProvider::new);
    }

    private static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.WIND_VANE.get(), WindVaneRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WINDMILL.get(), WindmillRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.PINWHEEL.get(), PinwheelRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLAG.get(), com.macatmovie.livingwind.client.instrument.FlagRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BALLOON_BUNCH.get(), com.macatmovie.livingwind.client.instrument.BalloonRenderer::new);
        event.registerEntityRenderer(com.macatmovie.livingwind.balloon.BalloonTypes.KITE.get(), com.macatmovie.livingwind.client.instrument.KiteRenderer::new);
        event.registerEntityRenderer(com.macatmovie.livingwind.balloon.BalloonTypes.LOOSE.get(), com.macatmovie.livingwind.client.instrument.LooseBalloonRenderer::new);
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(LivingWind.id("debug_hud"), WindDebugHud::render);
    }
}
