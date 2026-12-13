package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.LivingWind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.phys.Vec3;

/** Small, short-lived pieces cut only from the balloon side panel (UV 0,8 to 7,16). */
final class BalloonScrap extends SingleQuadParticle {
    private final float u0, u1, v0, v1;

    private BalloonScrap(ClientLevel level, Vec3 center, int packed, TextureAtlasSprite texture, Vec3 direction) {
        super(level, center.x, center.y, center.z, texture);
        int x = random.nextInt(6), y = 8 + random.nextInt(7);
        u0 = texture.getU((x + .1f) / 16);
        u1 = texture.getU((x + 1.9f) / 16);
        v0 = texture.getV((y + .1f) / 16);
        v1 = texture.getV((y + 1.9f) / 16);
        setColor(((packed >>> 16) & 255) / 255f, ((packed >>> 8) & 255) / 255f, (packed & 255) / 255f);
        quadSize = .024f + random.nextFloat() * .016f;
        lifetime = 6 + random.nextInt(5);
        gravity = .14f;
        friction = .83f;
        roll = oRoll = random.nextFloat() * 6.283185f;
        double speed = .12 + random.nextDouble() * .05;
        setParticleSpeed(direction.x * speed, direction.y * speed, direction.z * speed);
    }

    private static Vec3 radial(double angle, double vertical) {
        double horizontal = Math.sqrt(1 - vertical * vertical);
        return new Vec3(Math.cos(angle) * horizontal, vertical, Math.sin(angle) * horizontal);
    }

    static void emit(Minecraft mc, Vec3 center, int packed, boolean small) {
        var level = mc.level;
        if (level == null || mc.gameRenderer.getMainCamera().position().distanceToSqr(center) > 32 * 32) return;
        ParticleStatus setting = mc.options.particles().get();
        if (setting == ParticleStatus.MINIMAL) return;
        boolean reduced = small || setting == ParticleStatus.DECREASED;
        // A rotated tetrahedron gives each burst two upward and two downward
        // puffs. With fewer particles use an opposing pair instead.
        double phase = level.getRandom().nextDouble() * Math.PI * 2;
        double sign = level.getRandom().nextBoolean() ? 1 : -1;
        for (int i = 0; i < (reduced ? 2 : 4); i++) {
            double angle = phase + i * (reduced ? Math.PI : Math.PI / 2);
            double vertical = ((i & 1) == 0 ? sign : -sign) / Math.sqrt(3);
            Vec3 dir = radial(angle, vertical);
            Vec3 start = center.add(dir.scale(.075));
            var puff = mc.particleEngine.createParticle(ParticleTypes.POOF,
                    start.x, start.y, start.z, 0, 0, 0);
            if (puff != null) {
                puff.scale(.48f);
                if (puff instanceof SingleQuadParticle quad) quad.setColor(1f, 1f, 1f);
                // Vanilla chooses animation frames from age relative to lifetime.
                puff.setLifetime(Math.max(1, (puff.getLifetime() + 1) / 2));
                double speed = .078 + level.getRandom().nextDouble() * .026;
                puff.setParticleSpeed(dir.x * speed, dir.y * speed, dir.z * speed);
            }
        }
        var texture = mc.getAtlasManager().getAtlasOrThrow(TextureAtlas.LOCATION_BLOCKS)
                .getSprite(LivingWind.id("block/balloon_bunch"));
        double spin = phase + Math.PI / 4;
        for (int i = 0; i < (reduced ? 1 : 3); i++) {
            double angle = spin + i * (2 * Math.PI / 3);
            double vertical = reduced ? level.getRandom().nextDouble() * 1.6 - .8
                    : (i - 1) * sign * .64 + level.getRandom().nextDouble() * .16 - .08;
            mc.particleEngine.add(new BalloonScrap(level, center, packed, texture, radial(angle, vertical)));
        }
    }

    @Override protected SingleQuadParticle.Layer getLayer() { return SingleQuadParticle.Layer.OPAQUE_TERRAIN; }
    @Override protected float getU0() { return u0; }
    @Override protected float getU1() { return u1; }
    @Override protected float getV0() { return v0; }
    @Override protected float getV1() { return v1; }
}
