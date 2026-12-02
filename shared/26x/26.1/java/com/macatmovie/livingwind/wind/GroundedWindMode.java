package com.macatmovie.livingwind.wind;

/** Grounded behavior only; airborne force remains independently configured. */
public enum GroundedWindMode {
    LEGACY, PUSH, DIRECTIONAL, BOTH, OFF;
    public static GroundedWindMode fromFlags(int flags) {
        return switch ((flags >>> 16) & 7) {
            case 1 -> PUSH; case 2 -> DIRECTIONAL; case 3 -> BOTH; case 4 -> OFF; default -> LEGACY;
        };
    }
    // Retain the old serialized ordinal for beta configs, but never offer it in the UI.
    public GroundedWindMode visible(boolean oldDirectional) {
        return this == LEGACY ? (oldDirectional ? DIRECTIONAL : PUSH) : this;
    }
    public GroundedWindMode nextVisible(boolean oldDirectional) {
        return switch (visible(oldDirectional)) {
            case PUSH -> DIRECTIONAL; case DIRECTIONAL -> BOTH; case BOTH -> OFF; default -> PUSH;
        };
    }
    public static final String HELP = "PUSH: wind physically moves entities even when stationary, including sideways. DIRECTIONAL: moving with wind speeds them up; moving against it slows them down, with no passive drift. BOTH: combines these effects. OFF: no grounded wind. Airborne wind is independent.";
    public int flags() { return ordinal() << 16; }
    public boolean directional() { return this == DIRECTIONAL || this == BOTH; }
    public boolean pushes() { return this == PUSH || this == BOTH || this == LEGACY; }
}
