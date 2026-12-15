package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.balloon.ConfettiBurst;
import com.macatmovie.livingwind.balloon.PaperPalette;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The standard Particle.move hook provides local wind, water and shelter filtering once. */
public final class ConfettiParticle extends SingleQuadParticle {
    private final float spin, phase, tumble;
    private final int brakeTick;
    private final float windResponse;
    public float windResponse() { return windResponse; }
    private final Vector3f along = new Vector3f();

    private ConfettiParticle(ClientLevel level, Vec3 at, Vec3 direction, Vec3 side, Vec3 lift, int color, TextureAtlasSprite paper) {
        super(level, at.x, at.y, at.z, paper);
        setSize(.035F, .035F);
        setColor((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
        gravity = .108F;
        friction = .63F;
        lifetime = 66 + random.nextInt(37);
        windResponse = .6F + .4F * random.nextFloat();
        tumble = (.105F + random.nextFloat() * 1.26F) * (random.nextBoolean() ? 1 : -1);
        spin = (.012F + random.nextFloat() * .16F) * (random.nextBoolean() ? 1 : -1);
        phase = random.nextFloat() * 6.283185F;
        roll = oRoll = phase;
        quadSize = paperRadius = .016F + random.nextFloat() * .0095F;
        if (direction.lengthSqr() < .0001) {
            brakeTick = 0;
            // Balloon pops still scatter out from the point of rupture.
            setParticleSpeed(random.nextGaussian() * .174, .16 + random.nextGaussian() * .083,
                    random.nextGaussian() * .174);
        } else {
            // Sample a disk normal to the launch axis, including straight up/down.
            // Vary depth independently so the paper spreads along the whole plume.
            double radius = .225 * Math.sqrt(random.nextDouble());
            double azimuth = random.nextDouble() * Math.PI * 2;
            brakeTick = 4 + random.nextInt(13);
            double axial = (.37 + .40 * random.nextDouble()) / Math.sqrt(1 + radius * radius);
            double u = radius * axial * Math.cos(azimuth);
            double v = radius * axial * Math.sin(azimuth);
            setParticleSpeed(direction.x * axial + side.x * u + lift.x * v,
                    direction.y * axial + side.y * u + lift.y * v,
                    direction.z * axial + side.z * u + lift.z * v);
            friction = .91F;
        }
    }

    @Override public void tick() {
        oRoll = roll;
        if (onGround) {
            if (++age >= lifetime) remove();
            xo = x; yo = y; zo = z;
            return;
        }
        roll += spin;
        if (brakeTick != 0 && age == brakeTick) friction = .64F;
        if (age == brakeTick + 5) friction = .855F;
        if (age >= brakeTick + 5) {
            float flutter = .0024F * Mth.sin(phase + age * .43F);
            xd += flutter * Mth.cos(phase);
            zd += flutter * Mth.sin(phase);
        }
        super.tick();
        if (onGround && isAlive()) {
            lifetime = age + 52 + random.nextInt(21);


        }
    }

    @Override protected SingleQuadParticle.Layer getLayer() { return SingleQuadParticle.Layer.TRANSLUCENT; }
    private static boolean reportedBurst, reportedRender;
    private final float paperRadius;
    private final org.joml.Quaternionf orientation=new org.joml.Quaternionf();
    @Override public void extract(QuadParticleRenderState state, net.minecraft.client.Camera camera,float partial) {
        float a=Mth.lerp(partial,oRoll,roll);
        if(onGround) orientation.rotationY(a).rotateX(-1.5707963f);
        else {
            float flip=phase+tumble*(age+partial);
            orientation.set(camera.rotation()).rotateZ(a).rotateY(flip);
            if(Mth.cos(flip)<0) orientation.rotateY(3.1415927f);
        }
        Vec3 eye=camera.position();
        float px=(float)(Mth.lerp(partial,xo,x)-eye.x);
        float py=(float)(Mth.lerp(partial,yo,y)-eye.y)+(onGround?.003f:0f);
        float pz=(float)(Mth.lerp(partial,zo,z)-eye.z);
        if (!reportedRender) {
            reportedRender = true;
            org.slf4j.LoggerFactory.getLogger("Living Wind").info("[LW-Confetti] First particle reached rendering");
        }
        // Two adjacent squares keep the paper rectangular. Let Minecraft pack the
        // vertex data, light and tint exactly as it does for other particle sprites.
        quadSize = paperRadius * Math.clamp((lifetime-age-partial)/(onGround?10f:6f),0f,1f);
        along.set(0,quadSize,0).rotate(orientation);
        for (int i = -1; i <= 1; i += 2)
            extractRotatedQuad(state, orientation, px+i*along.x, py+i*along.y, pz+i*along.z, partial);
    }

    public static void emit(ConfettiBurst burst) {
        var mc = Minecraft.getInstance();
        var setting = mc.options.particles().get();
        boolean nearby = mc.level != null && mc.gameRenderer.getMainCamera().position().distanceToSqr(burst.point()) <= 40 * 40;
        if (!reportedBurst) {
            reportedBurst = true;
            org.slf4j.LoggerFactory.getLogger("Living Wind").info(
                    "[LW-Confetti] First client burst, particles={}, within range={}", setting, nearby);
        }
        if (!nearby || setting == ParticleStatus.MINIMAL) return;
        var paper = mc.getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.PARTICLES)
                .getSprite(com.macatmovie.livingwind.LivingWind.id("ambient_pixel"));
        Vec3 direction = burst.direction();
        Vec3 side = Math.abs(direction.y) > .95
                    ? new Vec3(0, direction.z, -direction.y).normalize()
                    : new Vec3(direction.z, 0, -direction.x).normalize();
        Vec3 lift = direction.cross(side);
        int groups = burst.slots().length;
        var entity = burst.entity() < 0 ? null : mc.level.getEntity(burst.entity());
        for (int k = 0; k < groups; k++) {
            var center = entity == null ? burst.point()
                    : BalloonRenderer.confettiCenter(entity, burst.slots()[k], burst.point());
            int[] colors = burst.colors()[k];
            int portions = PaperPalette.portions(colors);
            int total = burst.slots()[k] < 0 ? 72 : Math.min(16 + 4 * portions, 96 / groups);
            if (setting == ParticleStatus.DECREASED) total = Math.max(portions, total / 2);
            int start = mc.level.getRandom().nextInt(portions);
            int offset = 0;
            for (int i = 0; i < portions; i++) {
                int width = PaperPalette.width(colors, offset);
                int number = total / portions + ((i + start) % portions < total % portions ? 1 : 0);
                int shift = mc.level.getRandom().nextInt(width);
                for (int n = 0; n < number; n++) {
                    int rgb = colors[offset + (shift + n * width / number) % width];
                    mc.particleEngine.add(new ConfettiParticle(mc.level, center, direction, side, lift, rgb, paper));
                }
                offset += width;
            }
        }
    }
}
