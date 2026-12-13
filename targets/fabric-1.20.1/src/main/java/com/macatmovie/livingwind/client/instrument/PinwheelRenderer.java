package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.block.entity.PinwheelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class PinwheelRenderer implements BlockEntityRenderer<PinwheelBlockEntity> {
    private static final ResourceLocation TEXTURE=LivingWind.id("textures/item/pinwheel_default.png");
    public PinwheelRenderer(BlockEntityRendererProvider.Context ignored) {}
    @Override public void render(PinwheelBlockEntity wheel,float partialTick,PoseStack stack,MultiBufferSource buffers,int light,int overlay) {
        if(wheel.getLevel()==null)return;
        PinwheelMotion.update(wheel,partialTick);
        var placement=wheel.placement(com.macatmovie.livingwind.config.ClientWindConfig.PINWHEEL_RANDOM_TILT.get());
        stack.pushPose();stack.translate(placement.x(),placement.y(),placement.z());stack.mulPose(placement.rotation());stack.translate(-.5f,0,-.5f);
        InstrumentItemRenderer.renderModel(new InstrumentClient.Visual(wheel.kind(),wheel.angle,wheel.vane,InstrumentMath.needle(wheel.gauge),wheel.colors),stack,buffers,light,overlay);stack.popPose();
    }
    static void draw(PoseStack stack,VertexConsumer consumer,float[][] quads,int light,int overlay){drawColored(stack.last(),consumer,quads,light,overlay,-1);}
    private static final int[] BLADE_ORDER={0,2,3,1};
    static void drawColored(PoseStack.Pose pose,VertexConsumer consumer,float[][] quads,int light,int overlay,int colors){
        for(int q=0;q<quads.length;q++){
            float[] quad=quads[q];int rgb=colors<0?0xffffff:com.macatmovie.livingwind.item.PinwheelColors.rgb(colors,BLADE_ORDER[q/2]);
            for(int i=0;i<32;i+=8)put(consumer,pose,quad[i]/16f,quad[i+1]/16f,quad[i+2]/16f,quad[i+3],quad[i+4],light,overlay,quad[i+5],quad[i+6],quad[i+7],rgb);
        }
    }
    private static void put(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                            float u, float v, int light, int overlay, float nx, float ny, float nz,int rgb) {
        consumer.vertex(pose.pose(), x, y, z).color((rgb>>>16)&255,(rgb>>>8)&255,rgb&255,255)
            .uv(u, v).overlayCoords(overlay).uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
    }
}
