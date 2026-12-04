package com.macatmovie.livingwind.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.macatmovie.livingwind.LivingWind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.LoggerFactory;

/** Local membership cache, never changes registry tags or traverses world blocks. */
public final class LocalEmitterTags {
    private static final AtomicBoolean DIRTY = new AtomicBoolean(true);
    private static final List<TagKey<Block>> BLOCK_TAGS = List.of(WindBlockTags.LEAF_EMITTERS,
        WindBlockTags.GRASS_EMITTERS, WindBlockTags.DUST_EMITTERS, WindBlockTags.SAND_EMITTERS,
        WindBlockTags.SNOW_EMITTERS, WindBlockTags.NETHER_AMBIENT_EMITTERS);
    private record Snapshot(Map<TagKey<Block>,Set<Block>> blocks, Set<ResourceLocation> immune) {}
    private static volatile Snapshot cache = new Snapshot(Map.of(), Set.of());
    private LocalEmitterTags() {}
    public static void invalidate() { DIRTY.set(true); }
    public static boolean matches(BlockState state, TagKey<Block> tag) {
        Set<Block> local = cache.blocks.get(tag);
        return (local != null && local.contains(state.getBlock())) || state.is(tag);
    }
    public static boolean immune(ResourceLocation id) { return cache.immune.contains(id); }
    /** One rebuild on resource/tag/world change, no recurring registry or terrain scan. */
    public static boolean refresh(ClientLevel level) {
        if (level == null || !DIRTY.getAndSet(false)) return false;
        Map<TagKey<Block>,Set<Block>> blocks = new HashMap<>();
        for (TagKey<Block> tag : BLOCK_TAGS) {
            Set<Block> values = new HashSet<>();
            resolve(BuiltInRegistries.BLOCK, tag, "block", values, new HashSet<>());
            blocks.put(tag, Set.copyOf(values));
        }
        TagKey<ParticleType<?>> immuneTag = TagKey.create(Registries.PARTICLE_TYPE, LivingWind.id("wind_immune"));
        Set<ParticleType<?>> types = new HashSet<>();
        resolve(BuiltInRegistries.PARTICLE_TYPE, immuneTag, "particle_type", types, new HashSet<>());
        Set<ResourceLocation> ids = new HashSet<>();
        for (ParticleType<?> type : types) { var id = BuiltInRegistries.PARTICLE_TYPE.getKey(type); if (id != null) ids.add(id); }
        cache = new Snapshot(Map.copyOf(blocks), Set.copyOf(ids));
        return true;
    }
    private static <T> void resolve(Registry<T> registry, TagKey<T> tag, String folder, Set<T> result, Set<ResourceLocation> visiting) {
        ResourceLocation id = tag.location();
        if (!visiting.add(id)) return;
        try {
            if ("livingwind".equals(id.getNamespace())) {
                var path = LivingWind.id("local_tags/" + folder + "/" + id.getPath() + ".json");
                // Resource-stack support keeps local data pack-like definitions overridable by resource packs.
                Set<T> local = new HashSet<>();
                for (var resource : Minecraft.getInstance().getResourceManager().getResourceStack(path)) {
                    try (var reader = resource.openAsReader()) {
                        var json = JsonParser.parseReader(reader).getAsJsonObject();
                        if (json.has("replace") && json.get("replace").getAsBoolean()) local.clear();
                        for (JsonElement element : json.getAsJsonArray("values")) {
                            String raw = element.isJsonObject() ? element.getAsJsonObject().get("id").getAsString() : element.getAsString();
                            boolean nested = raw.startsWith("#");
                            var ref = ResourceLocation.tryParse(nested ? raw.substring(1) : raw);
                            if (ref == null) continue;
                            if (nested) resolve(registry, TagKey.create(tag.registry(), ref), folder, local, visiting);
                            else if (registry.containsKey(ref)) local.add(registry.get(ref));
                        }
                    } catch (Exception ex) {
                        LoggerFactory.getLogger("LivingWind/LocalTags").warn("Could not load {}", path, ex);
                    }
                }
                result.addAll(local);
            }
            // Vanilla/server tag membership remains available and is never mutated.
            registry.getTag(tag).ifPresent(holders -> holders.forEach(holder -> result.add(holder.value())));
        } finally { visiting.remove(id); }
    }
}
