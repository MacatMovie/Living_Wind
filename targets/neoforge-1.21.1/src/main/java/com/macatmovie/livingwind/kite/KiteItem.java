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
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class KiteItem extends Item {
    private static final String LINK = "LivingWindFlyingKite";
    public KiteItem(Properties properties) { super(properties); }
    private static final String COLORS = "LivingWindKiteColors";

    public static void setColors(ItemStack stack, int left, int right, int tail) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack,
            tag -> tag.putIntArray(COLORS, new int[]{left, right, tail}));
    }

    public static int tint(ItemStack stack, int index) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (index < 0 || index > 2) return -1;
        int defaultTint = 0xFFFFFFFF;
        if (data == null) return defaultTint;
        var tag = data.copyTag();
        if (tag.hasUUID(LINK)) return -1;
        int[] colors = tag.getIntArray(COLORS);
        return colors.length == 3 ? 0xFF000000 | colors[index] : defaultTint;
    }

    public static UUID link(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        var tag = data.copyTag();
        return tag.hasUUID(LINK) ? tag.getUUID(LINK) : null;
    }
    static void link(ItemStack stack, UUID id) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (id == null) tag.remove(LINK); else tag.putUUID(LINK,id);
        });
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
        if (!(level instanceof ServerLevel server) || !(owner instanceof Player player) || player.tickCount % 10 != 0) return;
        UUID id = link(stack);
        if (id != null && (!(server.getEntity(id) instanceof KiteEntity kite) || !kite.heldBy(player))) link(stack,null);
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            UUID id = link(stack);
            if (id != null) {
                if (server.getEntity(id) instanceof KiteEntity kite && kite.heldBy(player)) kite.discard();
                link(stack,null);
            } else {
                var kite = launch(server, player, player, null, stack);
                if (kite == null) return InteractionResultHolder.fail(stack);
                link(stack,kite.getUUID());
            }
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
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

    public static void tieMob(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Mob mob)) return;
        var player = event.getEntity();
        if (event.getItemStack().is(ModItems.KITE.get()) && mob.canBeLeashed()) {
            event.setCancellationResult(tie(player,event.getItemStack(),mob,null));
            event.setCanceled(true);
        } else if (retrieve(player,event.getItemStack(),mob,null)) {
            event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
            event.setCanceled(true);
        }
    }

    public static void retrieveFence(PlayerInteractEvent.RightClickBlock event) {
        if (TetherSettings.canTie(event.getLevel().getBlockState(event.getPos()), event.getLevel().isClientSide())
                && retrieve(event.getEntity(),event.getItemStack(),null,event.getPos())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        }
    }

    private static boolean retrieve(Player player, ItemStack hand, Mob mob, BlockPos fence) {
        if (!hand.isEmpty() || !player.isShiftKeyDown() || player.isSpectator() || !player.mayBuild()) return false;
        Vec3 pos = fence == null ? mob.position().add(0,mob.getBbHeight()*.82,0) : com.macatmovie.livingwind.compat.BalloonFrame.worldTie(player.level(),fence.above());
        if (!player.level().mayInteract(player,fence == null ? BlockPos.containing(pos) : fence)) return false;
        for (KiteEntity kite : player.level().getEntitiesOfClass(KiteEntity.class,new AABB(pos,pos).inflate(KiteEntity.LINE+2))) {
            if (kite.tiedTo(mob,fence)) {
                if (!player.level().isClientSide) kite.recover(player);
                return true;
            }
        }
        return false;
    }
}
