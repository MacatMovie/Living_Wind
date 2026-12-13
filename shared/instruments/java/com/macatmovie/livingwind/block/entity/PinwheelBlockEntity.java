package com.macatmovie.livingwind.block.entity;
import com.macatmovie.livingwind.registry.ModBlockEntities;
import com.macatmovie.livingwind.block.PinwheelBlock;
import com.macatmovie.livingwind.client.instrument.InstrumentPlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class PinwheelBlockEntity extends InstrumentEntityPlatform {
    public float yaw,angle,speed,gauge,vane;
    public double lastTick=Double.NaN;
    private BlockState lastPlacementState;
    private boolean lastTilt;
    private InstrumentPlacement placement;
    public PinwheelBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.PINWHEEL.get(),pos,state);}
    public int kind(){return ((PinwheelBlock)getBlockState().getBlock()).kind();}
    public InstrumentPlacement placement(boolean tilt){
        tilt=tilt && kind()==0;
        if(placement==null || lastPlacementState!=getBlockState() || lastTilt!=tilt){lastPlacementState=getBlockState();lastTilt=tilt;placement=InstrumentPlacement.at(lastPlacementState,getBlockPos(),tilt);}
        return placement;
    }
}
