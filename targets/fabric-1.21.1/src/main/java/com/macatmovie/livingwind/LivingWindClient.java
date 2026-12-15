package com.macatmovie.livingwind;

import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.client.ClientWindEvents;
import com.macatmovie.livingwind.client.CreateWindmillTooltip;
import com.macatmovie.livingwind.client.WindDebugHud;
import com.macatmovie.livingwind.client.WindFoliageColorCache;
import com.macatmovie.livingwind.client.gui.FabricSettingsScreen;
import com.macatmovie.livingwind.client.particle.AmbientPixelParticle;
import com.macatmovie.livingwind.client.particle.WindLeafParticle;
import com.macatmovie.livingwind.client.particle.WindStreakParticle;
import com.macatmovie.livingwind.client.vane.WindVaneRenderer;
import com.macatmovie.livingwind.client.windmill.WindmillRenderer;
import com.macatmovie.livingwind.client.windmill.WindmillItemRenderer;
import com.macatmovie.livingwind.network.ClientWindNetworking;
import com.macatmovie.livingwind.registry.ModParticles;
import com.macatmovie.livingwind.client.instrument.PinwheelRenderer;
import com.macatmovie.livingwind.client.instrument.InstrumentClient;
import com.macatmovie.livingwind.registry.ModBlockEntities;
import com.macatmovie.livingwind.registry.ModBlocks;
import com.macatmovie.livingwind.registry.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.glfw.GLFW;

public final class LivingWindClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(com.macatmovie.livingwind.balloon.BalloonTypes.LOOSE.get(),
            com.macatmovie.livingwind.client.instrument.LooseBalloonRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.BALLOON_BUNCH.get(), com.macatmovie.livingwind.client.instrument.BalloonRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register((stack,index) ->
            index==0 ? 0xFF000000 | com.macatmovie.livingwind.item.BalloonItem.color(stack) : -1,ModItems.BALLOON.get());
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register((stack,index) ->
            index==0 ? 0xFF000000 | com.macatmovie.livingwind.item.ConfettiItem.color(stack) : -1,ModItems.CONFETTI.get());
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler,client) ->
            com.macatmovie.livingwind.client.instrument.BalloonRenderer.clearClient());
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(com.macatmovie.livingwind.registry.KiteTypes.KITE.get(),
            com.macatmovie.livingwind.client.instrument.KiteRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register(com.macatmovie.livingwind.kite.KiteItem::tint,ModItems.KITE.get());
        net.minecraft.client.renderer.item.ItemProperties.register(ModItems.CONFETTI.get(),LivingWind.id("mixed"),(stack,level,owner,seed)->com.macatmovie.livingwind.item.ConfettiItem.mixed(stack)?1F:0F);
        net.minecraft.client.renderer.item.ItemProperties.register(ModItems.KITE.get(), LivingWind.id("kite_out"),
            (stack, level, owner, seed) -> com.macatmovie.livingwind.kite.KiteItem.link(stack) == null ? 0F : 1F);
        com.macatmovie.livingwind.client.shader.LivingWindShaderBridge.setGameDirectory(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir());
        // Client-only settings must never be loaded during dedicated-server initialization.
        ClientWindConfig.SPEC.load("livingwind-client-fabric.json");
        ClientWindNetworking.register();
        // Fabric does not use Forge/NeoForge's model JSON render_type hint.
        // Explicitly render the static, alpha-masked weather instruments as cutout.
        // The animated block entity parts use their own renderers.
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(),
            ModBlocks.WIND_VANE.get(),
            ModBlocks.BIRD_WIND_VANE.get(),
            ModBlocks.REDSTONE_WIND_VANE.get(),
            ModBlocks.WINDMILL.get(),
            ModBlocks.REDSTONE_WINDMILL.get());
        var particles = ParticleFactoryRegistry.getInstance();
        particles.register(ModParticles.AMBIENT_PIXEL.get(), AmbientPixelParticle.Provider::new);
        particles.register(ModParticles.WIND_STREAK.get(), WindStreakParticle.Provider::new);
        particles.register(ModParticles.WIND_LEAF.get(), WindLeafParticle.Provider::new);
        particles.register(ModParticles.WIND_NEEDLES.get(), WindLeafParticle.NeedlesProvider::new);
        particles.register(ModParticles.WIND_GRASS.get(), WindLeafParticle.GrassProvider::new);
        particles.register(ModParticles.WIND_PETAL.get(), WindLeafParticle.PetalProvider::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.WIND_VANE.get(), WindVaneRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.WINDMILL.get(), WindmillRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.PINWHEEL.get(), PinwheelRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register((stack, index) -> 0xFF000000 | com.macatmovie.livingwind.flag.FlagItem.color(stack), ModItems.FLAG.get());
        BlockEntityRendererRegistry.register(ModBlockEntities.FLAG.get(), com.macatmovie.livingwind.client.instrument.FlagRenderer::new);
        for (var item : new net.minecraft.world.item.Item[]{ModItems.WIND_COMPASS.get(), ModItems.ANEMOMETER.get(), ModItems.PINWHEEL.get()}) {
            net.minecraft.client.renderer.item.ItemProperties.register(item, LivingWind.id("instrument_frame"), (stack, level, owner, seed) -> InstrumentClient.modelFrame(stack,level,owner)/32f);
        }
        var instrumentRenderer = new com.macatmovie.livingwind.client.instrument.InstrumentItemRenderer();
        for (var item : new net.minecraft.world.item.Item[]{ModItems.WIND_COMPASS.get(), ModItems.ANEMOMETER.get(), ModItems.PINWHEEL.get()})
            BuiltinItemRendererRegistry.INSTANCE.register(item, instrumentRenderer::renderByItem);
        WindmillItemRenderer itemRenderer = new WindmillItemRenderer();
        BuiltinItemRendererRegistry.INSTANCE.register(ModItems.WINDMILL.get(), itemRenderer::renderByItem);
        BuiltinItemRendererRegistry.INSTANCE.register(ModItems.REDSTONE_WINDMILL.get(), itemRenderer::renderByItem);
        for (var item : new net.minecraft.world.item.Item[]{ModItems.WIND_VANE.get(), ModItems.BIRD_WIND_VANE.get(), ModItems.REDSTONE_WIND_VANE.get()})
            BuiltinItemRendererRegistry.INSTANCE.register(item, itemRenderer::renderByItem);
        HudRenderCallback.EVENT.register(WindDebugHud::render);
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> CreateWindmillTooltip.onTooltip(stack, lines));
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override public ResourceLocation getFabricId() { return LivingWind.id("foliage_color_cache"); }
            @Override public void onResourceManagerReload(ResourceManager manager) { WindFoliageColorCache.clear(); }
        });
        KeyMapping settingsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.livingwind.open_settings", GLFW.GLFW_KEY_F8, "key.categories.livingwind"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // FWA installs its SwingDrivers during client setup. Register after all
            // Fabric client entrypoints have run, without a hard dependency.
            com.macatmovie.livingwind.client.compat.FwaSwingDriverCompat.register();
            ClientWindEvents.onClientTick();
            InstrumentClient.tick(client.screen != null, message -> client.gui.setOverlayMessage(message, false));
            while (settingsKey.consumeClick()) client.setScreen(new FabricSettingsScreen(client.screen));
        });
    }
}
