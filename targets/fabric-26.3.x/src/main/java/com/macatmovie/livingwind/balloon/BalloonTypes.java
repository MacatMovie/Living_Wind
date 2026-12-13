package com.macatmovie.livingwind.balloon;
import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.registry.RegistryHandle;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;

public final class BalloonTypes {
    public static final RegistryHandle<EntityType<LooseBalloons>> LOOSE=new RegistryHandle<>();
    public static final RegistryHandle<SoundEvent> POP=new RegistryHandle<>(), BUMP=new RegistryHandle<>();
    public static void register() {
        LOOSE.set(Registry.register(BuiltInRegistries.ENTITY_TYPE, LivingWind.id("loose_balloons"),
            EntityType.Builder.<LooseBalloons>of(LooseBalloons::new,MobCategory.MISC).sized(.45F,.55F)
                .clientTrackingRange(8).updateInterval(3).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,LivingWind.id("loose_balloons")))));
        sound(POP,"balloon_pop");sound(BUMP,"balloon_bump");

    }
    private static void sound(RegistryHandle<SoundEvent> target,String path) {
        var id=Identifier.fromNamespaceAndPath("livingwind_balloons",path);
        target.set(Registry.register(BuiltInRegistries.SOUND_EVENT,id,SoundEvent.createVariableRangeEvent(id)));
    }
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
