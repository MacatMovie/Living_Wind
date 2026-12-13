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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;

public final class KiteRenderer extends EntityRenderer<KiteEntity> {
    private static final ResourceLocation LINE = LivingWind.id("textures/entity/kite_line.png");
    public KiteRenderer(EntityRendererProvider.Context context) { super(context); }
    @Override public ResourceLocation getTextureLocation(KiteEntity kite) { return LINE; }
    @Override public boolean shouldRender(KiteEntity kite,Frustum frustum,double x,double y,double z) {
        return kite.shouldRender(x,y,z) && frustum.isVisible(new AABB(kite.position(),kite.anchor()).inflate(3.2));
    }
    @Override public void render(KiteEntity kite,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light) {
        Vec3 origin=kite.getPosition(partial);
        Vec3 end=kite.anchor(partial).subtract(origin);
        double groundClearance = kite.onGround() ? .48 : 0;
        end = end.subtract(0, groundClearance, 0);
        double length=end.length();
        pose.pushPose();
        pose.translate(0, groundClearance, 0);
        if (length <= KiteEntity.LINE+3 && length>.01) drawLine(end,pose,buffers,light,kite.tickCount+partial);
        pose.mulPose(Axis.YP.rotationDegrees(net.minecraft.util.Mth.rotLerp(partial, kite.yRotO, kite.getYRot())));
        float taut=(float)Math.min(1,length/KiteEntity.LINE);
        pose.mulPose(Axis.ZP.rotationDegrees((float)Math.sin((kite.tickCount+partial)*.14 + kite.getId())*(2+3*taut)));
        pose.mulPose(Axis.XP.rotationDegrees(kite.onGround() ? 84F : 48F + 25F * taut));
        pose.scale(2.35F,2.35F,2.35F);
        // ItemRenderer centers the 16-unit model on (8,8,8). Put the spar
        // intersection (8,16.3,8.55) at the rope endpoint before rotating the sail.
        pose.translate(0, -8.3 / 16, -.55 / 16);
        Minecraft.getInstance().getItemRenderer().renderStatic(kite.modelStack(),ItemDisplayContext.NONE,light,OverlayTexture.NO_OVERLAY,
            pose,buffers,kite.level(),kite.getId());
        pose.popPose();
    }
    private static void drawLine(Vec3 end,PoseStack poses,MultiBufferSource buffers,int light,double time) {
        var consumer=buffers.getBuffer(RenderType.entityCutoutNoCull(LINE));
        double slack=Math.max(0,KiteEntity.LINE-end.length());
        double sag=Math.min(1.5,slack*.22);
        double horizontal=Math.max(.001,end.horizontalDistance());
        double px=-end.z/horizontal, pz=end.x/horizontal;
        double x=0,y=0,z=0;
        for(int i=1;i<=12;i++) {
            double t=i/12.0, bend=4*t*(1-t);
            double wave=bend*Math.min(.23,slack*.09)*Math.sin(time*.06+t*4);
            double nx=end.x*t+px*wave, ny=Math.max(Math.min(0,end.y)-.1,end.y*t-sag*bend), nz=end.z*t+pz*wave;
            strip(poses.last(),consumer,x,y,z,nx,ny,nz, .027,0,light,i);
            strip(poses.last(),consumer,x,y,z,nx,ny,nz,0,.027,light,i);
            x=nx;y=ny;z=nz;
        }
    }
    private static void strip(PoseStack.Pose pose,VertexConsumer out,double x,double y,double z,
                              double nx,double ny,double nz,double wx,double wz,int light,int segment) {
        vertex(pose,out,x-wx,y,z-wz,light,0,segment-1);vertex(pose,out,x+wx,y,z+wz,light,1,segment-1);
        vertex(pose,out,nx+wx,ny,nz+wz,light,1,segment);vertex(pose,out,nx-wx,ny,nz-wz,light,0,segment);
    }
    private static void vertex(PoseStack.Pose pose,VertexConsumer out,double x,double y,double z,int light,float u,float v) {
        out.vertex(pose.pose(),(float)x,(float)y,(float)z).color(-1).uv(u,v)
            .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(),0,1,0).endVertex();
    }
}
