package com.macatmovie.livingwind.client.gui;

import com.macatmovie.livingwind.client.ShelterBlockOverrides;
import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Explicit shelter block overrides; absent entries use automatic detection. */
public final class ShelterBlockOverrideScreen extends GroupedConfigListScreen {
    private final Map<String, ShelterBlockOverrides.Mode> overrides = new LinkedHashMap<>();
    private final boolean serverRules;
    public ShelterBlockOverrideScreen(Screen parent) { this(parent, false); }
    public ShelterBlockOverrideScreen(Screen parent, boolean serverRules) {
        super(parent, serverRules ? "Server Shelter Block Overrides" : "Local Visual Shelter Overrides");
        this.serverRules = serverRules;
        for (String raw : (serverRules ? com.macatmovie.livingwind.config.WindConfig.SERVER_SHELTER_BLOCK_OVERRIDES.get() : ClientWindConfig.SHELTER_BLOCK_OVERRIDES.get())) {
            if (!ShelterBlockOverrides.validEntry(raw)) continue;
            int eq = raw.lastIndexOf('=');
            overrides.put(raw.substring(0, eq).trim(), ShelterBlockOverrides.Mode.valueOf(raw.substring(eq + 1).trim().toUpperCase(Locale.ROOT)));
        }
    }
    @Override protected String helpText() { return serverRules ? "Shared shelter rules (max 128). Remote servers edit livingwind-common.toml. BLOCKING stops airflow; PERMEABLE lets it pass." : "Visual-only rules. Server shelter rules take priority. Remove an entry to restore automatic detection."; }
    @Override protected List<Entry> entries() {
        List<Entry> result = new ArrayList<>();
        for (String id : overrides.keySet()) result.add(new Entry(id, false, true));
        return result;
    }
    @Override protected void addEntryWidgets(Entry e, int left, int y) {
        Button b = Button.builder(Component.literal(overrides.get(e.id()).name()), button -> {
            var next = overrides.get(e.id()) == ShelterBlockOverrides.Mode.BLOCKING
                ? ShelterBlockOverrides.Mode.PERMEABLE : ShelterBlockOverrides.Mode.BLOCKING;
            overrides.put(e.id(), next);
            button.setMessage(Component.literal(next.name()));
        }).tooltip(Tooltip.create(Component.literal("Toggle whether this block stops wind")))
            .bounds(left + 301, y, 101, 20).build();
        addRowWidget(b);
        addRowWidget(Button.builder(Component.literal("×"), button -> {
            overrides.remove(e.id()); refreshRows();
        }).tooltip(Tooltip.create(Component.literal("Restore automatic detection")))
            .bounds(left + 413, y, 25, 20).build());
    }
    private void add(String id) {
        if (serverRules && overrides.size() >= 128 && !overrides.containsKey(id)) return;
        overrides.putIfAbsent(id, ShelterBlockOverrides.Mode.BLOCKING); refreshRows();
    }
    @Override protected void onAddEntry() {
        Set<String> ids = new HashSet<>(overrides.keySet());
        minecraft.gui.setScreen(new BlockPickerScreen(this, ids, this::add, Component.literal("Add Shelter Blocks")));
    }
    @Override protected void onSave() {
        List<String> encoded = new ArrayList<>();
        for (var entry : overrides.entrySet()) encoded.add(entry.getKey() + "=" + entry.getValue().name());
        if (serverRules && minecraft.level != null && !minecraft.hasSingleplayerServer()) {
            minecraft.gui.setScreen(parent);
            return;
        }
        if (serverRules) {
            com.macatmovie.livingwind.config.WindConfig.SERVER_SHELTER_BLOCK_OVERRIDES.set(encoded);
            com.macatmovie.livingwind.config.WindConfig.SERVER_SHELTER_BLOCK_OVERRIDES.save();
        } else {
            ClientWindConfig.SHELTER_BLOCK_OVERRIDES.set(encoded);
            ClientWindConfig.SHELTER_BLOCK_OVERRIDES.save();
        }
        minecraft.gui.setScreen(parent);
    }
}
