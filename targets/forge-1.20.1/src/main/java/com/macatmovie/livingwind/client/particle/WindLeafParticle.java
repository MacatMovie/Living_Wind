package com.macatmovie.livingwind.client.particle;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.client.ParticleShelterContinuity;
import com.macatmovie.livingwind.client.ParticleWaterProtection;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import com.macatmovie.livingwind.LivingWind;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A native Minecraft sheet particle, with continuously steered drifting and a 3-axis tumble. */
public final class WindLeafParticle extends TextureSheetParticle {
    // Needle clusters have less wind-catching surface than a broad leaf. Keep all
    // ordinary broadleaf and grass fragment motion unmodified.
    // Needles keep a smaller wind-catching surface than broad leaves, but still need
    // enough downwind travel to read clearly during strong gusts. They now use 40% of
    // broadleaf drift, faster descent, reduced meander, and quicker but tighter tumbling.
    private static final double NEEDLE_WIND_DRIFT = 0.40;
    private static final double NEEDLE_LIFT = 0.14;
    private static final double NEEDLE_FALL_ACCELERATION = -0.0200;
    private static final double NEEDLE_EDDY = 0.12;
    private static final double NEEDLE_GROUND_HOP = 0.30;

    private final boolean grassFragment;
    private final boolean coniferNeedles;
    private static final ResourceLocation PIXEL = LivingWind.id("ambient_pixel");
    private static final ResourceLocation[][] SMALL = variants("_6");
    private static final ResourceLocation[][] MEDIUM = variants("_8");

    private static ResourceLocation[][] variants(String suffix) {
        String[] names = {"leaf", "needle", "grass", "petal"};
        ResourceLocation[][] rows = new ResourceLocation[4][];
        int[] counts = {4, 5, 4, 2};
        for (int i=0; i<rows.length; i++) {
            rows[i] = new ResourceLocation[counts[i]];
            for (int k=0; k<counts[i]; k++)
                rows[i][k] = LivingWind.id("wind_" + names[i] + "_" + (k+1) + suffix);
        }
        return rows;
    }
    private final boolean petalFragment;
    private final float phase;
    private final float phase2;
    private final float wobble;
    private final float windAffinity;
    private final float spinX;
    private final float spinY;
    private final float spinZ;
    private float pitchAngle;
    private float prevPitchAngle;
    private float yawAngle;
    private float prevYawAngle;
    private float rollAngle;
    private float prevRollAngle;
    private int groundTicks;

    /** Reused per render thread: eliminates per-leaf/per-frame corner allocations. */
    private static final ThreadLocal<RenderScratch> RENDER_SCRATCH =
        ThreadLocal.withInitial(RenderScratch::new);

    private static final class RenderScratch {
        final Quaternionf rotation = new Quaternionf();
        final Vector3f[] corners = {
            new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()
        };
    }

    // Primitive-only per-particle continuity: native particles bypass the generic
    // wind hook, so they need its confirmed-shelter grace rule themselves.
    private int lastShelteredTick = -1;
    private int lastShelteredX, lastShelteredY, lastShelteredZ;
    private float visualExposure = Float.NaN;
    private int visualExposureTick = -1;

    private float nativeExposure() {
        int now = WindShelter.shelterTick();
        int bx = Mth.floor(this.x), by = Mth.floor(this.y), bz = Mth.floor(this.z);
        float measured = WindShelter.trackedParticleExposureAt(this.x, this.y, this.z);
        if (measured >= 0.0f && measured < 0.20f) {
            lastShelteredTick = now;
            lastShelteredX = bx; lastShelteredY = by; lastShelteredZ = bz;
        }
        // Missing position data must not create a player-centered windless boundary.
        // The emitter already validates shelter before spawning; during flight, use
        // the same short indoor grace and outdoor fallback as ordinary particles.
        float target = ParticleShelterContinuity.resolve(measured, now, lastShelteredTick,
            bx, by, bz, lastShelteredX, lastShelteredY, lastShelteredZ);
        if (visualExposureTick != now) {
            visualExposure = ParticleShelterContinuity.easeVisualExposure(visualExposure, target);
            visualExposureTick = now;
        }
        return visualExposure;
    }

