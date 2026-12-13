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
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;

public final class FlagRenderer implements BlockEntityRenderer<FlagEntity,FlagRenderer.State> {
    private static final Identifier CLOTH = LivingWind.id("textures/block/pennant_cloth.png");
    private static final class Heading {
        float worldBearing;
        double lastTime = Double.NaN;
    }
    private final java.util.WeakHashMap<FlagEntity, Heading> headings = new java.util.WeakHashMap<>();

    public FlagRenderer(BlockEntityRendererProvider.Context context) {}

    public static final class State extends BlockEntityRenderState {
        int dx,dz; int[] colors; float yaw,breeze; double phase; boolean valid;
    }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(FlagEntity flag,State out,float partial,Vec3 camera,ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(flag,out,partial,camera,overlay);
        var state=flag.getBlockState();
        out.valid=flag.getLevel()!=null && state.getBlock() instanceof FlagBlock;
        if(!out.valid)return;
        var block=(FlagBlock)state.getBlock();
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
        out.dx=face.getStepX(); out.dz=face.getStepZ(); out.colors=flag.palette();
        out.yaw=yaw;out.breeze=breeze;out.phase=phase;
    }
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera) {
        if(!state.valid)return;
        pose.pushPose();
        pose.translate(.5-state.dx,.94,.5-state.dz);
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(-state.yaw)));
        float breeze=state.breeze; double phase=state.phase; int[] colors=state.colors; int light=state.lightCoords;
        collector.submitCustomGeometry(pose,RenderTypes.entityCutout(CLOTH),(matrix,cloth)-> draw(matrix,cloth,breeze,phase,colors,light));
        pose.popPose();
    }
    private static void draw(PoseStack.Pose matrix,VertexConsumer cloth,float breeze,double phase,int[] colors,int light) {
        float lastX=0,lastZ=0,lastY=0,lastHalf=.35f;
        int overlay=OverlayTexture.NO_OVERLAY;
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
            vertex(matrix,cloth,lastX,lastY,lastZ,prev,0,rgb,light,overlay,nx,nz);
            vertex(matrix,cloth,lastX,lastY-2*lastHalf,lastZ,prev,1,rgb,light,overlay,nx,nz);
            vertex(matrix,cloth,x,y-.35f-half,z,u,1,rgb,light,overlay,nx,nz);
            vertex(matrix,cloth,x,y-.35f+half,z,u,0,rgb,light,overlay,nx,nz);
            lastX=x;lastZ=z;lastY=y-.35f+half;lastHalf=half;
        }
    }
    private static void vertex(PoseStack.Pose pose,VertexConsumer out,float x,float y,float z,float u,float v,int color,int light,int overlay,float nx,float nz) {
        out.addVertex(pose.pose(),x,y,z).setColor(color).setUv(u,v).setOverlay(overlay).setLight(light).setNormal(pose,nx,0,nz);
    }
}
