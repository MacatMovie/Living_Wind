package com.macatmovie.livingwind.wind;
import java.util.List;
/** Default protections for scripted mobs and battle positioning. */
public final class BuiltinEntityBlacklist {
    public static final List<String> IDS = List.of(
        // Malum and Ars Nouveau scripted effects.
        "malum:natural_spirit",
        "ars_nouveau:dummy",
        "ars_nouveau:wilden_boss",
        "ars_nouveau:ally_vex",
        "ars_nouveau:animated_block",
        "ars_nouveau:animated_head",
        "cobblemon:pokemon", "mowziesmobs:umvuthi", "mowziesmobs:frostmaw", "mowziesmobs:sculptor", "mekanism:robit",
        // Hybrid Aquatic scripted encounters; ordinary aquatic mobs already ignore wind in water.
        "hybrid_aquatic:karkinos", "hybrid_aquatic:karcinogen", "hybrid_aquatic:karcinoma",
        "hybrid_aquatic:shell_beast", "hybrid_aquatic:beakling");
    public static boolean contains(String id) { return IDS.contains(id); }
    private BuiltinEntityBlacklist() {}
}
