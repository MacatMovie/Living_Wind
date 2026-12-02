package com.macatmovie.livingwind.client.gui;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Groups common compatibility pages without changing their saved config paths. */
public final class LivingWindCommonCompatibilityScreen extends Screen {
    private final Screen parent;
    private final List<String> sectionKeys;
    private final BiConsumer<String, Screen> openSection;
    private int scroll;

    public LivingWindCommonCompatibilityScreen(Screen parent, List<String> sectionKeys,
            BiConsumer<String, Screen> openSection) {
        this(parent, sectionKeys, openSection, Component.translatable("livingwind.config.section.compatibility"));
    }
    public LivingWindCommonCompatibilityScreen(Screen parent, List<String> sectionKeys,
            BiConsumer<String, Screen> openSection, Component title) {
        super(title);
        this.parent = parent;
        this.sectionKeys = List.copyOf(sectionKeys);
        this.openSection = openSection;
    }

    @Override
    protected void init() {
        clearWidgets();
        int top = 46;
        int visible = Math.max(1, (height - 100) / 26);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, sectionKeys.size() - visible)));
        int end = Math.min(sectionKeys.size(), scroll + visible);
        for (int i = scroll; i < end; i++) {
            String key = sectionKeys.get(i);
            // Labels on the left, action button on the right.
            int y = top + (i - scroll) * 26;
            addRenderableWidget(Button.builder(Component.translatable("livingwind.config.configure"), b ->
                openSection.accept(key, this)).bounds(width / 2 + 15, y, Math.min(125, Math.max(60, width / 2 - 22)), 20)
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("livingwind.config.section." + key))).build());
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
            .bounds(width / 2 - 75, height - 28, 150, 20).build());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (deltaY != 0) {
            scroll -= (int) Math.signum(deltaY);
            init();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        // Screen.render handles vanilla blur/dim before drawing its buttons. Draw
        // our custom labels afterward so they are not blurred with the background.
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.centeredText(font, title, width / 2, 17, 0xFFFFFFFF);
        int visible = Math.max(1, (height - 100) / 26);
        int end = Math.min(sectionKeys.size(), scroll + visible);
        for (int i = scroll; i < end; i++) {
            Component name = Component.translatable("livingwind.config.section." + sectionKeys.get(i));
            int left = Math.max(8, width / 2 - 150);
            int available = Math.max(10, width / 2 + 15 - left - 7);
            int y = 52 + (i - scroll) * 26;
            String label = name.getString();
            if (font.width(label) <= available) {
                g.text(font, label, left, y, 0xFFFFFFFF);
            } else {
                String first = font.plainSubstrByWidth(label, available);
                int space = first.lastIndexOf(' ');
                if (space > 0) first = first.substring(0, space);
                g.text(font, first, left, y - 5, 0xFFFFFFFF);
                g.text(font, font.plainSubstrByWidth(label.substring(first.length()).trim(), available), left, y + 5, 0xFFFFFFFF);
            }
        }
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }
}
