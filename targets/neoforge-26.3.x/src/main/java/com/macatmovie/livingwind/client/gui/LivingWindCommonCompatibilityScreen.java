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
    private int grab = -1;
    private int rows() { return Math.max(1,(height-100)/26); }
    private int track() { return rows()*26-6; }
    private int thumb() { return Math.max(12,track()*rows()/Math.max(1,sectionKeys.size())); }
    private int topY() { return 46+scroll*(track()-thumb())/Math.max(1,sectionKeys.size()-rows()); }
    private int barX() { return Math.min(width-12,width/2+146); }
    private void seek(double y) {
        int max=sectionKeys.size()-rows();
        int n=Math.max(0,Math.min(max,(int)Math.round((y-46-grab)*max/Math.max(1,track()-thumb()))));
        if (n!=scroll) { scroll=n; init(); }
    }
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double x=event.x(), y=event.y(); int b=event.button();
        if (b==0 && sectionKeys.size()>rows() && x>=barX()-2 && x<=barX()+8 && y>=46 && y<=46+track()) {
            grab=y>=topY() && y<topY()+thumb() ? (int)y-topY() : thumb()/2;
            seek(y); return true;
        }
        return super.mouseClicked(event,doubleClick);
    }
    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
        double y=event.y(); int b=event.button();
        if (grab>=0 && b==0) { seek(y); return true; }
        return super.mouseDragged(event,dx,dy);
    }
    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        int b=event.button();
        if (grab>=0 && b==0) { grab=-1; return true; }
        return super.mouseReleased(event);
    }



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
                openSection.accept(key, this)).bounds(width / 2 + 15, y, Math.min(125, Math.max(60, width / 2 - 34)), 20)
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
        if (sectionKeys.size()>rows()) {
            int x=barX(),y=topY();
            g.fill(x,46,x+6,46+track(),0xff101010);
            g.fill(x,y,x+6,y+thumb(),grab>=0 ? 0xffffffff : 0xffbbbbbb);
        }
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
