package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.api.ClientWindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.wind.WindMath;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.entries.FiguraAPI;
import org.figuramc.figura.entries.annotations.FiguraAPIPlugin;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.math.vector.FiguraVec3;

/** Discovered by Figura's annotation scan. No Living Wind startup or tick references. */
@FiguraAPIPlugin
@LuaWhitelist
public final class FiguraWind implements FiguraAPI {
    private final UUID owner;
    private long sampledAt = Long.MIN_VALUE;
    private float remoteStrength;

    public FiguraWind() { this(null); }
    private FiguraWind(UUID owner) { this.owner = owner; }
    @Override public FiguraAPI build(Avatar avatar) { return new FiguraWind(avatar.owner); }
    @Override public String getName() { return "livingwind"; }
    @Override public Collection<Class<?>> getWhitelistedClasses() { return List.of(FiguraWind.class); }
    @Override public Collection<Class<?>> getDocsClasses() { return List.of(); }

    @LuaWhitelist public double getDirection() { return ClientWindApi.directionDegrees(); }
    @LuaWhitelist public double getStrength() { return ClientWindApi.globalStrength(); }
    @LuaWhitelist public double getGust() { return ClientWindState.gustStrength(); }
    @LuaWhitelist public FiguraVec3 getVector() {
        return FiguraVec3.of(ClientWindApi.globalWindX(), 0, ClientWindApi.globalWindZ());
    }

    private float local() {
        if (owner == null || !ClientWindApi.hasWindState()) return 0;
        var mc = Minecraft.getInstance();
        if (!mc.isSameThread() || mc.level == null || mc.player == null) return 0;
        if (owner.equals(mc.player.getUUID())) return ClientWindApi.localStrength();
        // No arbitrary position queries. Share the existing bounded exposure cache.
        long now = mc.level.getGameTime();
        if (now != sampledAt) {
            var player = mc.level.getPlayerByUUID(owner);
            remoteStrength = 0;
            if (player != null && player.distanceToSqr(mc.player) <= 64 * 64) {
                double x = player.getX(), y = player.getEyeY(), z = player.getZ();
                remoteStrength = ClientWindApi.strengthAt(x, y, z) * WindShelter.exposureAt(x, y, z);
            }
            sampledAt = now;
        }
        return remoteStrength;
    }
    @LuaWhitelist public double getLocalStrength() { return local(); }
    @LuaWhitelist public FiguraVec3 getLocalVector() {
        float speed = local(), angle = ClientWindApi.directionDegrees();
        return FiguraVec3.of(WindMath.windX(speed, angle), 0, WindMath.windZ(speed, angle));
    }
}