    private WindLeafParticle(ClientLevel level, double x, double y, double z,
                             double red, double green, double blue, SpriteSet spriteSet,
                             boolean grassFragment, boolean coniferNeedles, boolean petalFragment) {
        super(level, x, y, z);
        this.grassFragment = grassFragment;
        this.coniferNeedles = coniferNeedles;
        this.petalFragment = petalFragment;
        boolean pixel = petalFragment && ClientWindConfig.PIXEL_PETALS.get();
        var resolution = ClientWindConfig.FOLIAGE_RESOLUTION.get();
        if (!pixel && resolution == ClientWindConfig.FoliageResolution.ORIGINAL_16X16) {
            this.pickSprite(spriteSet);
        } else {
            // Resolve once on spawn from the current atlas so resource reloads stay safe.
            var atlas = (TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
            var variants = resolution == ClientWindConfig.FoliageResolution.VANILLA_6X6 ? SMALL : MEDIUM;
            var row = variants[petalFragment ? 3 : grassFragment ? 2 : coniferNeedles ? 1 : 0];
            this.setSprite(atlas.getSprite(pixel ? PIXEL : row[random.nextInt(row.length)]));
        }
        this.quadSize = pixel ? 0.026f + random.nextFloat() * 0.010f : grassFragment ? 0.065f + random.nextFloat() * 0.045f : petalFragment ? 0.088f + random.nextFloat() * 0.045f : 0.105f + random.nextFloat() * 0.055f;
        this.quadSize *= petalFragment ? .7f * ClientWindConfig.PETAL_SIZE.get().floatValue()
            : grassFragment ? ClientWindConfig.GRASS_SIZE.get().floatValue()
            : ClientWindConfig.LEAF_SIZE.get().floatValue();
        this.lifetime = grassFragment ? 65 + random.nextInt(85) : petalFragment ? 78 + random.nextInt(78) : 95 + random.nextInt(100);
        this.hasPhysics = true;
        this.gravity = 0.0f; // Custom gravity varies while floating and after landing.
        this.friction = 0.98f;
        this.setColor(Mth.clamp((float)red,0,1), Mth.clamp((float)green,0,1), Mth.clamp((float)blue,0,1));
        this.alpha = 0.0f;
        this.phase = random.nextFloat() * Mth.TWO_PI;
        this.phase2 = random.nextFloat() * Mth.TWO_PI;
        this.wobble = 0.7f + random.nextFloat() * 0.65f;
        this.windAffinity = 0.72f + random.nextFloat() * 0.60f;
        this.spinX = (random.nextBoolean() ? 1 : -1) * (0.046f + random.nextFloat() * 0.065f);
        this.spinY = (random.nextBoolean() ? 1 : -1) * (0.032f + random.nextFloat() * 0.06f);
        this.spinZ = (random.nextBoolean() ? 1 : -1) * (0.05f + random.nextFloat() * 0.09f);
        this.pitchAngle = random.nextFloat() * Mth.TWO_PI;
        this.yawAngle = random.nextFloat() * Mth.TWO_PI;
        this.rollAngle = random.nextFloat() * Mth.TWO_PI;
        float exposure = nativeExposure();
        float w = ParticleWaterProtection.isSubmerged(this.x, this.y, this.z)
            ? 0.0f : ClientWindState.altitudeStrength() * exposure;
        // Dedicated foliage fragments travel 30% farther with the wind; grass fragments keep their old feel.
        // Apply the boost here as well as to the steering target so newly emitted leaves do not start slower.
        double foliageWindBoost = ((grassFragment ? 1.0 : petalFragment ? 1.16 : 1.30))
            * (coniferNeedles ? NEEDLE_WIND_DRIFT : 1.0);
        double initialDriftBoost = WindMath.visualDriftBoost(w) * foliageWindBoost;
        this.xd = w > 0.0f ? ClientWindState.altitudeWindX() * exposure * (0.085 + w * 0.025) * initialDriftBoost : 0.0;
        this.zd = w > 0.0f ? ClientWindState.altitudeWindZ() * exposure * (0.085 + w * 0.025) * initialDriftBoost : 0.0;
        this.yd = (random.nextDouble() - 0.5) * 0.025;
    }

    @Override public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) { this.remove(); return; }

