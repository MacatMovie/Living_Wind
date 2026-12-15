package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.item.BalloonItem;
import com.macatmovie.livingwind.block.entity.BalloonBunchEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BalloonStrike(int entityId, BlockPos block, int balloon, Vec3 point, boolean pickup) implements CustomPacketPayload {
    public static final Type<BalloonStrike> TYPE = new Type<>(LivingWind.id("strike_balloon_v2"));
    public static final StreamCodec<FriendlyByteBuf,BalloonStrike> CODEC = new StreamCodec<>() {
        public BalloonStrike decode(FriendlyByteBuf buf) {
            return new BalloonStrike(buf.readVarInt(), buf.readBlockPos(), buf.readInt(), new Vec3(buf.readDouble(),buf.readDouble(),buf.readDouble()), buf.readBoolean());
        }
        public void encode(FriendlyByteBuf buf, BalloonStrike hit) {
            buf.writeVarInt(hit.entityId); buf.writeBlockPos(hit.block); buf.writeInt(hit.balloon); buf.writeDouble(hit.point.x); buf.writeDouble(hit.point.y); buf.writeDouble(hit.point.z); buf.writeBoolean(hit.pickup);
        }
    };
    public Type<BalloonStrike> type() { return TYPE; }
    private static final java.util.Map<ServerPlayer,Long> lastHit = new java.util.WeakHashMap<>();
    public static void handle(BalloonStrike hit, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player) || player.isSpectator() || !player.mayBuild()) return;
        var level = player.serverLevel();
        if (java.util.Objects.equals(lastHit.get(player), level.getGameTime())) return;
        Vec3 eye = player.getEyePosition(), delta = hit.point.subtract(eye);
        double reach = player.entityInteractionRange() + .2;
        if (!Double.isFinite(delta.lengthSqr()) || delta.lengthSqr() > reach * reach
                || delta.dot(player.getLookAngle()) < delta.length() * .91) return;
        if (level.clip(new ClipContext(eye, hit.point, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) return;
        Object key;
        Vec3 tie;
        int[] colors;
        long seed;
        if (hit.entityId < 0) {
            if (!level.hasChunkAt(hit.block)
                    || !(level.getBlockEntity(hit.block) instanceof BalloonBunchEntity b)) return;
            key = b; tie = com.macatmovie.livingwind.compat.BalloonFrame.worldTie(level, hit.block);
            if (tie.distanceTo(eye) > reach + BalloonIds.reach(b.count())) return; colors = b.colors(); seed = net.minecraft.util.Mth.getSeed(hit.block);
        } else if (level.getEntity(hit.entityId) instanceof Mob mob && mob.isAlive()) {
            key = mob; tie = MobBalloons.tie(mob); colors = MobBalloons.colors(mob); seed = mob.getUUID().getLeastSignificantBits();
        } else if (level.getEntity(hit.entityId) instanceof LooseBalloons loose && loose.isAlive()) {
            key = loose; tie = loose.position(); colors = loose.colors(); seed = loose.getUUID().getLeastSignificantBits();
        } else return;
        if (!level.mayInteract(player, BlockPos.containing(tie))) return;
        // A hit token reserves its low nine bits for the selected slot.
        int i = hit.balloon & 511;
        if (i >= colors.length || BalloonIds.hitToken(colors,i) != hit.balloon) return;
        var slot = BalloonLayout.slot(colors.length, i, colors[i] >>> 24, BalloonLayout.seed(seed));
        double length = Math.sqrt(slot.x()*slot.x() + slot.y()*slot.y() + slot.z()*slot.z());
        // The client supplies the animated contact point. Bound it to the server's tether length.
        if (Math.abs(tie.distanceTo(hit.point) - length) > 1.65) return;
        var wind = com.macatmovie.livingwind.api.WindApi.getAt(level, BlockPos.containing(tie));
        double gust = wind.strength() / (.65 + Math.max(0, wind.strength()));
        if (!com.macatmovie.livingwind.wind.GameplayShelter.entityExposed(level, BlockPos.containing(tie))) gust = 0;
        double angle = Math.toRadians(wind.directionDegrees());
        Vec3 expected = tie.add(slot.windOffset(-Math.sin(angle)*gust, Math.cos(angle)*gust)).add(0,.3,0);
        if (hit.point.distanceTo(expected) > 1.4 + .25 * length) return;
        lastHit.put(player, level.getGameTime());
        if (!hit.pickup) {
            BalloonHits.strike(level, key, i, hit.point);
            return;
        }
        if (!player.getMainHandItem().isEmpty()) return;
        int[] fill = ConfettiData.at(key, i);
        int rgb = colors[i] & 0xFFFFFF;
        if (key instanceof BalloonBunchEntity bunch) {
            bunch.removeBalloon(i);
        } else if (key instanceof Mob mob) {
            MobBalloons.set(mob, BalloonIds.without(colors, i, mob));
        } else return;
        var item = new net.minecraft.world.item.ItemStack(com.macatmovie.livingwind.registry.ModItems.BALLOON.get());
        ConfettiData.write(item, fill);
        if (rgb != BalloonItem.DEFAULT_RGB) BalloonItem.setColor(item,rgb);
        if (!player.addItem(item)) net.minecraft.world.level.block.Block.popResource(level,player.blockPosition(),item);
    }
}
