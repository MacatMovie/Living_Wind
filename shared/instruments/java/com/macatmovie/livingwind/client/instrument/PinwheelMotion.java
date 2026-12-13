package com.macatmovie.livingwind.client.instrument;
import com.macatmovie.livingwind.block.entity.PinwheelBlockEntity;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.compat.InstrumentSpatialContext;
import com.macatmovie.livingwind.config.ClientWindConfig;

/** One motion sample per extracted frame; no server tick or network traffic. */
public final class PinwheelMotion {
    private PinwheelMotion() {}
    public static void update(PinwheelBlockEntity wheel,float partialTick){
        if(wheel.getLevel()==null)return;
        double tick=InstrumentAnimationClock.now();
        double previous=wheel.lastTick;if(tick==previous)return;wheel.lastTick=tick;
        if(net.minecraft.client.Minecraft.getInstance().isPaused())return;
        var frame=InstrumentSpatialContext.at(wheel.getLevel(),wheel.getBlockPos(),partialTick);
        var pos=frame.worldPosition();
        float strength=ClientWindState.hasServerState() && !ClientWindState.dimensionWindDisabled() ? InstrumentMath.nonnegative(ClientWindState.strengthAt(pos.getX()+.5,pos.getY()+.65,pos.getZ()+.5)*(frame.moving()?WindShelter.exposureAt(pos):WindShelter.exposureForStaticAnimation(pos))):0;
        var placement=wheel.placement(ClientWindConfig.PINWHEEL_RANDOM_TILT.get());
        int kind=wheel.kind();
        if(InstrumentAnimationClock.discontinuity(previous,tick)){
            // Rendering can stop while offscreen. Never snap to a changing calm-wind bearing.
            wheel.speed=0;wheel.gauge=Math.min(1,strength/2.5f);return;
        }
        float dt=InstrumentAnimationClock.delta(previous,tick);
        if(kind==1){
            if(strength>.025f){
                float bearing=frame.localBearing(ClientWindState.directionDegrees());
                float target=InstrumentMath.wrap(270f-bearing+placement.bearing()+(ClientWindConfig.WIND_POINTER_POINTS_DOWNWIND.get()?180:0));
                wheel.vane=InstrumentMath.wrap(wheel.vane+InstrumentMath.shortest(wheel.vane,target)*(1f-(float)Math.exp(-dt/5f)));
            }
            return;
        }
        float desired;
        if(kind==0){
            // Use the rendered propeller's front normal (+Z), transformed to world space.
            // Project world wind directly, rather than normalizing the projected local bearing.
            float nx=(float)(placement.normalX()*frame.rightX()+placement.normalY()*frame.upX()+placement.normalZ()*frame.forwardX());
            float nz=(float)(placement.normalX()*frame.rightZ()+placement.normalY()*frame.upZ()+placement.normalZ()*frame.forwardZ());
            desired=InstrumentMath.projectedSpeed(strength,ClientWindState.directionDegrees(),nx,nz);
            // Opposite placements also reverse the rendered axle. Use the same spin-axis
            // convention for each pair so their wind response differs from a fixed viewpoint.
            if (placement.bearing() >= 180f) desired = -desired;
        }else desired=-InstrumentMath.speed(strength);
        wheel.speed=InstrumentMath.approachSigned(wheel.speed,desired,dt);wheel.angle=InstrumentMath.wrap(wheel.angle+wheel.speed*dt);
        wheel.gauge+=(Math.min(1,strength/2.5f)-wheel.gauge)*(1f-(float)Math.exp(-dt/4f));
    }
}
