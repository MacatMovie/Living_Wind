package com.macatmovie.livingwind.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Identify source-specific vanilla smoke without changing campfires globally. */
public final class ParticleSourceCompat {
    private static final ResourceLocation CAMPFIRE_SMOKE = ResourceLocation.tryParse("minecraft:campfire_cosy_smoke");
    private static final ResourceLocation SIGNAL_SMOKE = ResourceLocation.tryParse("minecraft:campfire_signal_smoke");
    private static final ResourceLocation GIANT_VENT = ResourceLocation.tryParse("hybrid_aquatic:giant_thermal_vent");
    private static final ResourceLocation VENT = ResourceLocation.tryParse("hybrid_aquatic:hydrothermal_vent_shaft");
    private ParticleSourceCompat() {}

    public static boolean isHybridVentSmoke(@Nullable ResourceLocation id, double x, double y, double z,
                                             double vx, double vy, double vz) {
        boolean giant = SIGNAL_SMOKE.equals(id);
        if (!giant && !CAMPFIRE_SMOKE.equals(id)) return false;
        Minecraft mc = Minecraft.getInstance();
        boolean ventVelocity = vx == 0.0 && vz == 0.0 && Math.abs(vy - 0.03) <= 1e-6;
        if (!mc.isSameThread()) {
            // No level reads on particle workers. Use the emitter signature there.
            return ventVelocity;
        }
        ClientLevel level = mc.level;
        if (level == null) return false;
        // Classify once at emission, before the per-tick water lookup budget can
        // run out. Smoke emitted underwater stays protected as its plume rises.
        boolean submerged = ParticleWaterProtection.isSubmergedAtEmitter(level, x, y, z);
        boolean vent = false;
        if (!submerged && ventVelocity) {
            BlockPos origin = BlockPos.containing(x, y, z);
            ResourceLocation expected = giant ? GIANT_VENT : VENT;
            for (int depth = 0; depth <= (giant ? 2 : 1); depth++) {
                if (expected.equals(BuiltInRegistries.BLOCK.getKey(level.getBlockState(origin.below(depth)).getBlock()))) {
                    vent = true;
                    break;
                }
            }
        }
        return submerged || vent;
    }

    public static boolean isTfcSmoke(@Nullable ResourceLocation id) {
        if (id == null || !"tfc".equals(id.getNamespace())) return false;
        return switch (id.getPath()) {
            case "smoke_0", "smoke_1", "smoke_2", "smoke_3", "smoke_4" -> true;
            default -> false;
        };
    }
}