        this.prevPitchAngle = pitchAngle;
        this.prevYawAngle = yawAngle;
        this.prevRollAngle = rollAngle;
        boolean underwater = ParticleWaterProtection.isSubmerged(this.x, this.y, this.z);
        float observedWind = underwater ? 0.0f
            : Mth.clamp(ClientWindState.altitudeStrength() * nativeExposure(), 0f, 2.5f);
        float wind = Math.min(observedWind, 1.8f);
        float turbulence = underwater || wind <= 0.001f ? 0.0f : ClientWindState.turbulence();
        // This runtime multiplier also applies to existing player configs saved with windResponse=1.0.
        double power = ClientWindConfig.LEAF_PARTICLE_WIND_RESPONSE.get() * windAffinity
            * (grassFragment ? 1.0 : petalFragment ? 1.16 : 1.30) * (coniferNeedles ? NEEDLE_WIND_DRIFT : 1.0);
        // Stronger high-end drift without changing the server weather or gust distributions.
        // 2.0 wind -> 1.60x motion; calm wind stays almost unchanged.
        double highWindBoost = WindMath.visualDriftBoost(observedWind);
        // The nonzero .052 baseline is only for moving air. At zero local wind
        // (indoors, caves, underwater), the steering target must be exactly zero.
        double targetSpeed = wind <= 0.001f ? 0.0 : (0.052 + 0.11 * wind) * power * highWindBoost;
        double angle = Math.toRadians(ClientWindState.directionDegrees());
        double dx = -Math.sin(angle), dz = Math.cos(angle);
        double perpendicularX = -dz, perpendicularZ = dx;
        double meander = Math.sin(age * (coniferNeedles ? 0.12 : 0.075) + phase) * 0.13
            + Math.sin(age * (coniferNeedles ? 0.055 : 0.031) + phase2) * 0.065;
        meander *= wobble * (0.45 + turbulence * 0.60) * (coniferNeedles ? 0.45 : 1.0);
        double speedPulse = 0.93 + 0.12 * Math.sin(age * 0.05 + phase2);
        double tx = (dx + perpendicularX * meander) * targetSpeed * speedPulse;
        double tz = (dz + perpendicularZ * meander) * targetSpeed * speedPulse;
        this.xd += (tx - xd) * (0.045 + wind * 0.026);
        this.zd += (tz - zd) * (0.045 + wind * 0.026);
        // Airborne leaves must retain a little horizontal inertia when entering
        // sheltered air, instead of appearing to hit an invisible wall. This
        // adds no indoor wind force; the target velocity is still zero. Keep
        // underwater damping untouched.
        if (underwater) { this.xd *= 0.65; this.zd *= 0.65; }
        else if (wind <= 0.001f) { this.xd *= 0.88; this.zd *= 0.88; }

        // Gravity plus drifting lift: calm leaves settle, gusts briefly suspend and loft them.
        double eddy = Math.sin(age * 0.088 + phase) * 0.008 + Math.sin(age * 0.037 + phase2) * 0.006;
        if (coniferNeedles) eddy *= NEEDLE_EDDY;
        double lift = underwater ? 0.0 : Math.max(0, wind - 0.37) * 0.012 * (0.5 + turbulence);
        if (coniferNeedles) lift *= NEEDLE_LIFT;
        double falling = grassFragment ? -0.0100
            : coniferNeedles ? NEEDLE_FALL_ACCELERATION : -0.0071;
        this.yd += (falling + lift + eddy - yd * 0.018) * 0.10;
        this.yd = Mth.clamp(this.yd, -0.125, 0.10);
        this.move(this.xd, this.yd, this.zd);

        if (this.onGround) {
            groundTicks++;
            this.xd *= 0.71;
            this.zd *= 0.71;
            if (wind > 0.24f && random.nextFloat() < (0.025f + wind * 0.045f)
                    * (coniferNeedles ? NEEDLE_GROUND_HOP : 1.0)) {
                this.yd = (0.027 + random.nextDouble() * 0.045 + wind * 0.014)
                    * (coniferNeedles ? NEEDLE_GROUND_HOP : 1.0);
                this.xd += dx * 0.025 * wind * (coniferNeedles ? NEEDLE_WIND_DRIFT : 1.0);
                this.zd += dz * 0.025 * wind * (coniferNeedles ? NEEDLE_WIND_DRIFT : 1.0);
                groundTicks = 0;
            }
            if (groundTicks > 28 + random.nextInt(15)) this.remove();
        } else groundTicks = 0;

