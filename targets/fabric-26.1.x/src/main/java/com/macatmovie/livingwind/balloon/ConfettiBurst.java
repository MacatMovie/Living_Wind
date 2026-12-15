package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.LivingWind;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** A throw or a bounded set of filled balloon slots. No particle simulation on the server. */
public record ConfettiBurst(Vec3 point, Vec3 direction, int entity, int[] slots, int[][] colors)
        implements CustomPacketPayload {
    private static final int MAX = 8;
    public static final Type<ConfettiBurst> TYPE = new Type<>(LivingWind.id("confetti"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfettiBurst> CODEC = new StreamCodec<>() {
        public ConfettiBurst decode(RegistryFriendlyByteBuf buf) {
            Vec3 point = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
            Vec3 direction = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
            int entity = buf.readVarInt();
            int size = buf.readUnsignedByte();
            if (size == 0 || size > MAX) throw new IllegalArgumentException("Invalid burst size");
            int[] slots = new int[size];
            int[][] colors = new int[size][];
            for (int i = 0; i < size; i++) {
                slots[i] = buf.readShort();
                int n = buf.readUnsignedByte();
                boolean mixed = n == 0;
                if (mixed) n = buf.readUnsignedByte();
                if (n == 0 || n > ConfettiData.MAX_VALUES) throw new IllegalArgumentException("Invalid palette");
                colors[i] = new int[n];
                for (int j = 0; j < n; j++) colors[i][j] = mixed ? buf.readInt() : buf.readUnsignedMedium();
            }
            return new ConfettiBurst(point, direction, entity, slots, colors);
        }
        public void encode(RegistryFriendlyByteBuf buf, ConfettiBurst burst) {
            buf.writeDouble(burst.point.x);
            buf.writeDouble(burst.point.y);
            buf.writeDouble(burst.point.z);
            buf.writeFloat((float)burst.direction.x);
            buf.writeFloat((float)burst.direction.y);
            buf.writeFloat((float)burst.direction.z);
            buf.writeVarInt(burst.entity);
            buf.writeByte(burst.slots.length);
            for (int i = 0; i < burst.slots.length; i++) {
                buf.writeShort(burst.slots[i]);
                // Keep the compact RGB format for all original single-color fillings.
                int[] palette = burst.colors[i];
                boolean mixed = PaperPalette.portions(palette) != palette.length;
                if (mixed) buf.writeByte(0);
                buf.writeByte(palette.length);
                for (int rgb : palette) {
                    if (mixed) buf.writeInt(rgb);
                    else buf.writeMedium(rgb);
                }
            }
        }
    };
    @Override public Type<ConfettiBurst> type() { return TYPE; }

    private void send(ServerLevel level) {
        var burst=this;
        for (var player : level.players()) {
            if (player.distanceToSqr(point) <= 48 * 48 && ServerPlayNetworking.canSend(player, TYPE))
                ServerPlayNetworking.send(player, burst);
        }
    }
    public static void toss(ServerLevel level, Vec3 point, Vec3 direction, int[] palette) {
        new ConfettiBurst(point, direction, -1, new int[]{-1}, new int[][]{palette}).send(level);
    }

    static void pop(ServerLevel level, Object owner, int slot, Vec3 point) {
        var pockets = ConfettiData.pockets(owner);
        if (pockets == null) return;
        int id = owner instanceof Entity e ? e.getId() : -1;
        if (slot >= 0) {
            var fill = ConfettiData.at(owner, slot);
            if (fill.length > 0) new ConfettiBurst(point, Vec3.ZERO, id, new int[]{slot}, new int[][]{fill}).send(level);
            return;
        }
        // Reservoir sample only filled slots, including sparse bunches at the height limit.
        int[] slots = new int[MAX];
        int[][] colors = new int[MAX][];
        int seen = 0;
        int count = owner instanceof LooseBalloons loose ? loose.colors().length
                : ((com.macatmovie.livingwind.block.entity.BalloonBunchEntity)owner).count();
        for (int i = 0; i < count; i++) {
            int[] fill = ConfettiData.at(owner, i);
            if (fill.length == 0) continue;
            int k = seen < MAX ? seen : level.getRandom().nextInt(seen + 1);
            seen++;
            if (k < MAX) { slots[k] = i; colors[k] = fill; }
        }
        if (seen == 0) return;
        int size = Math.min(seen, MAX);
        new ConfettiBurst(point, Vec3.ZERO, id, java.util.Arrays.copyOf(slots, size),
                java.util.Arrays.copyOf(colors, size)).send(level);
    }
}
