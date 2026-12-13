package com.macatmovie.livingwind.client.instrument;
import com.macatmovie.livingwind.block.PinwheelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Cached pose about the base of the wooden stake. All normals derive from the same pose. */
public record InstrumentPlacement(float x,float y,float z,Quaternionf rotation,float normalX,float normalY,float normalZ,float bearing) {
    public static InstrumentPlacement at(BlockState state,BlockPos pos,boolean tilt){
        Direction face=state.getValue(PinwheelBlock.MOUNT);
        float bearing=state.getValue(PinwheelBlock.ROTATION)*22.5f;
        float x=.5f,y=0,z=.5f;
        Quaternionf q=new Quaternionf();
        if(face.getAxis().isHorizontal()){
            x-=face.getStepX()*.5f; z-=face.getStepZ()*.5f; y=.20f;
            float outward=face.toYRot();
            // Tilt the stake out from the wall first, then turn the head/model around its local upright axis.
            // Existing inward-facing wall placements remain unchanged.
            q.rotateY(rad(-outward)).rotateX(rad(55)).rotateY(rad(-InstrumentMath.shortest(outward,bearing)));
        }else{
            q.rotateY(rad(-bearing));
            if(face==Direction.DOWN){y=1;q.rotateZ(rad(180));}
        }
        if(tilt){long seed=pos.asLong()*0x9E3779B97F4A7C15L; seed^=seed>>>33; seed*=0xff51afd7ed558ccdL; seed^=seed>>>33;
            q.rotateX(rad(((seed&255)/255f*2-1)*7)).rotateZ(rad((((seed>>>8)&255)/255f*2-1)*7));}
        Vector3f n=q.transform(new Vector3f(0,0,1));
        return new InstrumentPlacement(x,y,z,q,n.x(),n.y(),n.z(),bearing);
    }
    private static float rad(float d){return (float)Math.toRadians(d);}
}
