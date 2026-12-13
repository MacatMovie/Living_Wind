package com.macatmovie.livingwind.client.instrument;
import com.macatmovie.livingwind.LivingWind;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import java.util.function.Consumer;

/** Snapshot animation during extraction, submit only immutable mesh and angle data. */
public final class InstrumentItemRenderer implements SpecialModelRenderer<InstrumentClient.Visual> {
    private static final Identifier PIN=LivingWind.id("textures/item/pinwheel_default.png"), PIN_TINT=LivingWind.id("textures/item/pinwheel_untinted.png"), VANE=LivingWind.id("textures/item/handheld_wind_vane.png"), ANEM=LivingWind.id("textures/item/anemometer.png");
    private final boolean animated, weather;
    private InstrumentItemRenderer(boolean animated, boolean weather) { this.animated=animated; this.weather=weather; }
    @Override public InstrumentClient.Visual extractArgument(ItemStack item) {
        if (weather) return HeldWeatherMotion.snapshot(item, animated);
        if (animated) return InstrumentClient.visual(item);
        int kind=item.is(com.macatmovie.livingwind.registry.ModItems.PINWHEEL.get())?0:item.is(com.macatmovie.livingwind.registry.ModItems.WIND_COMPASS.get())?1:2;
        return InstrumentClient.still(item,kind);
    }
    @Override public void getExtents(Consumer<Vector3fc> output) {
        // ItemTransform already centers the unit cube in 26.x. Bounds are local too.
        float lo=weather?-.75f:0f, hi=weather?1.75f:1f;
        for(int x=0;x<2;x++) for(int y=0;y<2;y++) for(int z=0;z<2;z++)
            output.accept(new Vector3f(x==0?lo:hi,y==0?0f:weather?2.5f:1.15f,z==0?lo:hi));
    }
    // The full two-pixel cup shells are double-sided here. The old one-pixel
    // reverse shells overlap half of each wall. Select once, never per frame.
    private static final float[][] CUPS = java.util.stream.IntStream.range(0, InstrumentMesh.ANEMOMETER_ROTOR.length)
        .filter(i -> !(i>=12 && i<17 || i>=27 && i<37))
        .mapToObj(i -> InstrumentMesh.ANEMOMETER_ROTOR[i]).toArray(float[][]::new);
    private static final float[][] ARROW = java.util.Arrays.copyOfRange(InstrumentMesh.VANE_ARROW,1,InstrumentMesh.VANE_ARROW.length);
    @Override public void submit(InstrumentClient.Visual v,PoseStack stack,SubmitNodeCollector collector,int light,int overlay,boolean foil,int outline) {
        if (v==null) return;
        renderModel(v,stack,collector,light,overlay);
    }
    static void renderModel(InstrumentClient.Visual v,PoseStack stack,SubmitNodeCollector collector,int light,int overlay) {
        stack.pushPose();
        switch(v.kind()) {
            case 0 -> { draw(stack,collector,v.colors()<0?PIN:PIN_TINT,InstrumentMesh.PINWHEEL_BODY,light,overlay); pivot(stack,8,10.5f,9.5f,Axis.ZP,v.rotor()); drawRotor(stack,collector,v.colors()<0?PIN:PIN_TINT,v.colors(),light,overlay); }
            case 1 -> { draw(stack,collector,VANE,InstrumentMesh.VANE_BODY,light,overlay); pivot(stack,8,13,8,Axis.YP,v.vane()); draw(stack,collector,VANE,ARROW,light,overlay); }
            case 3 -> com.macatmovie.livingwind.client.vane.WindVaneRenderer.renderHeldBird(stack,collector,light,overlay,v.vane());
            case 4 -> com.macatmovie.livingwind.client.windmill.WindmillRenderer.renderHead(stack,collector,light,overlay,v.vane(),v.rotor());
            default -> { draw(stack,collector,ANEM,InstrumentMesh.ANEMOMETER_BODY,light,overlay); stack.pushPose(); pivot(stack,8,13,8,Axis.YP,v.rotor()); draw(stack,collector,ANEM,CUPS,light,overlay); stack.popPose(); pivot(stack,8,5.6f,10,Axis.ZP,v.needle()); draw(stack,collector,ANEM,InstrumentMesh.ANEMOMETER_NEEDLE,light,overlay); }
        }
        stack.popPose();
    }
    private static void drawRotor(PoseStack stack,SubmitNodeCollector collector,Identifier texture,int colors,int light,int overlay) {
        collector.submitCustomGeometry(stack,RenderTypes.entityCutout(texture),(pose,buffer)->PinwheelRenderer.drawColored(pose,buffer,InstrumentMesh.PINWHEEL_ROTOR,light,overlay,colors));
    }
    private static void pivot(PoseStack stack,float x,float y,float z,Axis axis,float degrees) { stack.translate(x/16f,y/16f,z/16f); stack.mulPose(new org.joml.Matrix4f().rotation(axis.rotationDegrees(degrees))); stack.translate(-x/16f,-y/16f,-z/16f); }
    private static void draw(PoseStack stack,SubmitNodeCollector collector,Identifier texture,float[][] mesh,int light,int overlay) {
        collector.submitCustomGeometry(stack,RenderTypes.entityCutout(texture),(pose,buffer)->PinwheelRenderer.draw(pose,buffer,mesh,light,overlay));
    }
    public record Unbaked(boolean animated, boolean weather) implements SpecialModelRenderer.Unbaked<InstrumentClient.Visual> {
        public static final MapCodec<Unbaked> CODEC=RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.optionalFieldOf("animated",true).forGetter(Unbaked::animated), Codec.BOOL.optionalFieldOf("weather",false).forGetter(Unbaked::weather)).apply(instance,Unbaked::new));
        @Override public InstrumentItemRenderer bake(SpecialModelRenderer.BakingContext context) { return new InstrumentItemRenderer(animated,weather); }
        @Override public MapCodec<Unbaked> type() { return CODEC; }
    }
}
