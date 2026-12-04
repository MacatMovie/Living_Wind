package com.macatmovie.livingwind;

import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.client.ClientWindEvents;
import com.macatmovie.livingwind.client.WindDebugHud;
import com.macatmovie.livingwind.client.WindFoliageColorCache;
import com.macatmovie.livingwind.client.gui.FabricSettingsScreen;
import com.macatmovie.livingwind.client.particle.AmbientPixelParticle;
import com.macatmovie.livingwind.client.particle.WindLeafParticle;
import com.macatmovie.livingwind.client.particle.WindStreakParticle;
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
        com.macatmovie.livingwind.client.shader.LivingWindShaderBridge.setGameDirectory(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir());
        // Client-only settings must never be loaded during dedicated-server initialization.
        ClientWindConfig.SPEC.load("livingwind-clientedition-client-fabric.json");
        com.macatmovie.livingwind.config.WindConfig.SPEC.load("livingwind-clientedition-wind-fabric.json");
        com.macatmovie.livingwind.client.ClientWindCommands.register();
        net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TAGS_LOADED.register((registries, fromServer) -> { if (fromServer) com.macatmovie.livingwind.client.LocalEmitterTags.invalidate(); });
        HudRenderCallback.EVENT.register(WindDebugHud::render);
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override public ResourceLocation getFabricId() { return LivingWind.id("foliage_color_cache"); }
            @Override public void onResourceManagerReload(ResourceManager manager) { WindFoliageColorCache.clear(); com.macatmovie.livingwind.client.LocalEmitterTags.invalidate(); com.macatmovie.livingwind.client.LocalWindParticles.invalidate(); }
        });
        KeyMapping settingsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.livingwind.open_settings", GLFW.GLFW_KEY_F8, "key.categories.livingwind"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // FWA installs its SwingDrivers during client setup. Register after all
            // Fabric client entrypoints have run, without a hard dependency.
            com.macatmovie.livingwind.client.compat.FwaSwingDriverCompat.register();
            ClientWindEvents.onClientTick();
            while (settingsKey.consumeClick()) client.setScreen(new FabricSettingsScreen(client.screen));
        });
    }
}
