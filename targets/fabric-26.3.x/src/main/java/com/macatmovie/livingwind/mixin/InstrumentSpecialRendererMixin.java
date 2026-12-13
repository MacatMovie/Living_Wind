package com.macatmovie.livingwind.mixin;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.client.instrument.InstrumentItemRenderer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SpecialModelRenderers.class)
public abstract class InstrumentSpecialRendererMixin {
    @Shadow @Final private static ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> ID_MAPPER;
    @Inject(method="bootstrap",at=@At("TAIL"))
    private static void livingwind$registerInstrumentRenderer(CallbackInfo ci){ID_MAPPER.put(LivingWind.id("instrument"),InstrumentItemRenderer.Unbaked.CODEC);}
}
