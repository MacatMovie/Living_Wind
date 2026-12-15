package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.GameplayShelter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/** Optional Immersive Vehicles 25 adapter. Only the movement step sees the wind offset. */
public final class ImmersiveVehicleWind {
    private static volatile int clientTenths;
    private static volatile boolean failed;
    private static final String TYPE = "minecrafttransportsimulator.entities.instances.EntityVehicleF_Physics";

    // WindSyncPayload reserves bits 10..15 here. Grounded mode starts at bit 16.
    public static int serverTenths() {
        if (!WindConfig.IV_ENABLED.get()) return 0;
        double scale = WindConfig.IV_SCALE.get();
        return scale > 5 ? (int)Math.round(scale)*10 : (int)Math.round(scale*10);
    }
    public static int encodedScale() {
        int n = serverTenths();
        return n <= 50 ? n : 45 + Math.round(n / 10f);
    }
    public static void sync(int flags) {
        int n = (flags >>> 10) & 63;
        clientTenths = n <= 50 ? n : Math.min(150,(n-45)*10);
    }
    private long nextSample;
    private Object samplePosition;
    private double sx, sz;
    private String detail;
    private boolean sampling;
    private String sampleId;
    private void skip(String reason) {
        if (sampling) System.out.println("[LW-IV] " + sampleId + "skipped " + reason);
    }

    private static final class Access {
        final Field definition, motor, aircraft, blimp, trailer, area, parts, prop, rotor;
        final Field wrapper, level, tow, towing, road, gear, motion, position, x, y, z;
        final Method allClear;
        final Class<?> propeller;
        Access(Class<?> vehicle) throws ReflectiveOperationException {
            var loader = vehicle.getClassLoader();
            definition = vehicle.getField("definition");
            motor = Class.forName("minecrafttransportsimulator.jsondefs.JSONVehicle", false, loader).getField("motorized");
            var spec = motor.getType();
            aircraft = spec.getField("isAircraft");
            blimp = spec.getField("isBlimp");
            trailer = spec.getField("isTrailer");
            area = spec.getField("wingArea");
            parts = vehicle.getField("allParts");
            propeller = Class.forName("minecrafttransportsimulator.entities.instances.PartPropeller", false, loader);
            prop = Class.forName("minecrafttransportsimulator.jsondefs.JSONPart", false, loader).getField("propeller");
            rotor = prop.getType().getField("isRotor");
            wrapper = vehicle.getField("world");
            level = Class.forName("mcinterface1211.WrapperWorld", false, loader).getDeclaredField("world");
            if (!level.trySetAccessible()) throw new IllegalAccessException("WrapperWorld.world");
            tow = vehicle.getField("towedByConnection");
            towing = vehicle.getField("towingConnections");
            road = vehicle.getField("lockedOnRoad");
            gear = vehicle.getField("groundDeviceCollective");
            allClear = gear.getType().getMethod("isAnythingOnGround");
            motion = vehicle.getField("motion");
            position = vehicle.getField("position");
            var point = motion.getType();
            x = point.getField("x"); y = point.getField("y"); z = point.getField("z");
            // MTS exposes public members inherited from package-private base classes.
            // Resolve access once alongside the cached field and method lookups.
            for (var member : new java.lang.reflect.AccessibleObject[] {
                    definition, motor, aircraft, blimp, trailer, area, parts, prop, rotor,
                    wrapper, tow, towing, road, gear, motion, position, x, y, z, allClear }) {
                if (!member.trySetAccessible()) throw new IllegalAccessException(member.toString());
            }
            if (x.getType()!=double.class || z.getType()!=double.class)
                throw new NoSuchFieldException("Point3D coordinates");
        }
    }
    private static volatile Access fields;
    private Object lastDefinition;
    private boolean plane, rotorcraft;
    private int count = -1, refresh;
    private Object point;
    private double oldX, oldZ, adjustedX, adjustedZ;

    private static void disable(Throwable error) {
        if (!failed) System.err.println("[Living Wind] Immersive Vehicles wind disabled: " + error);
        failed = true;
    }

    private boolean eligible(Object vehicle, Access a) throws ReflectiveOperationException {
        Object def = a.definition.get(vehicle);
        if (def == null) return false;
        if (def != lastDefinition) {
            Object spec = a.motor.get(def);
            if (spec == null) return false;
            plane = a.aircraft.getBoolean(spec) && !a.blimp.getBoolean(spec)
                    && !a.trailer.getBoolean(spec) && a.area.getDouble(spec) > 0;
            lastDefinition = def;
            count = -1;
        }
        if (!plane || a.road.getBoolean(vehicle) || a.tow.get(vehicle) != null
                || !((Collection<?>)a.towing.get(vehicle)).isEmpty()) { skip("not fixed-wing, on road or towing/towed"); return false; }
        var list = (List<?>)a.parts.get(vehicle);
        if (count != list.size() || --refresh <= 0) {
            count = list.size();
            refresh = 20;
            rotorcraft = false;
            for (int i=0; i<count; i++) {
                Object part = list.get(i);
                if (a.propeller.isInstance(part) && a.rotor.getBoolean(a.prop.get(a.definition.get(part)))) {
                    rotorcraft = true;
                    break;
                }
            }
        }
        if (rotorcraft) { skip("rotorcraft"); return false; }
        Object ground = a.gear.get(vehicle);
        // MTS 24/25 isAnythingOnGround() returns true when all four contact boxes are clear.
        if (ground == null) { skip("no ground data"); return false; }
        if (!Boolean.TRUE.equals(a.allClear.invoke(ground))) { skip("ground contact"); return false; }
        return true;
    }

