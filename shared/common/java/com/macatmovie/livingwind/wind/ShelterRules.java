package com.macatmovie.livingwind.wind;

import com.macatmovie.livingwind.config.WindConfig;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

/** Server-authoritative overrides; no client configuration or Minecraft client references. */
public final class ShelterRules {
    public enum Mode { BLOCKING, PERMEABLE }
    private static List<String> lastServer = List.of();
    private static Map<ResourceLocation, Mode> server = Map.of();
    private static String wire = "";
    private static volatile Map<ResourceLocation, Mode> client = Map.of();
    private static String lastClient = "";
    private ShelterRules() {}
    public static boolean validEntry(Object candidate) {
        if (!(candidate instanceof String s) || s.length() > 240 || s.indexOf('\n') >= 0 || s.indexOf('\r') >= 0) return false;
        int eq = s.lastIndexOf('=');
        if (eq <= 0 || eq == s.length()-1 || ResourceLocation.tryParse(s.substring(0,eq).trim()) == null) return false;
        try { Mode.valueOf(s.substring(eq+1).trim().toUpperCase(Locale.ROOT)); return true; }
        catch (IllegalArgumentException ex) { return false; }
    }
    private static Map<ResourceLocation, Mode> parse(List<? extends String> raw) {
        Map<ResourceLocation, Mode> result = new LinkedHashMap<>();
        for (String s : raw) {
            if (!validEntry(s)) continue;
            int eq = s.lastIndexOf('=');
            result.put(ResourceLocation.tryParse(s.substring(0,eq).trim()), Mode.valueOf(s.substring(eq+1).trim().toUpperCase(Locale.ROOT)));
            if (result.size() >= 128) break;
        }
        return Map.copyOf(result);
    }
    public static synchronized Map<ResourceLocation, Mode> serverRules() {
        List<? extends String> configured = WindConfig.SERVER_SHELTER_BLOCK_OVERRIDES.get();
        if (!lastServer.equals(configured)) {
            server = parse(configured);
            lastServer = List.copyOf(configured);
            List<String> canonical = new ArrayList<>();
            server.forEach((id, mode) -> canonical.add(id + "=" + mode.name()));
            wire = String.join("\n", canonical);
        }
        return server;
    }
    public static synchronized String serverWire() { serverRules(); return wire; }
    public static synchronized void accept(String encoded) {
        if (encoded.equals(lastClient)) return;
        client = parse(Arrays.asList(encoded.split("\n")));
        lastClient = encoded;
    }
    public static Map<ResourceLocation, Mode> clientRules() { return client; }
    public static Mode mode(Map<ResourceLocation, Mode> rules, BlockState state) {
        return rules.isEmpty() ? null : rules.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }
}
