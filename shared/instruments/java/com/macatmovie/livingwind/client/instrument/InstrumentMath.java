package com.macatmovie.livingwind.client.instrument;

/** Pure math shared by all loader versions. Bearings point in the direction air travels. */
public final class InstrumentMath {
    private static final String[] CARDINAL = {"S","SW","W","NW","N","NE","E","SE"};
    private InstrumentMath() {}
    /** Fail neutral for malformed external wind data, not NaN animation state. */
    public static float nonnegative(float value) { return Float.isFinite(value) ? Math.max(0f,value) : 0f; }
    public static float wrap(float angle) { return Float.isFinite(angle) ? (angle % 360f + 360f) % 360f : 0f; }
    public static float shortest(float from, float to) { return wrap(to - from + 180f) - 180f; }
    public static float speed(float strength) {
        strength = nonnegative(strength);
        return strength <= .025f ? 0f : Math.min(strength, 2.5f) * 10f;
    }
    public static float approachSpeed(float current, float target, float dt) {
        current = nonnegative(current);
        target = nonnegative(target);
        dt = nonnegative(dt);
        float next = current + (target-current)*(1f-(float)Math.exp(-dt/(target>current?7f:13f)));
        return target == 0f && next < .025f ? 0f : next;
    }
    /** Faster paper rotor, independent of the anemometer speed. */
    public static float pinwheelSpeed(float strength){return 3f*speed(strength);}
    /** Signed wind projection: +Z-front incoming wind spins counterclockwise. */
    public static float projectedSpeed(float strength, float bearing, float normalX, float normalZ) {
        double radians = Math.toRadians(bearing);
        float dot = (float)(-Math.sin(radians)*normalX + Math.cos(radians)*normalZ);
        return Math.abs(dot) < 0.0001f ? 0f : -pinwheelSpeed(strength)*Math.max(-1f,Math.min(1f,dot));
    }
    public static float approachSigned(float current, float target, float dt) {
        if (!Float.isFinite(current)) current=0;
        if (!Float.isFinite(target)) target=0;
        float next = current+(target-current)*(1f-(float)Math.exp(-nonnegative(dt)/(Math.abs(target)>Math.abs(current)?7f:13f)));
        return target==0f && Math.abs(next)<.025f ? 0f : next;
    }
    /** Gauge endpoints match the old reading at strength 0.4 (40.8 degrees). */
    public static float needle(float fraction) {
        return 40.8f * (1f - 2f * Math.min(1f, nonnegative(fraction)));
    }
    /** Choose outward or either tangent to a wall; old opposite states remain valid. */
    public static int wallRotation(int outward, int requested) {
        int delta = Math.floorMod(requested-outward+8,16)-8;
        return Math.floorMod(outward+(delta>2?4:delta< -2?-4:0),16);
    }
    public static int frame(float angle, int count) { return Math.floorMod(Math.round(wrap(angle)*count/360f),count); }
    public static int gauge(float strength) { return Math.min(10, Math.max(0, Math.round(nonnegative(strength)*4f))); }
    public static int direction(float strength,float bearing,float yaw) { return nonnegative(strength) <= .025f || !Float.isFinite(bearing) || !Float.isFinite(yaw) ? 32 : frame(bearing-yaw,32); }
    public static String cardinal(float bearing) { return CARDINAL[frame(bearing,8)]; }
}
