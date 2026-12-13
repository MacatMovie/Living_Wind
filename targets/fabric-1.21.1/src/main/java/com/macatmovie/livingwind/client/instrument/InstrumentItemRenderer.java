package com.macatmovie.livingwind.client.instrument;
import com.macatmovie.livingwind.LivingWind;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Continuous render transforms applied to the original model groups. */
public final class InstrumentItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation PIN=LivingWind.id("textures/item/pinwheel_default.png"), PIN_TINT=LivingWind.id("textures/item/pinwheel_untinted.png"), VANE=LivingWind.id("textures/item/handheld_wind_vane.png"), ANEM=LivingWind.id("textures/item/anemometer.png");
    public InstrumentItemRenderer() { super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels()); }
    @Override public void renderByItem(ItemStack item,ItemDisplayContext context,PoseStack stack,MultiBufferSource buffers,int light,int overlay) {
        boolean hand=switch(context) {case FIRST_PERSON_LEFT_HAND,FIRST_PERSON_RIGHT_HAND,THIRD_PERSON_LEFT_HAND,THIRD_PERSON_RIGHT_HAND -> true; default -> false;};
        var v=InstrumentClient.visual(item);
        if (!hand) v=InstrumentClient.still(item,v.kind());
        renderModel(v,stack,buffers,light,overlay);
    }
    static void renderModel(InstrumentClient.Visual v,PoseStack stack,MultiBufferSource buffers,int light,int overlay) {
        stack.pushPose();
        switch(v.kind()) {
            case 0 -> { draw(stack,buffers,v.colors()<0?PIN:PIN_TINT,InstrumentMesh.PINWHEEL_BODY,light,overlay); pivot(stack,8,10.5f,9.5f,Axis.ZP,v.rotor()); drawRotor(stack,buffers,v.colors()<0?PIN:PIN_TINT,v.colors(),light,overlay); }
            case 1 -> { draw(stack,buffers,VANE,InstrumentMesh.VANE_BODY,light,overlay); pivot(stack,8,13,8,Axis.YP,v.vane()); draw(stack,buffers,VANE,InstrumentMesh.VANE_ARROW,light,overlay); }
            default -> { draw(stack,buffers,ANEM,InstrumentMesh.ANEMOMETER_BODY,light,overlay); stack.pushPose(); pivot(stack,8,13,8,Axis.YP,v.rotor()); draw(stack,buffers,ANEM,InstrumentMesh.ANEMOMETER_ROTOR,light,overlay); stack.popPose(); pivot(stack,8,5.6f,10,Axis.ZP,v.needle()); draw(stack,buffers,ANEM,InstrumentMesh.ANEMOMETER_NEEDLE,light,overlay); }
        }
        stack.popPose();
    }
    private static void drawRotor(PoseStack stack,MultiBufferSource buffers,ResourceLocation texture,int colors,int light,int overlay) {
        PinwheelRenderer.drawColored(stack.last(),buffers.getBuffer(RenderType.entityCutout(texture)),InstrumentMesh.PINWHEEL_ROTOR,light,overlay,colors);
    }
    private static void pivot(PoseStack stack,float x,float y,float z,Axis axis,float degrees) { stack.translate(x/16f,y/16f,z/16f); stack.mulPose(axis.rotationDegrees(degrees)); stack.translate(-x/16f,-y/16f,-z/16f); }
    private static void draw(PoseStack stack,MultiBufferSource buffers,ResourceLocation texture,float[][] mesh,int light,int overlay) { PinwheelRenderer.draw(stack,buffers.getBuffer(RenderType.entityCutout(texture)),mesh,light,overlay); }
}
