package com.macatmovie.livingwind.wind;

/** Daily atmospheric identity, independent of gusts, weather and shorter windy periods. */
public enum DailyWindProfile {
    CALM, ORDINARY, BREEZY;

    public static DailyWindProfile fromSavedId(int id, float legacyOffset) {
        if (id >= 0 && id < values().length) return values()[id];
        // Legacy calm offsets are <= -0.125; ordinary offsets are > -0.045 and < 0.255.
        return legacyOffset < -0.08f ? CALM : legacyOffset >= 0.255f ? BREEZY : ORDINARY;
    }

    public static boolean breezyAllowed(long day, long lastBreezyDay) {
        return lastBreezyDay == Long.MIN_VALUE || lastBreezyDay != day - 1L;
    }

    public static DailyWindProfile roll(float roll, float calmChance, float breezyChance,
                                         long day, long lastBreezyDay) {
        if (roll < calmChance) return CALM;
        if (roll < Math.min(1.0f, calmChance + breezyChance) && breezyAllowed(day, lastBreezyDay)) return BREEZY;
        return ORDINARY;
    }
}
