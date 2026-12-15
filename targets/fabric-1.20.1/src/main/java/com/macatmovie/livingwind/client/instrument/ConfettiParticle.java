package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.balloon.ConfettiBurst;
import com.macatmovie.livingwind.balloon.PaperPalette;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The standard Particle.move hook provides local wind, water and shelter filtering once. */
public final class ConfettiParticle extends TextureSheetParticle {
    private final float spin, phase, tumble;
    private final int brakeTick;
    private final float windResponse;
    public float windResponse() { return windResponse; }
    private final Vector3f across = new Vector3f(), along = new Vector3f();

    private ConfettiParticle(ClientLevel level, Vec3 at, Vec3 direction, Vec3 side, Vec3 lift, int color, TextureAtlasSprite paper) {
        super(level, at.x, at.y, at.z);
        setSprite(paper);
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
        quadSize = .032F + random.nextFloat() * .019F;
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
            // Rest in world space. No further movement or exposure lookups.
            float c = Mth.cos(roll), s = Mth.sin(roll);
            along.set(c, 0, s).mul(quadSize);
            across.set(-s, 0, c).mul(quadSize * .46F);
        }
    }

    // Tumble around the long axis. Reuse the same two vectors across frames.
    @Override public void render(VertexConsumer out, net.minecraft.client.Camera camera, float partial) {
        var eye = camera.getPosition();
        float px = (float)(Mth.lerp(partial, xo, x) - eye.x);
        float py = (float)(Mth.lerp(partial, yo, y) - eye.y);
        float pz = (float)(Mth.lerp(partial, zo, z) - eye.z);
        float time = age + partial;
        if (onGround) {
            py += .003F;
        } else {
            float angle = Mth.lerp(partial, oRoll, roll);
            float flip = phase + tumble * time;
            float c = Mth.cos(angle), s = Mth.sin(angle), face = Mth.cos(flip);
            along.set(-s, c, 0).mul(quadSize).rotate(camera.rotation());
            across.set(c * face, s * face, Mth.sin(flip))
                    .mul(quadSize*.46F).rotate(camera.rotation());
        }
        // The default winding has normal across x along. Reverse the winding
        // when that normal points away from the eye, including off-axis views.
        // Grounded pieces already face up. Submit only one quad in either case.
        int side = 1;
        if (!onGround) {
            float nx = across.y * along.z - across.z * along.y;
            float ny = across.z * along.x - across.x * along.z;
            float nz = across.x * along.y - across.y * along.x;
            if (nx * px + ny * py + nz * pz > 0) side = -1;
        }
        float fade = Mth.clamp((lifetime-time)/(onGround ? 10F : 6F), 0F, 1F);
        int light = getLightColor(partial);
        corner(out, px, py, pz, side, -1, light, fade);
        corner(out, px, py, pz, side, 1, light, fade);
        corner(out, px, py, pz, -side, 1, light, fade);
        corner(out, px, py, pz, -side, -1, light, fade);
    }

    private void corner(VertexConsumer out, float px, float py, float pz, int u, int v, int light, float fade) {
        out.vertex(px + fade*(u*across.x + v*along.x), py + fade*(u*across.y + v*along.y), pz + fade*(u*across.z + v*along.z))
                .uv(u > 0 ? getU0() : getU1(), v > 0 ? getV0() : getV1())
                .color(rCol, gCol, bCol, alpha).uv2(light).endVertex();
    }

    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.TERRAIN_SHEET; }

    public static void emit(ConfettiBurst burst) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(burst.point()) > 40 * 40) return;
        var setting = mc.options.particles().get();
        if (setting == ParticleStatus.MINIMAL) return;
        var paper = mc.getBlockRenderer().getBlockModel(Blocks.WHITE_CONCRETE.defaultBlockState()).getParticleIcon();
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
            int start = mc.level.random.nextInt(portions);
            int offset = 0;
            for (int i = 0; i < portions; i++) {
                int width = PaperPalette.width(colors, offset);
                int number = total / portions + ((i + start) % portions < total % portions ? 1 : 0);
                int shift = mc.level.random.nextInt(width);
                for (int n = 0; n < number; n++) {
                    int rgb = colors[offset + (shift + n * width / number) % width];
                    mc.particleEngine.add(new ConfettiParticle(mc.level, center, direction, side, lift, rgb, paper));
                }
                offset += width;
            }
        }
    }
}
