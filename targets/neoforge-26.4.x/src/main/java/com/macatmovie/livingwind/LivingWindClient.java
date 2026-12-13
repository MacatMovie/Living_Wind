package com.macatmovie.livingwind;

import com.macatmovie.livingwind.client.ClientWindEvents;
import com.macatmovie.livingwind.client.CreateWindmillTooltip;
import com.macatmovie.livingwind.client.CosyCrittersCompat;
import com.macatmovie.livingwind.client.WindFoliageColorCache;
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
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.macatmovie.livingwind.client.instrument.InstrumentFrameProperty;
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
        modBus.addListener(LivingWindClient::registerClientRegistries);
        modBus.addListener(LivingWindClient::registerClientReloadListeners);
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

    private static void registerClientRegistries(RegisterEvent event) {
        event.register(ClientRegistries.PARTICLE_PROVIDER, LivingWind.id("ambient_pixel"), () ->
            ParticleResources.instantiateSpriteParticleRegistration(ModParticles.AMBIENT_PIXEL.get(), AmbientPixelParticle.Provider::new));
        event.register(ClientRegistries.PARTICLE_PROVIDER, LivingWind.id("wind_streak"), () ->
            ParticleResources.instantiateSpriteParticleRegistration(ModParticles.WIND_STREAK.get(), WindStreakParticle.Provider::new));
        event.register(ClientRegistries.PARTICLE_PROVIDER, LivingWind.id("wind_leaf"), () ->
            ParticleResources.instantiateSpriteParticleRegistration(ModParticles.WIND_LEAF.get(), WindLeafParticle.Provider::new));
        event.register(ClientRegistries.PARTICLE_PROVIDER, LivingWind.id("wind_needles"), () ->
            ParticleResources.instantiateSpriteParticleRegistration(ModParticles.WIND_NEEDLES.get(), WindLeafParticle.NeedlesProvider::new));
        event.register(ClientRegistries.PARTICLE_PROVIDER, LivingWind.id("wind_grass"), () ->
            ParticleResources.instantiateSpriteParticleRegistration(ModParticles.WIND_GRASS.get(), WindLeafParticle.GrassProvider::new));
        event.register(ClientRegistries.PARTICLE_PROVIDER, LivingWind.id("wind_petal"), () ->
            ParticleResources.instantiateSpriteParticleRegistration(ModParticles.WIND_PETAL.get(), WindLeafParticle.PetalProvider::new));
        registerRenderer(event, "wind_vane", WindVaneRenderer::new);
        registerRenderer(event, "windmill", WindmillRenderer::new);
        registerRenderer(event, "pinwheel", PinwheelRenderer::new);
        registerRenderer(event, "flag", com.macatmovie.livingwind.client.instrument.FlagRenderer::new);
        registerRenderer(event, "balloon_bunch", com.macatmovie.livingwind.client.instrument.BalloonRenderer::new);
        event.register(ClientRegistries.ENTITY_RENDERER,LivingWind.id("kite"),()->(net.minecraft.client.renderer.entity.EntityRendererProvider<com.macatmovie.livingwind.kite.KiteEntity>) com.macatmovie.livingwind.client.instrument.KiteRenderer::new);
        event.register(ClientRegistries.ENTITY_RENDERER,LivingWind.id("loose_balloons"),()->(net.minecraft.client.renderer.entity.EntityRendererProvider<com.macatmovie.livingwind.balloon.LooseBalloons>) com.macatmovie.livingwind.client.instrument.LooseBalloonRenderer::new);
        event.register(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, LivingWind.id("instrument"), () -> com.macatmovie.livingwind.client.instrument.InstrumentItemRenderer.Unbaked.CODEC);
        event.register(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, LivingWind.id("instrument_frame"), () -> InstrumentFrameProperty.CODEC);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerRenderer(RegisterEvent event, String id, BlockEntityRendererProvider<T, S> provider) {
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, LivingWind.id(id), () -> provider);
    }

}
