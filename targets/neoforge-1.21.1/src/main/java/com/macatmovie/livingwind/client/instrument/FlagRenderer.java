package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.compat.InstrumentSpatialContext;
import com.macatmovie.livingwind.flag.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

public final class FlagRenderer implements BlockEntityRenderer<FlagEntity> {
    private static final ResourceLocation CLOTH = LivingWind.id("textures/block/pennant_cloth.png");
    private static final class Heading {
        float worldBearing;
        double lastTime = Double.NaN;
    }
    private final java.util.WeakHashMap<FlagEntity, Heading> headings = new java.util.WeakHashMap<>();

    public FlagRenderer(BlockEntityRendererProvider.Context context) {}
    @Override public AABB getRenderBoundingBox(FlagEntity flag) { return new AABB(flag.getBlockPos()).inflate(5); }

    @Override public void render(FlagEntity flag,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        var state=flag.getBlockState();
        if (!(state.getBlock() instanceof FlagBlock block) || flag.getLevel()==null) return;
        var face=state.getValue(FlagBlock.FACE);
        var support=flag.getBlockPos().relative(face.getOpposite());
        var frame=InstrumentSpatialContext.at(flag.getLevel(),support,partial);
        var pos=frame.worldPosition();
        float exposure=frame.moving()?WindShelter.exposureAt(pos):WindShelter.exposureForStaticAnimation(pos.above());
        float strength=ClientWindState.hasServerState() && !ClientWindState.dimensionWindDisabled()
            ? Math.max(0,ClientWindState.strengthAt(pos.getX()+.5,pos.getY()+1,pos.getZ()+.5)*exposure) : 0;
        float breeze=strength/(strength+.35f);
        double time=InstrumentAnimationClock.now();
        var heading=headings.computeIfAbsent(flag, ignored -> new Heading());
        float target=ClientWindState.directionDegrees();
        if (!Double.isFinite(heading.lastTime)) heading.worldBearing=target;
        else if (strength>.015f) {
            double elapsed = Math.min(1.5, Math.max(0, time-heading.lastTime));
            float delta = net.minecraft.util.Mth.wrapDegrees(target-heading.worldBearing);
            float maxTurn = (float)(elapsed * (3 + 5*breeze));
            float turn = delta * (float)(1-Math.exp(-elapsed*(.06+.08*breeze)));
            heading.worldBearing += Math.max(-maxTurn,Math.min(maxTurn,turn));
        }
        heading.lastTime=time;
        float yaw=frame.localBearing(heading.worldBearing);
        double phase=time*.22 + (support.asLong() & 255);
        pose.pushPose();
        pose.translate(.5-face.getStepX(),.94,.5-face.getStepZ());
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        
        var cloth=buffers.getBuffer(RenderType.entityCutoutNoCull(CLOTH));
        float lastX=0,lastZ=0,lastY=0,lastHalf=.35f;
        int[] colors=flag.palette();
        int strips = 8 * colors.length;
        for(int i=1;i<=strips;i++) {
            int rgb = colors[(i-1)/8] | 0xFF000000;
            float u=(float)i/strips;
            float x=(float)Math.sin(phase-u*7)*.14f*breeze*u;
            float z=(1+colors.length)*u*(.68f+.32f*breeze);
            float y=-(1-breeze)*.37f*u*u + .045f*breeze*u*(float)Math.cos(phase-u*7);
            float half=.35f*(1-u);
            float prev=(float)(i-1)/strips;
            float dx=x-lastX, dz=z-lastZ;
            float inverse=1/(float)Math.hypot(dx,dz);
            float nx=dz*inverse, nz=-dx*inverse;
            vertex(pose.last(),cloth,lastX,lastY,lastZ,prev,0,rgb,light,overlay,nx,nz);
            vertex(pose.last(),cloth,lastX,lastY-2*lastHalf,lastZ,prev,1,rgb,light,overlay,nx,nz);
            vertex(pose.last(),cloth,x,y-.35f-half,z,u,1,rgb,light,overlay,nx,nz);
            vertex(pose.last(),cloth,x,y-.35f+half,z,u,0,rgb,light,overlay,nx,nz);
            lastX=x;lastZ=z;lastY=y-.35f+half;lastHalf=half;
        }
        pose.popPose();
    }
    private static void vertex(PoseStack.Pose pose,VertexConsumer out,float x,float y,float z,float u,float v,int color,int light,int overlay,float nx,float nz) {
        out.addVertex(pose.pose(),x,y,z).setColor(color).setUv(u,v).setOverlay(overlay).setLight(light).setNormal(pose,nx,0,nz);
    }
}