    public static double factor(double x, double z, double wx, double wz, int tenths) {
        double squared = x*x + z*z;
        if (tenths <= 0 || !Double.isFinite(squared) || squared <= 0.01) return 1;
        double speed = Math.sqrt(squared);
        double along = (x*wx + z*wz) / speed;
        if (!Double.isFinite(along)) return 1;
        double fade = Math.min(1, (speed - 0.1) / 0.3);
        double cap = Math.max(.06, .002 * tenths);
        return 1 + Math.max(-cap, Math.min(cap, along * 0.002 * tenths * fade));
    }

    public void begin(Object vehicle) {
        if (failed || point != null || !TYPE.equals(vehicle.getClass().getName())) return;
        try {
            Access a = fields;
            if (a == null) fields = a = new Access(vehicle.getClass());
            sampling = false;
            if (WindConfig.IV_DEBUG.get()) {
                long now = System.nanoTime();
                if (nextSample == 0 || now - nextSample >= 0) {
                    sampling = true;
                    sampleId = "vehicle=" + Integer.toHexString(System.identityHashCode(vehicle)) + " ";
                    nextSample = now + 2000000000L;
                }
            }
            if (!eligible(vehicle,a)) return;
            Level level = (Level)a.level.get(a.wrapper.get(vehicle));
            if (level == null) return;
            int units = level instanceof ServerLevel ? serverTenths() : clientTenths;
            if (units == 0) { skip("disabled or zero scale"); return; }
            Object motion = a.motion.get(vehicle);
            oldX = a.x.getDouble(motion); oldZ = a.z.getDouble(motion);
            if (oldX*oldX + oldZ*oldZ <= 0.01) { skip("low speed"); return; }
            Object p = a.position.get(vehicle);
            double x = a.x.getDouble(p), y = a.y.getDouble(p), z = a.z.getDouble(p);
            BlockPos pos = BlockPos.containing(x,y,z);
            if (!level.hasChunkAt(pos) || !level.getFluidState(pos).isEmpty()
                    || !GameplayShelter.openSky(level, pos.above())) { skip("sheltered, unloaded or in fluid"); return; }
            double wx, wz;
            if (level instanceof ServerLevel server) {
                var wind = WindApi.getAt(server,pos);
                wx = wind.windX(); wz = wind.windZ();
            } else {
                if (!ClientWindState.hasServerState()) return;
                wx = ClientWindState.windXAt(x,y,z); wz = ClientWindState.windZAt(x,y,z);
            }
            double scale = factor(oldX,oldZ,wx,wz,units);
            if (sampling) {
                sx=x; sz=z; samplePosition=p;
                double speed=Math.hypot(oldX,oldZ);
                detail=sampleId+(level instanceof ServerLevel ? "server" : "client")+" multiplier="+units/10.0
                    +" windXZ="+wx+","+wz+" along="+((oldX*wx+oldZ*wz)/speed)
                    +" input="+speed+" adjusted="+(speed*scale)+" changePct="+((scale-1)*100);
            }
            if (scale == 1) return;
            adjustedX = oldX * scale; adjustedZ = oldZ * scale;
            point = motion;
            a.x.setDouble(point, adjustedX);
            a.z.setDouble(point, adjustedZ);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            end();
            disable(error);
        }
    }

    public void end() {
        if (samplePosition != null) {
            try {
                System.out.println("[LW-IV] "+detail+" movedXZ="+Math.hypot(fields.x.getDouble(samplePosition)-sx,fields.z.getDouble(samplePosition)-sz));
            } catch (ReflectiveOperationException | RuntimeException error) {
                System.err.println("[LW-IV] "+error);
            } finally { samplePosition=null; detail=null; }
        }
        if (point == null) return;
        try {
            // Preserve any component the host changed during collision resolution.
            if (fields.x.getDouble(point) == adjustedX) fields.x.setDouble(point,oldX);
            if (fields.z.getDouble(point) == adjustedZ) fields.z.setDouble(point,oldZ);
        } catch (ReflectiveOperationException | RuntimeException error) {
            disable(error);
        } finally { point = null; }
    }
}
