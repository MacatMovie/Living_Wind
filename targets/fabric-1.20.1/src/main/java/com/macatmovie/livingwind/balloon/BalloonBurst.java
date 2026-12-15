package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.LivingWind;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.macatmovie.livingwind.block.entity.BalloonBunchEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** One cue per confirmed pop, sent before the bunch is rearranged or removed.
 * A negative slot means that the entire bunch burst at once. */
public record BalloonBurst(int entityId, BlockPos block, int slot, int packed, Vec3 point) {
    public static final net.minecraft.resources.ResourceLocation ID = LivingWind.id("balloon_burst");
    public static BalloonBurst decode(FriendlyByteBuf buf) {
        return new BalloonBurst(buf.readVarInt(), buf.readBlockPos(), buf.readShort(), buf.readInt(),
                new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()));
    }
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeBlockPos(block);
        buf.writeShort(slot);
        buf.writeInt(packed);
        buf.writeDouble(point.x);
        buf.writeDouble(point.y);
        buf.writeDouble(point.z);
    }

    static void send(ServerLevel level, Object key, int slot, int packed, Vec3 point) {
        ConfettiBurst.pop(level,key,slot,point);
        var burst = new BalloonBurst(key instanceof Entity e ? e.getId() : -1,
                key instanceof BalloonBunchEntity b ? b.getBlockPos() : BlockPos.ZERO, slot, packed, point);
        for (var player : level.players()) {
            if (player.distanceToSqr(point) > 64 * 64 || !ServerPlayNetworking.canSend(player, ID)) continue;
            var buf = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
            burst.encode(buf);
            ServerPlayNetworking.send(player, ID, buf);
        }
    }
}
