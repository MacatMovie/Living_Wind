package com.macatmovie.livingwind.client.gui;

import com.macatmovie.livingwind.wind.EntityWindFilter;
import com.macatmovie.livingwind.config.WindConfig;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Per-entity wind strength, preserving only actual user overrides. */
public final class EntityResponseMultiplierListScreen extends GroupedConfigListScreen {
    private final Map<String, String> overrides = new LinkedHashMap<>();
    private final Map<String, EditBox> boxes = new LinkedHashMap<>();
    public EntityResponseMultiplierListScreen(Screen parent) {
        super(parent, "Entity Wind Response Multipliers");
        for (String raw : WindConfig.ENTITY_WIND_MULTIPLIERS.get()) {
            int eq = raw.lastIndexOf('=');
            if (eq > 0) {
                String id = raw.substring(0, eq).trim();
                String value = raw.substring(eq + 1).trim();
                overrides.put(id, value);
            }
        }
    }
    @Override protected String helpText() { return "1.0 = normal, 0 = no wind, 10 = maximum; blacklist takes priority."; }
    @Override protected List<Entry> entries() {
        List<Entry> result = new ArrayList<>();
        for (String id : overrides.keySet()) result.add(new Entry(id, false, true));
        return result;
    }
    private String value(String id) { return overrides.getOrDefault(id, "1.0"); }
    @Override protected void addEntryWidgets(Entry e, int left, int y) {
        EditBox box = new EditBox(font, left + 301, y, 80, 20, Component.literal("Multiplier"));
        box.setValue(value(e.id()));
        box.setEditable(!e.builtin() || editDefaults);
        NumericEditValidation.install(box, v -> v.isEmpty() || v.matches("\\d*(?:\\.\\d*)?"), v -> update(e.id(), v));
        boxes.put(e.id(), addRowWidget(box));
        if (!e.builtin() || editDefaults) {
            Button.OnPress reset = b -> {
                commitVisible();
                overrides.remove(e.id());
                refreshRows();
            };
            addRowWidget(e.builtin()
                ? new RestoreDefaultButton(left + 413, y, 25, 20, reset, "Reset to default multiplier")
                : Button.builder(Component.literal("×"), reset)
                    .tooltip(Tooltip.create(Component.literal("Remove custom multiplier")))
                    .bounds(left + 413, y, 25, 20).build());
        }
    }
    private void update(String id, String raw) {
        if (raw == null || raw.isBlank()) return;
        try {
            double n = Double.parseDouble(raw);
            if (Double.isFinite(n) && n >= 0 && n <= 10) overrides.put(id, raw);
        } catch (NumberFormatException ignored) {}
    }
    @Override protected void beforeRowsChange() { commitVisible(); }
    private void commitVisible() {
        for (var e : boxes.entrySet()) {
            update(e.getKey(), e.getValue().getValue());
        }
        boxes.clear();
    }
    private void add(String id) { overrides.putIfAbsent(id, "1.0"); refreshRows(); }
    @Override protected void onAddEntry() {
        minecraft.gui.setScreen(new ProjectileTypePickerScreen(this, new HashSet<>(allIds()), this::add,
            Component.literal("Add Entity Response"), id -> false));
    }
    private List<String> allIds() { List<String> ids = new ArrayList<>(); for (Entry e : entries()) ids.add(e.id()); return ids; }
    @Override protected void onSave() {
        List<String> encoded = new ArrayList<>();
        for (var e : overrides.entrySet()) encoded.add(e.getKey() + "=" + e.getValue());
        WindConfig.ENTITY_WIND_MULTIPLIERS.set(encoded);
        WindConfig.ENTITY_WIND_MULTIPLIERS.save();
        EntityWindFilter.refresh();
        minecraft.gui.setScreen(parent);
    }
}
