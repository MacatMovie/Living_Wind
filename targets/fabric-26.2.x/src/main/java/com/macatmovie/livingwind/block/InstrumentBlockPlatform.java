package com.macatmovie.livingwind.block;
import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.block.entity.PinwheelBlockEntity;
import com.macatmovie.livingwind.client.instrument.InstrumentMath;
import com.macatmovie.livingwind.item.InstrumentColorData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import java.util.Locale;
public abstract class InstrumentBlockPlatform extends Block {
    protected InstrumentBlockPlatform(Properties properties){super(properties);}
    @Override public BlockState updateShape(BlockState state,LevelReader world,net.minecraft.world.level.ScheduledTickAccess ticks,BlockPos pos,Direction direction,BlockPos neighborPos,BlockState neighbor,net.minecraft.util.RandomSource random){
        if(direction==state.getValue(PinwheelBlock.MOUNT).getOpposite() && !state.canSurvive(world,pos))return Blocks.AIR.defaultBlockState();
        return super.updateShape(state,world,ticks,pos,direction,neighborPos,neighbor,random);
    }
    @Override public void setPlacedBy(Level world,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        super.setPlacedBy(world,pos,state,placer,stack);
        if(!world.isClientSide() && world.getBlockEntity(pos) instanceof PinwheelBlockEntity instrument && instrument.kind()==0){
            instrument.colors=InstrumentColorData.read(stack);instrument.setChanged();world.sendBlockUpdated(pos,state,state,Block.UPDATE_CLIENTS);
        }
    }
    @Override public InteractionResult useWithoutItem(BlockState state,Level world,BlockPos pos,Player player,BlockHitResult hit){
        int kind=((PinwheelBlock)this).kind();if(kind==0)return InteractionResult.PASS;
        if(world instanceof ServerLevel server){
            var wind=WindApi.getAt(server,pos);float strength=wind.strength();
            Component message=kind==2?Component.translatable("instrument.livingwind.strength",String.format(Locale.ROOT,"%.2f",strength)) : strength<=.025f?Component.translatable("instrument.livingwind.calm"):Component.translatable("instrument.livingwind.direction",Component.translatable("instrument.livingwind.bearing."+InstrumentMath.cardinal(wind.directionDegrees()).toLowerCase(Locale.ROOT)));
            player.sendOverlayMessage(message);
        }
        return InteractionResult.SUCCESS;
    }
}
