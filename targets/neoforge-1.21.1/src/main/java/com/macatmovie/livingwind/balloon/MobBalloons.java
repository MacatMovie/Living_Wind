package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.block.entity.BalloonBunchEntity;
import com.macatmovie.livingwind.item.BalloonItem;
import com.macatmovie.livingwind.registry.ModItems;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public final class MobBalloons {
    private static final ResourceLocation LIFT = LivingWind.id("balloon_lift");
    private static final int[] EMPTY = {};
    private MobBalloons() {}
    public static int[] colors(Mob mob) { return mob.hasData(BalloonTypes.COLORS) ? mob.getData(BalloonTypes.COLORS) : EMPTY; }
    public static Vec3 tie(Mob mob) { return mob.position().add(0, mob.getBbHeight() * .82, 0); }

    static void set(Mob mob, int[] colors) {
        if (colors.length == 0) {
            ConfettiData.set(mob, null);
            mob.removeData(BalloonTypes.COLORS);
            clearGravity(mob);
            BalloonHits.remove((ServerLevel)mob.level(), mob);
        } else {
            mob.setData(BalloonTypes.COLORS, colors);
            BalloonHits.track((ServerLevel)mob.level(), mob, mob.blockPosition());
        }
    }

    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Mob mob) || !mob.isAlive()) return;
        var stack = event.getItemStack();
        boolean tying = stack.is(ModItems.BALLOON.get());
        boolean cutting = stack.is(Items.SHEARS) && colors(mob).length > 0;
        if ((!tying && !cutting) || (tying && !mob.canBeLeashed())) return;
        Player player = event.getEntity();
        if (player.isSpectator() || !player.mayBuild()) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(mob.level().isClientSide));
        if (!(mob.level() instanceof ServerLevel level)) return;
        var old = colors(mob);
        if (tying) {
            if (old.length >= BalloonSettings.mobLimit.get()) {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.livingwind.balloon_mob_full"), true);
                return;
            }
            int[] next = BalloonIds.append(old, BalloonItem.color(stack));
            ConfettiData.add(mob, old.length, ConfettiData.read(stack));
            set(mob, next);
            stack.consume(1, player);
            level.playSound(null, mob.blockPosition(), SoundEvents.LEASH_KNOT_PLACE, SoundSource.PLAYERS, .45F, 1.15F);
        } else if (LooseBalloons.release(level, tie(mob), new int[]{old[old.length - 1]}, ConfettiData.single(mob, old.length - 1))) {
            set(mob, BalloonIds.without(old, old.length - 1, mob));
            snip(player, event.getHand());
        }
    }

    public static void cutFence(PlayerInteractEvent.RightClickBlock event) {
        var player = event.getEntity();
        if (!event.getItemStack().is(Items.SHEARS) || player.isSpectator() || !player.mayBuild()) return;
        var level = event.getLevel();
        BlockPos pos = event.getPos();
        if (com.macatmovie.livingwind.balloon.TetherSettings.canTie(level.getBlockState(pos), level.isClientSide())) pos = pos.above();
        if (!(level.getBlockEntity(pos) instanceof BalloonBunchEntity bunch) || bunch.count() == 0
                || !level.mayInteract(player, pos)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (level instanceof ServerLevel server && LooseBalloons.release(server, Vec3.atBottomCenterOf(pos),
                new int[]{bunch.color(bunch.count() - 1)}, ConfettiData.single(bunch, bunch.count() - 1))) {
            bunch.removeBalloon(bunch.count() - 1);
            snip(player, event.getHand());
        }
    }

    private static void snip(Player player, net.minecraft.world.InteractionHand hand) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, .6F, 1.2F);
        player.getItemInHand(hand).hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
    }

    public static double liftRatio(Mob mob) {
        var n = colors(mob).length;
        if (n == 0) return 0;
        double volume = Math.max(.18, mob.getBbWidth() * mob.getBbWidth() * mob.getBbHeight());
        double lift = BalloonSettings.lift.get();
        if (lift <= 0) return 0;
        // Snap neutral buoyancy to a whole balloon, so every size has a usable hover count.
        return Math.min(4, n / Math.max(1.0, Math.round(volume / lift)));
    }

    private static void clearGravity(Mob mob) {
        var gravity = mob.getAttribute(Attributes.GRAVITY);
        if (gravity != null) gravity.removeModifier(LIFT);
    }

    public static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)
                || !mob.hasData(BalloonTypes.COLORS)) return;
        if (mob.isAlive() && mob.getY() + mob.getBbHeight() * .82 >= BalloonSettings.popHeight.get()) {
            Vec3 anchor = tie(mob);
            BalloonBurst.send(level, mob, -1, 0, anchor);
            set(mob, EMPTY);
            level.playSound(null, anchor.x, anchor.y + 1, anchor.z, BalloonTypes.POP.get(),
                SoundSource.BLOCKS, .9F, .96F + level.random.nextFloat() * .08F);
            return;
        }
        BalloonHits.track(level, mob, mob.blockPosition());
        if (!mob.isAlive() || mob.isPassenger() || mob.isNoGravity() || mob.isInFluidType()) { clearGravity(mob); return; }
        double ratio = liftRatio(mob);
        var gravity = mob.getAttribute(Attributes.GRAVITY);
        if (gravity == null) return;
        double amount = -Math.min(1, ratio);
        var modifier = gravity.getModifier(LIFT);
        if (ratio == 0) { if (modifier != null) clearGravity(mob); return; }
        if (modifier == null || modifier.amount() != amount) {
            gravity.removeModifier(LIFT);
            gravity.addTransientModifier(new AttributeModifier(LIFT, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        if (ratio < 1) return;
        mob.fallDistance = 0;
        Vec3 v = mob.getDeltaMovement();
        double target = BalloonSettings.ascend.get() ? Math.min(.25, (ratio - 1) * .12) : 0;
        mob.setDeltaMovement(v.x, v.y + (target - v.y) * .16, v.z);
        mob.hasImpulse = true;
    }

    public static void fall(LivingFallEvent event) {
        if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide && mob.hasData(BalloonTypes.COLORS))
            {
            // Half the neutral lift already supports a soft landing. Test current attachments at impact.
            double remaining = Math.max(0, 1 - 2 * liftRatio(mob));
            if (remaining == 0) event.setCanceled(true);
            else event.setDamageMultiplier((float)(event.getDamageMultiplier() * remaining * remaining));
        }
    }

    public static void leave(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var entity = event.getEntity();
        if (entity instanceof LooseBalloons || entity instanceof Mob && entity.hasData(BalloonTypes.COLORS)) {
            BalloonHits.remove(level, entity);
            if (entity instanceof Mob mob && mob.getRemovalReason() == Entity.RemovalReason.KILLED)
                LooseBalloons.release(level, tie(mob), colors(mob), ConfettiData.pockets(mob));
        }
    }
}
