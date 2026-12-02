package com.macatmovie.livingwind.wind;
import java.util.List;
/** Default protections for scripted mobs and battle positioning. */
public final class BuiltinEntityBlacklist {
    public static final List<String> IDS = List.of("cobblemon:pokemon", "mowziesmobs:umvuthi", "mowziesmobs:frostmaw", "mowziesmobs:sculptor", "mekanism:robit");
    public static boolean contains(String id) { return IDS.contains(id); }
    private BuiltinEntityBlacklist() {}
}
