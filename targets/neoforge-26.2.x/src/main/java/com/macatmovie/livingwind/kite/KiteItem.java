package com.macatmovie.livingwind.kite;

import com.macatmovie.livingwind.balloon.BalloonTypes;
import com.macatmovie.livingwind.registry.ModItems;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import com.macatmovie.livingwind.balloon.TetherSettings;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;


public final class KiteItem extends Item {
    private static final String LINK = "LivingWindFlyingKite";
    public KiteItem(Properties properties) { super(properties); }
    private static final String COLORS = "LivingWindKiteColors";

    public static void setColors(ItemStack stack, int left, int right, int tail) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack,
            tag -> tag.putIntArray(COLORS, new int[]{left, right, tail}));
        updateModel(stack);
    }

    public static int tint(ItemStack stack, int index) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (index < 0 || index > 2) return -1;
        int defaultTint = 0xFFFFFFFF;
        if (data == null) return defaultTint;
        var tag = data.copyTag();
        if (tag.contains(LINK)) return -1;
        int[] colors = tag.getIntArray(COLORS).orElseGet(() -> new int[0]);
        return colors.length == 3 ? 0xFF000000 | colors[index] : defaultTint;
    }

    private static void updateModel(ItemStack stack) {
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(
            java.util.List.of(), java.util.List.of(link(stack) != null), java.util.List.of(),
            java.util.List.of(tint(stack,0),tint(stack,1),tint(stack,2))));
    }
    public static UUID link(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        var tag = data.copyTag();
        return tag.contains(LINK) ? tag.read(LINK,net.minecraft.core.UUIDUtil.CODEC).orElse(null) : null;
    }
    static void link(ItemStack stack, UUID id) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (id == null) tag.remove(LINK); else tag.store(LINK,net.minecraft.core.UUIDUtil.CODEC,id);
        });
        updateModel(stack);
    }

    @Override public void inventoryTick(ItemStack stack, ServerLevel server, Entity owner, EquipmentSlot slot) {
        if (!(owner instanceof Player player) || player.tickCount % 10 != 0) return;
        UUID id = link(stack);
        if (id != null && (!(server.getEntity(id) instanceof KiteEntity kite) || !kite.heldBy(player))) link(stack,null);
    }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            UUID id = link(stack);
            if (id != null) {
                if (server.getEntity(id) instanceof KiteEntity kite && kite.heldBy(player)) kite.discard();
                link(stack,null);
            } else {
                var kite = launch(server, player, player, null, stack);
                if (kite == null) return InteractionResult.FAIL;
                link(stack,kite.getUUID());
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static KiteEntity launch(ServerLevel level, Player player, LivingEntity holder, BlockPos fence, ItemStack stack) {
        var kite = new KiteEntity(BalloonTypes.KITE.get(),level);
        kite.setModelStack(stack);
        kite.attach(holder,fence);
        Vec3 anchor = kite.anchor();
        Vec3 dir = Vec3.directionFromRotation(0,player.getYRot());
        kite.setPos(anchor.add(dir.scale(.65)).add(0,.35,0));
        kite.setDeltaMovement(dir.scale(.10).add(0,.13,0));
        return level.addFreshEntity(kite) ? kite : null;
    }

    private static InteractionResult tie(Player player, ItemStack stack, LivingEntity mob, BlockPos fence) {
        if (player.isSpectator() || !player.mayBuild()) return InteractionResult.FAIL;
        if (!(player.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        BlockPos at = fence == null ? mob.blockPosition() : fence;
        if (!level.mayInteract(player, at)) return InteractionResult.FAIL;
        UUID id = link(stack);
        if (id != null && level.getEntity(id) instanceof KiteEntity current && current.heldBy(player)) {
            current.attach(mob,fence);
        } else if (launch(level, player, mob, fence, stack) == null) return InteractionResult.FAIL;
        link(stack,null);
        stack.consume(1,player);
        return InteractionResult.CONSUME;
    }

    @Override public InteractionResult useOn(UseOnContext ctx) {
        if (!TetherSettings.canTie(ctx.getLevel().getBlockState(ctx.getClickedPos()), ctx.getLevel().isClientSide()) || ctx.getPlayer() == null) return InteractionResult.PASS;
        return tie(ctx.getPlayer(),ctx.getItemInHand(),null,ctx.getClickedPos());
    }

    public static InteractionResult interact(Player player, InteractionHand hand, Entity target) {
        if (!(target instanceof Mob mob)) return InteractionResult.PASS;
        var balloon = com.macatmovie.livingwind.balloon.LooseBalloons.interact(player,hand,mob);
        if (balloon != InteractionResult.PASS) return balloon;
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ModItems.KITE.get()) && mob.canBeLeashed())
            return tie(player,stack,mob,null);
        return retrieve(player, stack, mob, null) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    public static InteractionResult retrieveFence(Player player, InteractionHand hand, BlockPos fence) {
        if (TetherSettings.canTie(player.level().getBlockState(fence), player.level().isClientSide()) && retrieve(player,player.getItemInHand(hand),null,fence))
            return InteractionResult.SUCCESS;
        return InteractionResult.PASS;
    }

    private static boolean retrieve(Player player, ItemStack hand, Mob mob, BlockPos fence) {
        if (!hand.isEmpty() || !player.isShiftKeyDown() || player.isSpectator() || !player.mayBuild()) return false;
        Vec3 pos = fence == null ? mob.position().add(0,mob.getBbHeight()*.82,0) : Vec3.atCenterOf(fence);
        if (!player.level().mayInteract(player,BlockPos.containing(pos))) return false;
        for (KiteEntity kite : player.level().getEntitiesOfClass(KiteEntity.class,new AABB(pos,pos).inflate(KiteEntity.LINE+2))) {
            if (kite.tiedTo(mob,fence)) {
                if (!player.level().isClientSide()) kite.recover(player);
                return true;
            }
        }
        return false;
    }
}
