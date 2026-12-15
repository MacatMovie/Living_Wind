package com.macatmovie.livingwind.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.macatmovie.livingwind.api.ClientWindApi;
import com.macatmovie.livingwind.wind.WindMath;
import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.duffopuffo.weatherglass.client.WindSource", remap = false)
abstract class WeatherGlassWindMixin {
    @Unique private static final List<String> livingwind$provider = List.of("Living Wind");

    @Unique private static boolean livingwind$useGlass() {
        return ClientWindConfig.SPEC.isLoaded() && ClientWindConfig.WEATHER_GLASS.get();
    }

    // Keep Weather Glass's wind toggle available even with no other providers.
    @ModifyReturnValue(method = "found()Ljava/util/List;", at = @At("RETURN"), require = 0)
    private static List<String> livingwind$providers(List<String> original) {
        return livingwind$useGlass() ? livingwind$provider : original;
    }

    @Unique private static int livingwind$settleTicks;

    // Only change the empty-provider check. Never mutate the native discovery list.
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
        target = "Ljava/util/List;isEmpty()Z", ordinal = 0), require = 0)
    private static boolean livingwind$noSource(boolean empty) {
        if (!empty) return false;
        if (livingwind$useGlass()) {
            // When disabled mid-session, allow the native 1% dust smoothing
            // to settle below 0.001 instead of freezing the last sampled wind.
            livingwind$settleTicks = 750;
            return false;
        }
        if (livingwind$settleTicks <= 0) return true;
        livingwind$settleTicks--;
        return false;
    }

    // The host calls sample only when its wind setting is enabled. Its own
    // interpolation, material distribution and debug overrides run afterwards.
    @Inject(method = "sample(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/world/entity/player/Player;Ljava/lang/String;FF)[F",
        at = @At("HEAD"), cancellable = true, require = 0)
    private static void livingwind$glass(ClientLevel level, Player player, String material,
            float normal, float storm, CallbackInfoReturnable<float[]> cir) {
        if (!livingwind$useGlass() || !ClientWindApi.hasWindState()) return;
        // Outside of a window must remain exposed even when viewed indoors.
        float scale = ClientWindConfig.WEATHER_GLASS_SCALE.get().floatValue();
        float speed = ClientWindApi.strengthAt(player.getX(), player.getY(), player.getZ()) * scale;
        float angle = ClientWindApi.directionDegrees();
        float x = WindMath.windX(speed, angle), z = WindMath.windZ(speed, angle);
        float length2 = x*x + z*z;
        if (length2 > 2.25f) {
            float cap = 1.5f / (float)Math.sqrt(length2);
            x *= cap;
            z *= cap;
        }
        cir.setReturnValue(new float[]{x, z});
    }
}
