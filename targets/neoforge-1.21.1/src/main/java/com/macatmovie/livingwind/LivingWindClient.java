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
import com.macatmovie.livingwind.client.windmill.WindmillItemRenderer;
import com.macatmovie.livingwind.registry.ModItems;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = LivingWind.MOD_ID, dist = Dist.CLIENT)
public final class LivingWindClient {
    public LivingWindClient(IEventBus modBus, ModContainer container) {
        com.macatmovie.livingwind.client.ClientWindState.setSupplementariesDirection(
            () -> com.macatmovie.livingwind.config.ClientWindConfig.WIND_VANE_POINTS_DOWNWIND.get());
        container.registerExtensionPoint(IConfigScreenFactory.class, (ignoredContainer, parent) ->
            new ConfigurationScreen(container, parent, (configScreen, type, modConfig, title) ->
                new LivingWindConfigurationSectionScreen(configScreen, type, modConfig, title)
            )
        );
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.client.instrument.BalloonRenderer::attack);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.client.instrument.BalloonRenderer::renderMob);
        NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.client.instrument.BalloonRenderer::clearClient);
        NeoForge.EVENT_BUS.addListener(ClientWindEvents::onClientTick);
        if (net.neoforged.fml.ModList.get().isLoaded("iris"))
        if (net.neoforged.fml.ModList.get().isLoaded("physicsmod"))
            NeoForge.EVENT_BUS.addListener(com.macatmovie.livingwind.client.PhysicsWind::tick);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) -> InstrumentClient.tick(net.minecraft.client.Minecraft.getInstance().screen != null, message -> net.minecraft.client.Minecraft.getInstance().gui.setOverlayMessage(message, false)));
        NeoForge.EVENT_BUS.addListener(CreateWindmillTooltip::onTooltip);
        modBus.addListener(LivingWindClient::registerParticleProviders);
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) ->
            event.register((stack, index) -> index == 0 ? 0xFF000000 | com.macatmovie.livingwind.item.BalloonItem.color(stack) : -1,
                ModItems.BALLOON.get()));
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) ->
            event.register((stack, index) -> index == 0 && !com.macatmovie.livingwind.item.ConfettiItem.mixed(stack)
                    ? 0xFF000000 | com.macatmovie.livingwind.item.BalloonItem.color(stack) : -1, ModItems.CONFETTI.get()));
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) ->
            event.register(com.macatmovie.livingwind.kite.KiteItem::tint, ModItems.KITE.get()));
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) ->
            event.register((stack, index) -> 0xFF000000 | com.macatmovie.livingwind.flag.FlagItem.color(stack),
                ModItems.FLAG.get()));
        modBus.addListener(LivingWindClient::registerBlockEntityRenderers);
        modBus.addListener(LivingWindClient::registerClientExtensions);
        modBus.addListener(LivingWindClient::registerClientReloadListeners);
        modBus.addListener(LivingWindClient::registerGuiLayers);
        CosyCrittersCompat.register();
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) ->
            event.enqueueWork(() -> {
                net.minecraft.client.renderer.item.ItemProperties.register(ModItems.CONFETTI.get(), LivingWind.id("mixed"),
                    (stack, level, owner, seed) -> com.macatmovie.livingwind.item.ConfettiItem.mixed(stack) ? 1f : 0f);
                com.macatmovie.livingwind.client.compat.FwaSwingDriverCompat.register();
                net.minecraft.client.renderer.item.ItemProperties.register(ModItems.KITE.get(), LivingWind.id("kite_out"),
                    (stack, level, owner, seed) -> com.macatmovie.livingwind.kite.KiteItem.link(stack) == null ? 0F : 1F);
                for (var item : new net.minecraft.world.item.Item[]{ModItems.WIND_COMPASS.get(), ModItems.ANEMOMETER.get(), ModItems.PINWHEEL.get()}) {
                    net.minecraft.client.renderer.item.ItemProperties.register(item, LivingWind.id("instrument_frame"), (stack, level, owner, seed) -> InstrumentClient.modelFrame(stack,level,owner)/32f);
                }
                com.macatmovie.livingwind.client.shader.LivingWindShaderBridge.recoverPreviouslyPatchedPacks(
                    net.minecraft.client.Minecraft.getInstance().gameDirectory.toPath().resolve("shaderpacks"));
            }));
        com.macatmovie.livingwind.compat.SableInstrumentSetup.client();
    }

    private static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> WindFoliageColorCache.clear());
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
        event.registerEntityRenderer(com.macatmovie.livingwind.balloon.BalloonTypes.KITE.get(), com.macatmovie.livingwind.client.instrument.KiteRenderer::new);
        event.registerEntityRenderer(com.macatmovie.livingwind.balloon.BalloonTypes.LOOSE.get(),
            com.macatmovie.livingwind.client.instrument.LooseBalloonRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLAG.get(), com.macatmovie.livingwind.client.instrument.FlagRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BALLOON_BUNCH.get(), com.macatmovie.livingwind.client.instrument.BalloonRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.PINWHEEL.get(), PinwheelRenderer::new);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new com.macatmovie.livingwind.client.instrument.HeldBalloonSway(), ModItems.BALLOON.get());
        event.registerItem(new IClientItemExtensions() {
            private final com.macatmovie.livingwind.client.instrument.InstrumentItemRenderer renderer = new com.macatmovie.livingwind.client.instrument.InstrumentItemRenderer();
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return renderer; }
        }, ModItems.WIND_COMPASS.get(), ModItems.ANEMOMETER.get(), ModItems.PINWHEEL.get());

        // One shared custom renderer for both block-items, installed only on physical clients.
        event.registerItem(new IClientItemExtensions() {
            private final WindmillItemRenderer renderer = new WindmillItemRenderer();
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return renderer; }
        }, ModItems.WINDMILL.get(), ModItems.REDSTONE_WINDMILL.get(), ModItems.WIND_VANE.get(), ModItems.BIRD_WIND_VANE.get(), ModItems.REDSTONE_WIND_VANE.get());
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(LivingWind.id("debug_hud"), WindDebugHud::render);
    }
}
