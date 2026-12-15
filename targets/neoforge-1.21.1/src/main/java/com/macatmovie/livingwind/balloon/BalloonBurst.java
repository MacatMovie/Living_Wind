package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.block.entity.BalloonBunchEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** One cue per confirmed pop, sent before the bunch is rearranged or removed.
 * A negative slot means that the entire bunch burst at once. */
public record BalloonBurst(int entityId, BlockPos block, int slot, int packed, Vec3 point)
        implements CustomPacketPayload {
    public static final Type<BalloonBurst> TYPE = new Type<>(LivingWind.id("balloon_burst"));
    public static final StreamCodec<FriendlyByteBuf, BalloonBurst> CODEC = new StreamCodec<>() {
        public BalloonBurst decode(FriendlyByteBuf buf) {
            return new BalloonBurst(buf.readVarInt(), buf.readBlockPos(), buf.readShort(), buf.readInt(),
                    new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()));
        }
        public void encode(FriendlyByteBuf buf, BalloonBurst burst) {
            buf.writeVarInt(burst.entityId);
            buf.writeBlockPos(burst.block);
            buf.writeShort(burst.slot);
            buf.writeInt(burst.packed);
            buf.writeDouble(burst.point.x);
            buf.writeDouble(burst.point.y);
            buf.writeDouble(burst.point.z);
        }
    };
    @Override public Type<BalloonBurst> type() { return TYPE; }

    static void send(ServerLevel level, Object key, int slot, int packed, Vec3 point) {
        ConfettiBurst.pop(level, key, slot, point);
        var burst = new BalloonBurst(key instanceof Entity e ? e.getId() : -1,
                key instanceof BalloonBunchEntity b ? b.getBlockPos() : BlockPos.ZERO, slot, packed, point);
        for (var player : level.players()) {
            if (player.distanceToSqr(point) <= 64 * 64) PacketDistributor.sendToPlayer(player, burst);
        }
    }
}
