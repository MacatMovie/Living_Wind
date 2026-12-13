package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import java.util.Locale;
import java.util.function.Consumer;

/** Local readouts and continuous held-item motion. No stack NBT changes or network traffic. */
public final class InstrumentClient {
    private static ClientLevel previousLevel;
    private static float angle, previousAngle, speed, gauge, previousGauge;
    private static float vaneBearing, previousVaneBearing;
    private static boolean vaneInitialized;
    private static long tickNanos;
    private static int ticks;
    private InstrumentClient() {}

    public static float strength(Entity owner) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !ClientWindState.hasServerState() || ClientWindState.dimensionWindDisabled()
                || owner == null || owner.level() != mc.level || owner.isInWater() || owner.isInLava()) return 0;
        if (owner == mc.player) return InstrumentMath.nonnegative(ClientWindState.localStrength());
        return InstrumentMath.nonnegative(ClientWindState.strengthAt(owner.getX(), owner.getY(), owner.getZ())
                * WindShelter.exposureAt(owner.blockPosition().above()));
    }
    /** Immutable snapshot shared by both legacy and modern item renderers. */
    public record Visual(int kind, float rotor, float vane, float needle, int colors) {
        public Visual(int kind,float rotor,float vane,float needle){this(kind,rotor,vane,needle,-1);}
    }
    public static Visual still(ItemStack stack,int kind){return new Visual(kind,0,0,InstrumentMath.needle(0),com.macatmovie.livingwind.item.InstrumentColorData.read(stack));}
    public static Visual visual(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        int kind = stack.is(ModItems.PINWHEEL.get()) ? 0 : stack.is(ModItems.WIND_COMPASS.get()) ? 1 : 2;
        Player player=mc.player;
        if (mc.level == null || mc.level != previousLevel || player == null || !ClientWindState.hasServerState()
                || (player.getMainHandItem().getItem()!=stack.getItem() && player.getOffhandItem().getItem()!=stack.getItem()))
            return still(stack,kind);
        float fraction=mc.isPaused()?1f:Math.max(0f,Math.min(1f,(System.nanoTime()-tickNanos)/50_000_000f));
        float rotor=InstrumentMath.wrap(previousAngle+InstrumentMath.shortest(previousAngle,angle)*fraction);
        float bearing=InstrumentMath.wrap(previousVaneBearing+InstrumentMath.shortest(previousVaneBearing,vaneBearing)*fraction);
        float vane=InstrumentMath.wrap(270f-bearing+player.getYRot()+(com.macatmovie.livingwind.config.ClientWindConfig.WIND_POINTER_POINTS_DOWNWIND.get()?180:0));
        float needle=InstrumentMath.needle(previousGauge+(gauge-previousGauge)*fraction);
        return new Visual(kind,kind==2?-rotor:kind==0?InstrumentMath.wrap(rotor*3f):rotor,vane,needle,com.macatmovie.livingwind.item.InstrumentColorData.read(stack));
    }
    // Retained for the existing numeric property registration (old resource packs).
    public static float modelFrame(ItemStack stack, ClientLevel level, Entity owner) {
        Minecraft mc = Minecraft.getInstance();
        // Model lookups can precede the next client tick (e.g. after changing worlds).
        // Never reuse a previous world's held phase or wind data for a foreign context.
        if (mc.level == null || mc.level != previousLevel || !ClientWindState.hasServerState()
                || (level != null && level != mc.level) || (owner != null && owner.level() != mc.level)) {
            return stack.is(ModItems.WIND_COMPASS.get()) ? 32 : 0;
        }
        if (owner == null) owner = mc.player;
        if (stack.is(ModItems.PINWHEEL.get())) return owner == mc.player && mc.player != null ? InstrumentMath.frame(angle,16) : 0;
        float strength = strength(owner);
        if (stack.is(ModItems.WIND_COMPASS.get())) return InstrumentMath.direction(strength, ClientWindState.directionDegrees(), owner == null ? 0 : owner.getYRot());
        if (stack.is(ModItems.ANEMOMETER.get())) return InstrumentMath.gauge(strength);
        return 0;
    }
    private static boolean instrument(ItemStack stack) {
        return stack.is(ModItems.WIND_COMPASS.get()) || stack.is(ModItems.ANEMOMETER.get()) || stack.is(ModItems.PINWHEEL.get());
    }
    public static void tick(boolean screenOpen, Consumer<Component> showMessage) {
        HeldWeatherMotion.tick();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != previousLevel) { previousLevel=mc.level; vaneInitialized=false; angle=0; previousAngle=0; speed=0; gauge=0; previousGauge=0; ticks=0; tickNanos=System.nanoTime(); }
        Player player=mc.player;
        if (mc.level==null || player==null || !ClientWindState.hasServerState()) {
            angle=0; previousAngle=0; speed=0; gauge=0; previousGauge=0; ticks=0; tickNanos=System.nanoTime(); return;
        }
        if (mc.isPaused()) return;
        previousVaneBearing=vaneBearing;
        if (!vaneInitialized) {vaneBearing=previousVaneBearing=ClientWindState.directionDegrees();vaneInitialized=true;}
        else if (strength(player)>.025f) vaneBearing=InstrumentMath.wrap(vaneBearing+InstrumentMath.shortest(vaneBearing,ClientWindState.directionDegrees())*.30f);
        ItemStack stack = player.getMainHandItem();
        if (!instrument(stack)) stack=player.getOffhandItem();
        // A single local phase drives both held rotors; no per-stack cache.
        if (!instrument(stack)) { speed=0; previousAngle=angle; gauge=0; previousGauge=0; ticks=0; tickNanos=System.nanoTime(); return; }
        float strength=strength(player);
        previousAngle=angle; previousGauge=gauge; tickNanos=System.nanoTime();
        speed=InstrumentMath.approachSpeed(speed,InstrumentMath.speed(strength),1f);
        angle=InstrumentMath.wrap(angle+speed);
        gauge += (Math.min(1f,strength/2.5f)-gauge)*.25f;
        if (++ticks % 10 != 1 || screenOpen || !ClientWindState.hasServerState()) return;
        if (stack.is(ModItems.PINWHEEL.get())) stack=player.getOffhandItem();
        if (stack.is(ModItems.WIND_COMPASS.get())) {
            if (com.macatmovie.livingwind.client.compat.ImmersiveOverlaysWind.covers(1)) return;
            Component message = strength <= .025f ? Component.translatable("instrument.livingwind.calm") : Component.translatable("instrument.livingwind.direction", Component.translatable("instrument.livingwind.bearing."+InstrumentMath.cardinal(ClientWindState.directionDegrees()).toLowerCase(Locale.ROOT)));
            showMessage.accept(message);
        } else if (stack.is(ModItems.ANEMOMETER.get())) {
            if (com.macatmovie.livingwind.client.compat.ImmersiveOverlaysWind.covers(2)) return;
            showMessage.accept(Component.translatable("instrument.livingwind.strength", String.format(Locale.ROOT,"%.2f",strength)));
        }
    }
}
