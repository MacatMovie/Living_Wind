package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.block.entity.PinwheelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public final class PinwheelRenderer implements BlockEntityRenderer<PinwheelBlockEntity, PinwheelRenderer.State> {
    private static final Identifier TEXTURE=LivingWind.id("textures/item/pinwheel_default.png");
    public PinwheelRenderer(BlockEntityRendererProvider.Context ignored) {}
    public static final class State extends BlockEntityRenderState { InstrumentPlacement placement; InstrumentClient.Visual visual; boolean valid; }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(PinwheelBlockEntity wheel, State state, float partialTick, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(wheel,state,partialTick,cameraPosition,breakProgress);
        state.valid=wheel.getLevel()!=null;if(!state.valid)return;
        PinwheelMotion.update(wheel,partialTick);
        state.placement=wheel.placement(com.macatmovie.livingwind.config.ClientWindConfig.PINWHEEL_RANDOM_TILT.get());
        state.visual=new InstrumentClient.Visual(wheel.kind(),wheel.angle,wheel.vane,InstrumentMath.needle(wheel.gauge),wheel.colors);
    }
    @Override public void submit(State state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
        if(!state.valid)return;
        stack.pushPose();stack.translate(state.placement.x(),state.placement.y(),state.placement.z());
        stack.mulPose(new org.joml.Matrix4f().rotation(state.placement.rotation()));
        stack.translate(-.5f,0,-.5f);
        InstrumentItemRenderer.renderModel(state.visual,stack,collector,state.lightCoords,OverlayTexture.NO_OVERLAY);stack.popPose();
    }
    static void draw(PoseStack.Pose pose,VertexConsumer consumer,float[][] quads,int light,int overlay){drawColored(pose,consumer,quads,light,overlay,-1);}
    private static final int[] BLADE_ORDER={0,2,3,1};
    static void drawColored(PoseStack.Pose pose,VertexConsumer consumer,float[][] quads,int light,int overlay,int colors){
        // 26.x entityCutout draws both sides. Keep the first face of each blade pair.
        int stride = quads == InstrumentMesh.PINWHEEL_ROTOR ? 2 : 1;
        for(int q=0;q<quads.length;q+=stride){
            float[] quad=quads[q];int rgb=colors<0?0xffffff:com.macatmovie.livingwind.item.PinwheelColors.rgb(colors,BLADE_ORDER[q/2]);
            for(int i=0;i<32;i+=8)put(consumer,pose,quad[i]/16f,quad[i+1]/16f,quad[i+2]/16f,quad[i+3],quad[i+4],light,overlay,quad[i+5],quad[i+6],quad[i+7],rgb);
        }
    }
    private static void put(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                            float u, float v, int light, int overlay, float nx, float ny, float nz,int rgb) {
        consumer.addVertex(pose.pose(), x, y, z).setColor((rgb>>>16)&255,(rgb>>>8)&255,rgb&255,255)
            .setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
