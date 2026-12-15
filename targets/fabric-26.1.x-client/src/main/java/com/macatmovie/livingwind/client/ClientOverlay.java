package com.macatmovie.livingwind.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;
import com.macatmovie.livingwind.fabric.config.FabricConfigSpec;
import java.lang.ref.WeakReference;

/** Called only by the optional Immersive Overlays wind hook. */
public final class ClientOverlay {
    private ClientOverlay() {}
    public enum Mode { DISABLED, COMPASS_IN_INVENTORY, ALWAYS }
    private static FabricConfigSpec.EnumValue<Mode> mode;
    private static WeakReference<Object> owner = new WeakReference<>(null);
    private static int checkedAt;
    private static boolean compass;

    public static void define(FabricConfigSpec.Builder b) {
        b.translation("livingwind.config.section.immersiveOverlays").push("immersiveOverlays");
        mode = b.comment("Show both wind readings with a compass, always, or leave Immersive Overlays unchanged.")
            .translation("livingwind.config.windOverlayMode").defineEnum("windOverlayMode", Mode.DISABLED);
        b.pop();
    }

    public static boolean visible() {
        if (mode == null) return false;
        Mode choice = mode.get();
        if (choice != Mode.COMPASS_IN_INVENTORY) return choice == Mode.ALWAYS;
        var player = Minecraft.getInstance().player;
        if (player == null) return false;
        // Immersive Overlays can bypass item callbacks in its show-all mode.
        // Check the main inventory and offhand at most once per five ticks.
        if (owner.get() != player || player.tickCount < checkedAt || player.tickCount - checkedAt >= 5) {
            if (owner.get() != player) owner = new WeakReference<>(player);
            checkedAt = player.tickCount;
            compass = player.getOffhandItem().is(Items.COMPASS);
            if (!compass) {
                var inventory = player.getInventory();
                for (int i = 0; i < 36; i++) {
                    if (inventory.getItem(i).is(Items.COMPASS)) { compass = true; break; }
                }
            }
        }
        return compass;
    }
}
