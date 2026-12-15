package com.macatmovie.livingwind.balloon;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class BalloonSettings {
    public static ModConfigSpec.IntValue mobLimit, popHeight;
    public static ModConfigSpec.DoubleValue lift, minSpeed, contraptionLift;
    public static ModConfigSpec.BooleanValue ascend, projectilePopping, piercing;
    public static ModConfigSpec.ConfigValue<List<? extends String>> gentleProjectiles;

    public static void define(ModConfigSpec.Builder b) {
        mobLimit = b.comment("Values above 32 can reduce performance when many balloons are visible. Maximum balloons attached to one mob.").defineInRange("balloonsPerMob", 32, 1, 512);
        lift = b.comment("Lift per balloon in blocks of mob bounding-box volume. Zero makes mob balloons decorative.")
            .defineInRange("liftPerBalloon", .12, 0, 8);
        ascend = b.comment("Allow extra balloons to lift mobs off the ground.").define("allowMobAscent", true);
        popHeight = b.comment("Absolute Y where free and mob-tied balloons pop. Free balloons rest against ceilings below this height.")
            .defineInRange("releasedBalloonPopY", 320, -2048, 4096);
        projectilePopping = b.define("projectilesPopBalloons", true);
        piercing = b.comment("Allow a projectile to continue past a balloon it pops.").define("projectilesPierceBalloons", true);
        contraptionLift = b.comment("Upward force per fence-tied balloon on a Sable contraption. Zero disables uplift.")
            .defineInRange("contraptionLiftPerBalloon", 1.2, 0, 1000);
        minSpeed = b.comment("Minimum projectile speed in blocks per tick.").defineInRange("minimumPopSpeed", .5, 0, 32);
        gentleProjectiles = b.defineListAllowEmpty("projectilePopBlacklist",
            List.of("minecraft:snowball", "minecraft:ender_pearl", "minecraft:wind_charge", "minecraft:breeze_wind_charge"),
            () -> "minecraft:snowball", value -> value instanceof String s && net.minecraft.resources.ResourceLocation.tryParse(s) != null);
    }
    private BalloonSettings() {}
}
