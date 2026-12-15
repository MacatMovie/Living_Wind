package com.macatmovie.livingwind.balloon;

import java.util.Arrays;

/** The low 24 bits are RGB. The high byte is a motion hint. Above 256, matching also uses color and position. */
public final class BalloonIds {
    public static final int LIMIT = 512;
    private BalloonIds() {}
    public static int[] append(int[] packed, int rgb) {
        if (packed.length >= LIMIT) return packed;
        int[] uses = new int[256];
        for (int entry : packed) uses[entry >>> 24]++;
        int id = 0;
        for (int i = 1; i < uses.length; i++) if (uses[i] < uses[id]) id = i;
        int[] next = Arrays.copyOf(packed, packed.length + 1);
        next[packed.length] = (id << 24) | (rgb & 0xFFFFFF);
        return next;
    }
    public static int[] restore(int[] saved) {
        return Arrays.copyOf(saved, Math.min(saved.length, LIMIT));
    }

    // Reassign only on removal. Start with unchanged slots and relax pairs to
    // minimize total squared travel, including transitions between inner layers.
    public static int[] without(int[] packed, int removed) {
        return without(packed, removed, null);
    }

    public static int[] without(int[] packed, int removed, Object owner) {
        int count = packed.length - 1;
        int[] sources = owner != null && ConfettiData.pockets(owner) != null ? new int[count] : null;
        int[] next = Arrays.copyOf(packed, count);
        if (count == 0 && sources == null) return next;
        BalloonLayout[] from = new BalloonLayout[count], to = new BalloonLayout[count];
        for (int i = 0; i < count; i++) {
            int source = i == removed ? count : i;
            next[i] = packed[source];
            if (sources != null) sources[i] = source;
            from[i] = BalloonLayout.slot(count + 1, source, 0, 0, 1);
            to[i] = BalloonLayout.slot(count, i, 0, 0, 1);
        }
        for (int pass = 0; pass < 5; pass++) {
            boolean changed = false;
            for (int i = 0; i < count; i++) {
                for (int k = i + 1; k < count; k++) {
                    double dot = (from[i].x()-from[k].x())*(to[i].x()-to[k].x())
                        + (from[i].y()-from[k].y())*(to[i].y()-to[k].y())
                        + (from[i].z()-from[k].z())*(to[i].z()-to[k].z());
                    if (dot >= -1e-9) continue;
                    BalloonLayout origin = from[i];
                    from[i] = from[k];
                    from[k] = origin;
                    int color = next[i];
                    next[i] = next[k];
                    next[k] = color;
                    if (sources != null) {
                        int old = sources[i];
                        sources[i] = sources[k];
                        sources[k] = old;
                    }
                    changed = true;
                }
            }
            if (!changed) break;
        }
        if (sources != null) ConfettiData.remap(owner, sources);
        return next;
    }
    public static int hitToken(int[] colors, int slot) {
        // Nine slot bits distinguish even same-color balloons with repeated motion hints.
        return (Integer.rotateLeft(colors[slot] * 0x9E3779B9, 13) ^ colors.length * 0x85EBCA6B) & ~511 | slot;
    }
    public static double clientReach(int count) { return 2.7 + .68 * Math.sqrt(count) * TetherSettings.scale(true); }
    public static double reach(int count) { return 2.7 + .68 * Math.sqrt(count) * TetherSettings.scale(false); }
}