        // Three independently changing axes give a turning, tumbling silhouette rather than a
        // perfectly camera-facing speck. Needles now tumble faster, but with a tighter sway so
        // they feel heavier and less floaty than broad leaves.
        float motionSpin = ((coniferNeedles ? 0.94f : 0.68f)
            + wind * 0.58f * (coniferNeedles ? 0.40f : 1.0f))
            * (float)(0.7 + 0.3 * turbulence);
        pitchAngle += spinX * motionSpin + (float)Math.sin(age * (coniferNeedles ? 0.12 : 0.06) + phase)
            * (coniferNeedles ? 0.009f : 0.017f);
        yawAngle += spinY * motionSpin;
        rollAngle += spinZ * motionSpin;

        float fadeIn = Mth.clamp(age / 7f, 0, 1);
        float fadeOut = Mth.clamp((lifetime - age) / 18f, 0, 1);
        this.alpha = 0.93f * Math.min(fadeIn, fadeOut);
    }

    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

    @Override public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        Vec3 cam = camera.getPosition();
        float px = (float)(Mth.lerp(partialTick, this.xo, this.x) - cam.x);
        float py = (float)(Mth.lerp(partialTick, this.yo, this.y) - cam.y);
        float pz = (float)(Mth.lerp(partialTick, this.zo, this.z) - cam.z);
        RenderScratch scratch = RENDER_SCRATCH.get();
        Quaternionf rotation = scratch.rotation.set(camera.rotation());
        rotation.rotateY(Mth.lerp(partialTick, prevYawAngle, yawAngle));
        rotation.rotateX(Mth.lerp(partialTick, prevPitchAngle, pitchAngle));
        rotation.rotateZ(Mth.lerp(partialTick, prevRollAngle, rollAngle));
        float size = this.getQuadSize(partialTick);
        float u0 = this.getU0(), u1 = this.getU1(), v0 = this.getV0(), v1 = this.getV1();
        int light = this.getLightColor(partialTick);
        Vector3f[] corners = scratch.corners;
        corners[0].set(-1, -1, 0);
        corners[1].set(-1,  1, 0);
        corners[2].set( 1,  1, 0);
        corners[3].set( 1, -1, 0);
        for (Vector3f c : corners) { rotation.transform(c); c.mul(size).add(px, py, pz); }
        // Both windward and leeward faces remain visible as the leaf flips in 3D.
        vertex(buffer, corners[0], u1, v1, light);
        vertex(buffer, corners[1], u1, v0, light);
        vertex(buffer, corners[2], u0, v0, light);
        vertex(buffer, corners[3], u0, v1, light);
        vertex(buffer, corners[3], u0, v1, light);
        vertex(buffer, corners[2], u0, v0, light);
        vertex(buffer, corners[1], u1, v0, light);
        vertex(buffer, corners[0], u1, v1, light);
    }

    private void vertex(VertexConsumer buffer, Vector3f p, float u, float v, int light) {
        buffer.vertex(p.x(), p.y(), p.z()).uv(u, v).color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
    }

    /** Native grass-blade sprites share wind steering/tumbling but use shorter lifetimes. */
    public static final class GrassProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public GrassProvider(SpriteSet sprites) { this.sprites = sprites; }
        @Override public Particle createParticle(SimpleParticleType type, ClientLevel level,
                double x, double y, double z, double xs, double ys, double zs) {
            return new WindLeafParticle(level, x, y, z, xs, ys, zs, sprites, true, false, false);
        }
    }

    /** Same sprite rendering as broadleaf particles, but heavier-feeling needle motion. */
    public static final class NeedlesProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public NeedlesProvider(SpriteSet sprites) { this.sprites = sprites; }
        @Override public Particle createParticle(SimpleParticleType type, ClientLevel level,
                double x, double y, double z, double xs, double ys, double zs) {
            return new WindLeafParticle(level, x, y, z, xs, ys, zs, sprites, false, true, false);
        }
    }

    /** Flower petals share the broadleaf renderer but drift a little less and stay slightly smaller. */
    public static final class PetalProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public PetalProvider(SpriteSet sprites) { this.sprites = sprites; }
        @Override public Particle createParticle(SimpleParticleType type, ClientLevel level,
                double x, double y, double z, double xs, double ys, double zs) {
            return new WindLeafParticle(level, x, y, z, xs, ys, zs, sprites, false, false, true);
        }
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public Provider(SpriteSet sprites) { this.sprites = sprites; }
        @Override public Particle createParticle(SimpleParticleType type, ClientLevel level,
                double x, double y, double z, double xs, double ys, double zs) {
            return new WindLeafParticle(level, x, y, z, xs, ys, zs, sprites, false, false, false);
        }
    }
}
