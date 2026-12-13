package com.macatmovie.livingwind.block;

import com.macatmovie.livingwind.block.entity.PinwheelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Shared base for the three wind instruments; no server or block entity tickers. */
public class PinwheelBlock extends InstrumentBlockPlatform implements EntityBlock {
    public static final IntegerProperty ROTATION=BlockStateProperties.ROTATION_16;
    public static final EnumProperty<Direction> MOUNT=BlockStateProperties.FACING;
    private static final VoxelShape FLOOR=box(6,0,6,10,16,10), CEILING=box(6,0,6,10,16,10);
    private static final VoxelShape NORTH=box(5,2,2,11,13,16), SOUTH=box(5,2,0,11,13,14), WEST=box(2,2,5,16,13,11), EAST=box(0,2,5,14,13,11);
    private final int kind;
    public PinwheelBlock(BlockBehaviour.Properties properties) { this(properties,0); }
    public PinwheelBlock(BlockBehaviour.Properties properties,int kind) { super(properties); this.kind=kind; registerDefaultState(stateDefinition.any().setValue(ROTATION,0).setValue(MOUNT,Direction.UP)); }
    public int kind(){return kind;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(ROTATION,MOUNT);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){
        Direction face=context.getClickedFace();
        if(kind!=0 && face!=Direction.UP) return null;
        int rotation=Math.floorMod(Math.round((context.getRotation()+180f)/22.5f),16);
        if(face.getAxis().isHorizontal()) {
            int outward=Math.floorMod(Math.round(face.toYRot()/22.5f),16);
            rotation=com.macatmovie.livingwind.client.instrument.InstrumentMath.wallRotation(outward,rotation);
        }
        BlockState state=defaultBlockState().setValue(ROTATION,rotation).setValue(MOUNT,face);
        return state.canSurvive(context.getLevel(),context.getClickedPos()) ? state : null;
    }
    @Override public boolean canSurvive(BlockState state,LevelReader level,BlockPos pos){
        Direction face=state.getValue(MOUNT); BlockPos support=pos.relative(face.getOpposite());
        return level.getBlockState(support).isFaceSturdy(level,support,face);
    }
    @Override public BlockState rotate(BlockState state,Rotation rotation){return state.setValue(ROTATION,rotation.rotate(state.getValue(ROTATION),16)).setValue(MOUNT,rotation.rotate(state.getValue(MOUNT)));}
    @Override public BlockState mirror(BlockState state,Mirror mirror){return state.setValue(ROTATION,mirror.mirror(state.getValue(ROTATION),16)).setValue(MOUNT,mirror.mirror(state.getValue(MOUNT)));}
    @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new PinwheelBlockEntity(pos,state);}
    @Override public VoxelShape getShape(BlockState state,BlockGetter world,BlockPos pos,CollisionContext context){return switch(state.getValue(MOUNT)){case DOWN->CEILING;case NORTH->NORTH;case SOUTH->SOUTH;case WEST->WEST;case EAST->EAST;default->FLOOR;};}
}
