package com.macatmovie.livingwind.balloon;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import com.macatmovie.livingwind.config.WindConfig;
public record TetherRules(double spacing,List<String> anchors) {
    public static final net.minecraft.resources.ResourceLocation ID=com.macatmovie.livingwind.LivingWind.id("tether_rules");
    private static final WeakHashMap<ServerPlayer,TetherRules> sent = new WeakHashMap<>();
    public void encode(FriendlyByteBuf buf) { buf.writeDouble(spacing); buf.writeCollection(anchors,(out,id)->out.writeUtf(id)); }
    public static TetherRules decode(FriendlyByteBuf buf) { return new TetherRules(buf.readDouble(),buf.readList(in->in.readUtf())); }
    public static void sync(ServerPlayer player) {
        var rules=new TetherRules(WindConfig.BALLOON_SPACING.get(),List.copyOf(WindConfig.EXTRA_ANCHORS.get()));
        if (rules.equals(sent.get(player))) return;
        if (!net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player,ID)) return;
        var buf=net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
        rules.encode(buf);
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,ID,buf);
        sent.put(player,rules);
    }
}
