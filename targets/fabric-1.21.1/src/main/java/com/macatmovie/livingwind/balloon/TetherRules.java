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
            buf.writeCollection(rules.anchors(), (out,id) -> out.writeUtf(id));
        },
        buf -> new TetherRules(buf.readDouble(),buf.readList(in -> in.readUtf())));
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
