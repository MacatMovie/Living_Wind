package com.macatmovie.livingwind;

import com.macatmovie.livingwind.client.CosyCrittersCompat;
import com.macatmovie.livingwind.client.WindFoliageColorCache;
import com.macatmovie.livingwind.client.gui.LivingWindConfigScreen;
import com.macatmovie.livingwind.client.particle.AmbientPixelParticle;
import com.macatmovie.livingwind.client.particle.WindStreakParticle;
import com.macatmovie.livingwind.client.particle.WindLeafParticle;
import com.macatmovie.livingwind.registry.ModParticles;
import com.macatmovie.livingwind.client.instrument.PinwheelRenderer;
import com.macatmovie.livingwind.client.instrument.InstrumentClient;
import com.macatmovie.livingwind.registry.ModBlockEntities;
import com.macatmovie.livingwind.registry.ModItems;
import com.macatmovie.livingwind.client.vane.WindVaneRenderer;
import com.macatmovie.livingwind.client.windmill.WindmillRenderer;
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
    @SubscribeEvent
    public static void flagColors(net.minecraftforge.client.event.RegisterColorHandlersEvent.Item event) {
        event.register((stack, index) -> 0xFF000000 | com.macatmovie.livingwind.flag.FlagItem.color(stack), ModItems.FLAG.get());
        event.register(com.macatmovie.livingwind.kite.KiteItem::tint,ModItems.KITE.get());
        event.register((stack,index)->index==0 ? 0xff000000 | com.macatmovie.livingwind.item.BalloonItem.color(stack) : -1,ModItems.BALLOON.get());
        event.register((stack,index)->index==0 ? 0xff000000 | com.macatmovie.livingwind.item.ConfettiItem.color(stack) : -1,ModItems.CONFETTI.get());
    }
    private LivingWindClient() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
        net.minecraft.client.renderer.item.ItemProperties.register(ModItems.CONFETTI.get(),LivingWind.id("mixed"),(stack,level,owner,seed)->com.macatmovie.livingwind.item.ConfettiItem.mixed(stack)?1F:0F);
        net.minecraft.client.renderer.item.ItemProperties.register(ModItems.KITE.get(),LivingWind.id("kite_out"),
            (stack,level,owner,seed)->com.macatmovie.livingwind.kite.KiteItem.link(stack)==null ? 0F : 1F);
            ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new LivingWindConfigScreen(parent))
            );
            CosyCrittersCompat.register();
            for (var item : new net.minecraft.world.item.Item[]{ModItems.WIND_COMPASS.get(), ModItems.ANEMOMETER.get(), ModItems.PINWHEEL.get()}) {
                net.minecraft.client.renderer.item.ItemProperties.register(item, LivingWind.id("instrument_frame"), (stack, level, owner, seed) -> InstrumentClient.modelFrame(stack,level,owner)/32f);
            }
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ClientTickEvent e) -> { if(e.phase==net.minecraftforge.event.TickEvent.Phase.END) InstrumentClient.tick(net.minecraft.client.Minecraft.getInstance().screen != null, message -> net.minecraft.client.Minecraft.getInstance().gui.setOverlayMessage(message, false)); });
            com.macatmovie.livingwind.client.compat.FwaSwingDriverCompat.register();
            com.macatmovie.livingwind.client.shader.LivingWindShaderBridge.recoverPreviouslyPatchedPacks(
                net.minecraft.client.Minecraft.getInstance().gameDirectory.toPath().resolve("shaderpacks"));
        });
    }

    @SubscribeEvent
    public static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> WindFoliageColorCache.clear());
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.WIND_VANE.get(), WindVaneRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WINDMILL.get(), WindmillRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.PINWHEEL.get(), PinwheelRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLAG.get(), com.macatmovie.livingwind.client.instrument.FlagRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BALLOON_BUNCH.get(), com.macatmovie.livingwind.client.instrument.BalloonRenderer::new);
        event.registerEntityRenderer(com.macatmovie.livingwind.balloon.BalloonTypes.KITE.get(), com.macatmovie.livingwind.client.instrument.KiteRenderer::new);
        event.registerEntityRenderer(com.macatmovie.livingwind.balloon.BalloonTypes.LOOSE.get(), com.macatmovie.livingwind.client.instrument.LooseBalloonRenderer::new);
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.AMBIENT_PIXEL.get(), AmbientPixelParticle.Provider::new);
        event.registerSpriteSet(ModParticles.WIND_STREAK.get(), WindStreakParticle.Provider::new);
        event.registerSpriteSet(ModParticles.WIND_LEAF.get(), WindLeafParticle.Provider::new);
        event.registerSpriteSet(ModParticles.WIND_NEEDLES.get(), WindLeafParticle.NeedlesProvider::new);
        event.registerSpriteSet(ModParticles.WIND_GRASS.get(), WindLeafParticle.GrassProvider::new);
        event.registerSpriteSet(ModParticles.WIND_PETAL.get(), WindLeafParticle.PetalProvider::new);
    }
}
