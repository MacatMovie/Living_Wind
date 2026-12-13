package com.macatmovie.livingwind.mixin;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.client.instrument.InstrumentFrameProperty;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(RangeSelectItemModelProperties.class)
public abstract class InstrumentFramePropertyMixin {
    @Shadow @Final private static ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends RangeSelectItemModelProperty>> ID_MAPPER;
    @Inject(method="bootstrap",at=@At("TAIL"))
    private static void livingwind$registerInstrumentProperty(CallbackInfo ci){ID_MAPPER.put(LivingWind.id("instrument_frame"),InstrumentFrameProperty.CODEC);}
}
