package com.macatmovie.livingwind;

import com.macatmovie.livingwind.client.CosyCrittersCompat;
import com.macatmovie.livingwind.client.WindFoliageColorCache;
import com.macatmovie.livingwind.client.gui.LivingWindConfigScreen;
import com.macatmovie.livingwind.client.particle.AmbientPixelParticle;
import com.macatmovie.livingwind.client.particle.WindStreakParticle;
import com.macatmovie.livingwind.client.particle.WindLeafParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = LivingWind.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class LivingWindClient {
    private LivingWindClient() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new LivingWindConfigScreen(parent))
            );
            CosyCrittersCompat.register();
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ClientTickEvent tick) -> { if (tick.phase == net.minecraftforge.event.TickEvent.Phase.END) com.macatmovie.livingwind.client.ClientWindEvents.onClientTick(); });
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.macatmovie.livingwind.client.ClientWindCommands::register);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TagsUpdatedEvent tagEvent) -> com.macatmovie.livingwind.client.LocalEmitterTags.invalidate());
            com.macatmovie.livingwind.client.compat.FwaSwingDriverCompat.register();
            com.macatmovie.livingwind.client.shader.LivingWindShaderBridge.recoverPreviouslyPatchedPacks(
                net.minecraft.client.Minecraft.getInstance().gameDirectory.toPath().resolve("shaderpacks"));
        });
    }

    @SubscribeEvent
    public static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> { WindFoliageColorCache.clear(); com.macatmovie.livingwind.client.LocalEmitterTags.invalidate(); com.macatmovie.livingwind.client.LocalWindParticles.invalidate(); });
    }

}
