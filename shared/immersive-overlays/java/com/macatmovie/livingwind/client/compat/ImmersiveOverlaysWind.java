package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.api.ClientWindApi;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.util.Locale;

/** Optional bridge to Immersive Overlays' own inventory detection and wind HUD. */
public final class ImmersiveOverlaysWind {
    public static final int DIRECTION = 1, STRENGTH = 2;
    private static final boolean CLIENT_EDITION = "livingwind_client".equals(LivingWind.MOD_ID);
    private static final Object POINTER_ID = LivingWind.id("wind_compass"), ANEMOMETER_ID = LivingWind.id("anemometer");
    private static final String[] CARDINAL = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
    private static int instruments;
    private static WeakReference<Object> scannedPlayer = new WeakReference<>(null);
    private static WeakReference<Object> scannedLevel = new WeakReference<>(null);
    private static Constructor<?> pairConstructor;
    private static Object cachedPair;
    private static int cachedMask, cachedBearing, cachedHundredths, cachedIntensity;
    private static boolean pairFailed;
    private static long renderedAt;
    private static int renderedMask;
    private static WeakReference<Object> renderedLevel = new WeakReference<>(null);
    private ImmersiveOverlaysWind() {}

    public static void beginScan(boolean all) {
        Minecraft mc = Minecraft.getInstance();
        if (scannedPlayer.get() != mc.player) scannedPlayer = new WeakReference<>(mc.player);
        if (scannedLevel.get() != mc.level) scannedLevel = new WeakReference<>(mc.level);
        instruments = all ? DIRECTION | STRENGTH : 0;
    }
    public static void observeItem(ItemStack stack) {
        if (CLIENT_EDITION || instruments == 3 || stack.isEmpty()) return;
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (POINTER_ID.equals(id)) instruments |= DIRECTION;
        else if (ANEMOMETER_ID.equals(id)) instruments |= STRENGTH;
    }
    public static int activeMask() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !ClientWindApi.hasWindState() || pairFailed) return 0;
        if (CLIENT_EDITION) return DIRECTION | STRENGTH;
        return scannedLevel.get() == mc.level && scannedPlayer.get() == mc.player ? instruments : 0;
    }
    public static Object replacePair(Object original, int mask) {
        if (original == null || mask == 0 || pairFailed) return original;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return original;
        float strength = ClientWindApi.localStrength();
        if (!Float.isFinite(strength) || strength < 0 || mc.player.isInWater() || mc.player.isInLava()) strength = 0;
        float direction = ClientWindApi.directionDegrees();
        int bearing = strength <= .025f || !Float.isFinite(direction) ? -1 : Math.floorMod(Math.round(direction / 45f), 8);
        int hundredths = (mask & STRENGTH) != 0 ? Math.round(strength * 100f) : 0;
        if ((mask & DIRECTION) == 0) bearing = -1;
        int intensity = strength <= .025f ? 0 : strength < .8f ? 1 : strength < 1.6f ? 2 : 3;
        try {
            if (pairConstructor == null || pairConstructor.getDeclaringClass() != original.getClass()) {
                pairConstructor = original.getClass().getConstructor(Component.class, String.class);
                cachedPair = null;
            }
            // Only rebuild the text and native WindPair when a displayed reading changes.
            if (cachedPair == null || mask != cachedMask || bearing != cachedBearing || hundredths != cachedHundredths || intensity != cachedIntensity) {
                Component directionText = bearing < 0 ? Component.translatable("livingwind.overlay.wind.calm") : Component.literal(CARDINAL[bearing]);
                String amount = String.format(Locale.ROOT, "%.2f", hundredths / 100.0);
                Component label = mask == DIRECTION ? Component.translatable("livingwind.overlay.wind.direction", directionText)
                    : mask == STRENGTH ? Component.translatable("livingwind.overlay.wind.strength", amount)
                    : Component.translatable("livingwind.overlay.wind.both", directionText, amount);
                cachedPair = pairConstructor.newInstance(label, "wind_" + intensity);
                cachedMask = mask; cachedBearing = bearing; cachedHundredths = hundredths; cachedIntensity = intensity;
            }
            renderedMask = mask;
            renderedAt = System.nanoTime();
            if (renderedLevel.get() != mc.level) renderedLevel = new WeakReference<>(mc.level);
            return cachedPair;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            // Fail open to the original overlay; never break the render loop.
            pairFailed = true;
            return original;
        }
    }
    public static boolean covers(int mask) {
        return renderedAt != 0 && renderedLevel.get() == Minecraft.getInstance().level
            && (activeMask() & mask) != 0 && (renderedMask & mask) != 0
            && System.nanoTime() - renderedAt < 500_000_000L;
    }
}
