package com.macatmovie.livingwind.balloon;
import com.macatmovie.livingwind.LivingWind;
import net.minecraft.world.entity.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
public final class BalloonTypes {
    private static final DeferredRegister<EntityType<?>> ENTITIES=DeferredRegister.create(Registries.ENTITY_TYPE,LivingWind.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,"livingwind_balloons");
    public static final java.util.function.Supplier<EntityType<LooseBalloons>> LOOSE=ENTITIES.register("loose_balloons",()->EntityType.Builder.<LooseBalloons>of(LooseBalloons::new,MobCategory.MISC).sized(.45F,.55F).clientTrackingRange(8).updateInterval(3).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,LivingWind.id("loose_balloons"))));
    public static final java.util.function.Supplier<EntityType<com.macatmovie.livingwind.kite.KiteEntity>> KITE=ENTITIES.register("kite",()->EntityType.Builder.<com.macatmovie.livingwind.kite.KiteEntity>of(com.macatmovie.livingwind.kite.KiteEntity::new,MobCategory.MISC).sized(.65F,.8F).clientTrackingRange(8).updateInterval(2).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,LivingWind.id("kite"))));
    public static final java.util.function.Supplier<SoundEvent> POP=sound("balloon_pop"),BUMP=sound("balloon_bump");
    private static java.util.function.Supplier<SoundEvent> sound(String path) {
        return SOUNDS.register(path,()->SoundEvent.createVariableRangeEvent(net.minecraft.resources.Identifier.fromNamespaceAndPath("livingwind_balloons",path)));
    }
    public static void register(net.neoforged.bus.api.IEventBus bus) { ENTITIES.register(bus); SOUNDS.register(bus); }
    public static net.minecraft.world.InteractionResult shear(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, net.minecraft.world.InteractionHand hand, net.minecraft.core.BlockPos clicked) {
            var stack=player.getItemInHand(hand);
            var pos=clicked;
            if (TetherSettings.canTie(level.getBlockState(pos), level.isClientSide())) pos=pos.above();
            if (!stack.is(net.minecraft.world.item.Items.SHEARS) || player.isSpectator() || !player.mayBuild()
                || !level.mayInteract(player,pos) || !(level.getBlockEntity(pos) instanceof com.macatmovie.livingwind.block.entity.BalloonBunchEntity bunch)
                || bunch.count()==0) return net.minecraft.world.InteractionResult.PASS;
            if (level instanceof net.minecraft.server.level.ServerLevel server &&
                LooseBalloons.release(server,net.minecraft.world.phys.Vec3.atBottomCenterOf(pos),new int[]{bunch.color(bunch.count()-1)})) {
                bunch.removeBalloon(bunch.count()-1);
                stack.hurtAndBreak(1,player,hand == net.minecraft.world.InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                level.playSound(null,pos,net.minecraft.sounds.SoundEvents.SHEEP_SHEAR,net.minecraft.sounds.SoundSource.PLAYERS,.6F,1F);
            }
            return net.minecraft.world.InteractionResult.SUCCESS;
    }
}
