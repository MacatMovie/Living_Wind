package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.config.WindConfig;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public record TetherRules(double spacing, List<String> anchors) implements CustomPacketPayload {
    public static final Type<TetherRules> TYPE = new Type<>(LivingWind.id("tether_rules"));
    public static final StreamCodec<RegistryFriendlyByteBuf,TetherRules> CODEC = StreamCodec.of(
        (buf,rules) -> {
            buf.writeDouble(rules.spacing());
            buf.writeVarInt(rules.anchors().size());
            for (String id : rules.anchors()) buf.writeUtf(id);
        },
        buf -> {
            double spacing = buf.readDouble();
            int size = buf.readVarInt();
            if (size < 0 || size > 65536) throw new IllegalArgumentException("Invalid tether list size");
            var ids = new java.util.ArrayList<String>(size);
            for (int i=0;i<size;i++) ids.add(buf.readUtf());
            return new TetherRules(spacing,List.copyOf(ids));
        });
    private static final WeakHashMap<ServerPlayer,TetherRules> sent = new WeakHashMap<>();

    @Override public Type<TetherRules> type() { return TYPE; }

    public static void sync(ServerPlayer player) {
        var rules = new TetherRules(WindConfig.BALLOON_SPACING.get(),List.copyOf(WindConfig.EXTRA_ANCHORS.get()));
        if (rules.equals(sent.get(player))) return;
        if (!net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player,TYPE)) return;
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,rules);
        sent.put(player,rules);
    }
}
