package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.ItemStack;

/** A single local held-weather animation state. No block entities, scans, or packets. */
public final class HeldWeatherMotion {
    private static ClientLevel level;
    private static boolean initialized, active;
    private static float bearing, oldBearing, rotor, oldRotor, speed;
    private static long tickNanos;
    private HeldWeatherMotion() {}
    public static boolean vane(ItemStack item) {
        return item.is(ModItems.WIND_VANE.get()) || item.is(ModItems.BIRD_WIND_VANE.get()) || item.is(ModItems.REDSTONE_WIND_VANE.get());
    }
    public static boolean mill(ItemStack item) {
        return item.is(ModItems.WINDMILL.get()) || item.is(ModItems.REDSTONE_WINDMILL.get());
    }
    private static boolean weather(ItemStack item) { return vane(item) || mill(item); }
    public static void tick() {
        var mc = Minecraft.getInstance();
        if (level != mc.level || mc.player == null || !ClientWindState.hasServerState()) {
            level=mc.level; initialized=false; active=false; bearing=oldBearing=0; rotor=oldRotor=speed=0;
        }
        if (mc.level==null || mc.player==null || !ClientWindState.hasServerState() || mc.isPaused()) return;
        var player=mc.player;
        if (!weather(player.getMainHandItem()) && !weather(player.getOffhandItem())) {
            active=false; speed=0; oldRotor=rotor; oldBearing=bearing; return;
        }
        active=true;
        float strength=InstrumentClient.strength(player);
        oldBearing=bearing; oldRotor=rotor; tickNanos=System.nanoTime();
        if (!initialized) { bearing=oldBearing=InstrumentMath.wrap(ClientWindState.directionDegrees()); initialized=true; }
        else if (strength>.025f) bearing=InstrumentMath.wrap(bearing+InstrumentMath.shortest(bearing,ClientWindState.directionDegrees())*.22f);
        float target=strength<=.025f?0f:(2f+44f*Math.min(2f,strength))*.3f;
        speed+=(target-speed)*(1f-(float)Math.exp(-1f/(target>speed?15f:28f)));
        if (target==0 && speed<.025f) speed=0;
        rotor=InstrumentMath.wrap(rotor+speed);
    }
    /** kind 3: decorative vane; kind 4: windmill. Same axes as their placed renderers. */
    public static InstrumentClient.Visual snapshot(ItemStack item, boolean animate) {
        boolean isVane=vane(item);
        int kind=isVane?3:4;
        var mc=Minecraft.getInstance();
        if (!animate || !active || mc.level!=level || mc.player==null || !ClientWindState.hasServerState()
            || (mc.player.getMainHandItem().getItem()!=item.getItem() && mc.player.getOffhandItem().getItem()!=item.getItem()))
            return new InstrumentClient.Visual(kind,0,isVane?90f:25f,0);
        float f=mc.isPaused()?1f:Math.max(0f,Math.min(1f,(System.nanoTime()-tickNanos)/50_000_000f));
        float heading=InstrumentMath.wrap(oldBearing+InstrumentMath.shortest(oldBearing,bearing)*f);
        float relative=heading-mc.player.getYRot();
        float yaw=isVane?-relative+(ClientWindConfig.WIND_VANE_POINTS_DOWNWIND.get()?180f:0f)
            :270f-relative+(ClientWindConfig.WINDMILL_POINTS_DOWNWIND.get()?180f:0f);
        float phase=InstrumentMath.wrap(oldRotor+InstrumentMath.shortest(oldRotor,rotor)*f);
        return new InstrumentClient.Visual(kind,phase,InstrumentMath.wrap(yaw),0);
    }
}
