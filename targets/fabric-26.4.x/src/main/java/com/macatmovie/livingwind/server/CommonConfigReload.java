package com.macatmovie.livingwind.server;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.fabric.config.FabricConfigSpec.ConfigValue;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Full-edition server config reader. Stage every change before touching live values. */
public final class CommonConfigReload {
    private CommonConfigReload() {}

    public static void reload() throws Exception {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("livingwind-common-fabric.json");
        if (!Files.isRegularFile(path)) throw new IllegalStateException("Missing " + path.getFileName());
        JsonObject candidate;
        try (JsonReader reader = new JsonReader(Files.newBufferedReader(path, StandardCharsets.UTF_8))) {
            // Reading via the adapter avoids Gson.fromJson/JsonParser temporarily enabling lenient mode.
            reader.setLenient(false);
            candidate = new Gson().getAdapter(JsonElement.class).read(reader).getAsJsonObject();
            if (reader.peek() != JsonToken.END_DOCUMENT) throw new IllegalArgumentException("Trailing JSON content");
        }
        Map<ConfigValue<?>, Object> staged = new LinkedHashMap<>();
        for (var entry : WindConfig.SPEC.entries().entrySet()) {
            JsonElement raw = candidate.get(entry.getKey());
            // Old configs can omit newly introduced keys; preserve the current value.
            if (raw == null) continue;
            ConfigValue<?> setting = entry.getValue();
            try {
                Object value = convert(raw, setting.getDefault());
                if (!setting.accepts(value)) throw new IllegalArgumentException("outside allowed values");
                staged.put(setting, value);
            } catch (RuntimeException invalid) {
                throw new IllegalArgumentException("Invalid setting: " + entry.getKey(), invalid);
            }
        }
        if (staged.isEmpty()) throw new IllegalArgumentException("No recognized Living Wind settings in " + path.getFileName());
        staged.forEach(CommonConfigReload::apply);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object convert(JsonElement raw, Object def) {
        if (def instanceof List<?>) {
            List<String> list = new ArrayList<>();
            for (JsonElement element : raw.getAsJsonArray()) {
                if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString())
                    throw new IllegalArgumentException("Expected a list of strings");
                list.add(element.getAsString());
            }
            return List.copyOf(list);
        }
        var primitive = raw.getAsJsonPrimitive();
        if (def instanceof Boolean && primitive.isBoolean()) return primitive.getAsBoolean();
        if (def instanceof Integer && primitive.isNumber()) return primitive.getAsBigDecimal().intValueExact();
        if (def instanceof Double && primitive.isNumber()) {
            double value = primitive.getAsDouble();
            if (Double.isFinite(value)) return value;
        }
        if (def instanceof Enum<?> e && primitive.isString()) return Enum.valueOf(e.getDeclaringClass(), primitive.getAsString());
        if (def instanceof String && primitive.isString()) return primitive.getAsString();
        throw new IllegalArgumentException("Unexpected value type");
    }

    @SuppressWarnings("unchecked")
    private static <T> void apply(ConfigValue<T> setting, Object value) {
        // Unlike set(), this never writes the config file.
        setting.setWithoutSaving((T) value);
    }
}
