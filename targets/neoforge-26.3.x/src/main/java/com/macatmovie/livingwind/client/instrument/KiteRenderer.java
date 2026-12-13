package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.kite.KiteEntity;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.*;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
public final class KiteRenderer extends EntityRenderer<KiteEntity,KiteRenderer.State> {
    private static final Identifier LINE = LivingWind.id("textures/entity/kite_line.png");
    private final ItemModelResolver resolver;
    public KiteRenderer(EntityRendererProvider.Context context) {
        super(context);
        resolver=context.getItemModelResolver();
    }
    public static final class State extends EntityRenderState {
        final ItemStackRenderState model = new ItemStackRenderState();
        Vec3 end;
        float heading, clock;
        boolean grounded;
        int phase;
    }
    // 26.x has both versions of this hook across releases. Keep the normal
    // distance check and test the whole string, including slack and sail travel.
    protected AABB getBoundingBoxForCulling(KiteEntity kite) {
        return getBoundingBoxForCulling(kite,1f);
    }
    protected AABB getBoundingBoxForCulling(KiteEntity kite,float partial) {
        return new AABB(kite.visualPosition(partial),kite.anchor(partial)).inflate(3.2);
    }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(KiteEntity kite,State out,float partial) {
        super.extractRenderState(kite,out,partial);
        out.grounded=kite.onGround();
        Vec3 origin=kite.visualPosition(partial);
        out.x=origin.x; out.y=origin.y; out.z=origin.z;
        out.end=kite.anchor(partial).subtract(origin).subtract(0,out.grounded?.48:0,0);
        out.heading=kite.visualHeading(partial);
        out.clock=kite.tickCount+partial;
        out.phase=kite.getId();
        resolver.updateForNonLiving(out.model,kite.modelStack(),ItemDisplayContext.NONE,kite);
    }
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera) {
        Vec3 end=state.end;
        double length=end.length(), groundClearance=state.grounded?.48:0;
        int light=state.lightCoords;
        float time=state.clock;
        pose.pushPose();
        pose.translate(0, groundClearance, 0);
        if (length <= KiteEntity.LINE+3 && length>.01) collector.submitCustomGeometry(pose,RenderTypes.entityCutout(LINE),(matrix,out)->drawLine(end,matrix,out,light,time));
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(state.heading)));
        float taut=(float)Math.min(1,length/KiteEntity.LINE);
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.ZP.rotationDegrees((float)Math.sin((time)*.14 + state.phase)*(2+3*taut))));
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.XP.rotationDegrees(state.grounded ? 84F : 48F + 25F * taut)));
        pose.scale(2.35F,2.35F,2.35F);
        // ItemRenderer centers the 16-unit model on (8,8,8). Put the spar
        // intersection (8,16.3,8.55) at the rope endpoint before rotating the sail.
        pose.translate(0, -8.3 / 16, -.55 / 16);
        state.model.submit(pose,collector,light,OverlayTexture.NO_OVERLAY,0);
        pose.popPose();
    }
    private static void drawLine(Vec3 end,PoseStack.Pose matrix,VertexConsumer consumer,int light,double time) {

        double slack=Math.max(0,KiteEntity.LINE-end.length());
        double sag=Math.min(1.5,slack*.22);
        double horizontal=Math.max(.001,end.horizontalDistance());
        double px=-end.z/horizontal, pz=end.x/horizontal;
        double x=0,y=0,z=0;
        for(int i=1;i<=12;i++) {
            double t=i/12.0, bend=4*t*(1-t);
            double wave=bend*Math.min(.23,slack*.09)*Math.sin(time*.06+t*4);
            double nx=end.x*t+px*wave, ny=Math.max(Math.min(0,end.y)-.1,end.y*t-sag*bend), nz=end.z*t+pz*wave;
            strip(matrix,consumer,x,y,z,nx,ny,nz, .027,0,light,i);
            strip(matrix,consumer,x,y,z,nx,ny,nz,0,.027,light,i);
            x=nx;y=ny;z=nz;
        }
    }
    private static void strip(PoseStack.Pose pose,VertexConsumer out,double x,double y,double z,
                              double nx,double ny,double nz,double wx,double wz,int light,int segment) {
        vertex(pose,out,x-wx,y,z-wz,light,0,segment-1);vertex(pose,out,x+wx,y,z+wz,light,1,segment-1);
        vertex(pose,out,nx+wx,ny,nz+wz,light,1,segment);vertex(pose,out,nx-wx,ny,nz-wz,light,0,segment);
    }
    private static void vertex(PoseStack.Pose pose,VertexConsumer out,double x,double y,double z,int light,float u,float v) {
        out.addVertex(pose.pose(),(float)x,(float)y,(float)z).setColor(-1).setUv(u,v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,0,1,0);
    }
}
