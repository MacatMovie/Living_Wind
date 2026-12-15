package com.macatmovie.livingwind.balloon;

import java.util.Arrays;

/** Plain RGB entries are the original one-color portions. A mix stores its length
 * in the first high byte so older fillings need no migration. */
public final class PaperPalette {
    public static final int LIMIT = 18;
    private PaperPalette() {}

    public static int width(int[] data, int index) {
        return Math.min(data.length - index, Math.min(LIMIT, Math.max(1, data[index] >>> 24)));
    }

    public static int portions(int[] data) {
        int n = 0;
        for (int i = 0; i < data.length; i += width(data, i)) n++;
        return n;
    }

    // Give each occupied crafting slot equal weight. Reduce exact repeated ratios
    // and stratify large combinations so repeated remixing cannot grow the payload.
    public static int[] mix(int[][] inputs, int count) {
        int common = 1;
        for (int i = 0; i < count; i++) {
            int length = inputs[i].length;
            common = common / gcd(common, length) * length;
        }
        int per = Math.min(common, LIMIT / count);
        int[] out = new int[count * per];
        for (int i = 0; i < count; i++) {
            int[] p = inputs[i];
            for (int j = 0; j < per; j++)
                out[i * per + j] = p[(2*j+1)*p.length/(2*per)] & 0xFFFFFF;
        }
        Arrays.sort(out);
        int factor = 0;
        for (int i = 0; i < out.length;) {
            int start = i++;
            while (i < out.length && out[i] == out[start]) i++;
            factor = gcd(factor, i-start);
        }
        for (int i = 0; i < out.length / factor; i++) out[i] = out[i*factor];
        out = Arrays.copyOf(out, out.length / factor);
        if (out.length > 1) out[0] |= out.length << 24;
        return out;
    }

    private static int gcd(int a, int b) {
        while (b != 0) { int r = a % b; a = b; b = r; }
        return a;
    }
}
