package com.macatmovie.livingwind.server;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.ConfigSpec.CorrectionAction;
import com.electronwill.nightconfig.toml.TomlParser;
import com.macatmovie.livingwind.config.WindConfig;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import com.electronwill.nightconfig.core.concurrent.ConcurrentCommentedConfig;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


/** Reload only our already registered common/local config, leaving loader ownership intact. */
public final class CommonConfigReload {
    private static volatile ModConfig config;
    private CommonConfigReload() {}

    public static void onLoad(ModConfigEvent.Loading event) {
        ModConfig loaded = event.getConfig();
        if ("livingwind-common.toml".equals(loaded.getFileName()) && "livingwind".equals(loaded.getModId())) {
            config = loaded;
        }
    }

    public static void reload() throws Exception {
        ModConfig registered = config;
        if (registered == null || !WindConfig.SPEC.isLoaded())
            throw new IllegalStateException("Living Wind common config is not loaded");
        Path path = registered.getFullPath();
        if (path == null || !Files.isRegularFile(path))
            throw new IllegalStateException("Missing livingwind-common.toml");
        CommentedConfig candidate;
        try (var reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            candidate = new TomlParser().parse(reader);
        }
        // The native spec validates ranges, enums and list entries. Corrections here are made
        // only to a detached copy; comments and unrelated unknown keys are not errors.
        List<String> invalid = new ArrayList<>();
        WindConfig.SPEC.correct(candidate, (action, key, oldValue, corrected) -> {
            if (action != CorrectionAction.REMOVE) invalid.add(String.join(".", key));
        });
        if (!invalid.isEmpty()) throw new IllegalArgumentException("Missing or invalid setting: " + invalid.get(0));
        // Keep the registered ILoadedConfig and watcher intact. NightConfig supports an
        // atomic bulk update of the existing data rather than replacing the loader's object.
        var loaded = registered.getLoadedConfig();
        if (loaded == null) throw new IllegalStateException("Living Wind common config was unloaded");
        if (!(loaded.config() instanceof ConcurrentCommentedConfig live))
            throw new IllegalStateException("Unsupported Living Wind config storage");
        live.bulkCommentedUpdate(view -> {
            // The staged tree was validated above; only update known values, never save.
            copyValues(candidate, view, List.of());
        });
        if (registered.getLoadedConfig() != loaded)
            throw new IllegalStateException("Config was reloaded concurrently; please retry");
        WindConfig.SPEC.afterReload();
    }

    private static void copyValues(CommentedConfig source, CommentedConfig target, List<String> parent) {
        for (var entry : source.valueMap().entrySet()) {
            List<String> path = new ArrayList<>(parent);
            path.add(entry.getKey());
            if (entry.getValue() instanceof CommentedConfig nested) copyValues(nested, target, path);
            else target.set(path, entry.getValue());
        }
    }

}
