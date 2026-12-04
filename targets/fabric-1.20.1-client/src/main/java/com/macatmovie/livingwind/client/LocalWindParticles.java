package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.client.access.WindParticleAccess;
import com.macatmovie.livingwind.client.particle.AmbientPixelParticle;
import com.macatmovie.livingwind.client.particle.WindLeafParticle;
import com.macatmovie.livingwind.client.particle.WindStreakParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import java.util.EnumMap;
import java.util.Map;

/** Registry-free adapter. All movement, rendering, tint and emission budgets stay in existing LW classes. */
public final class LocalWindParticles {
    public enum Kind {
        AMBIENT_PIXEL("ambient_pixel", "ambient_pixel"),
        WIND_STREAK("wind_streak", "wind_streak"),
        WIND_LEAF("wind_leaf", "wind_leaf_1", "wind_leaf_2", "wind_leaf_3", "wind_leaf_4"),
        WIND_NEEDLES("wind_needles", "wind_needle_1", "wind_needle_2", "wind_needle_3", "wind_needle_4", "wind_needle_5"),
        WIND_GRASS("wind_grass", "wind_grass_1", "wind_grass_2", "wind_grass_3", "wind_grass_4"),
        WIND_PETAL("wind_petal", "wind_petal_1", "wind_petal_2");
        private final ResourceLocation id;
        private final ResourceLocation[] sprites;
        Kind(String path, String... names) {
            this.id = LivingWind.id(path);
            sprites = java.util.Arrays.stream(names).map(LivingWind::id).toArray(ResourceLocation[]::new);
        }
        public ResourceLocation id() { return id; }
    }
    private static final Map<Kind, ParticleProvider<SimpleParticleType>> PROVIDERS = new EnumMap<>(Kind.class);
    private static volatile boolean dirty = true;
    private LocalWindParticles() {}
    public static void invalidate() { dirty = true; }
    public static boolean isNative(ResourceLocation id) {
        if (id == null) return false;
        for (Kind kind : Kind.values()) if (kind.id.equals(id)) return true;
        return false;
    }
    private static ParticleProvider<SimpleParticleType> provider(Kind kind) {
        if (dirty) { PROVIDERS.clear(); dirty = false; }
        return PROVIDERS.computeIfAbsent(kind, key -> {
            SpriteSet sprites = new LocalSprites(key.sprites);
            return switch (key) {
                case AMBIENT_PIXEL -> new AmbientPixelParticle.Provider(sprites);
                case WIND_STREAK -> new WindStreakParticle.Provider(sprites);
                case WIND_LEAF -> new WindLeafParticle.Provider(sprites);
                case WIND_NEEDLES -> new WindLeafParticle.NeedlesProvider(sprites);
                case WIND_GRASS -> new WindLeafParticle.GrassProvider(sprites);
                case WIND_PETAL -> new WindLeafParticle.PetalProvider(sprites);
            };
        });
    }
    /** No game registry entry. The existing LW providers ignore their type argument. */
    public static void spawn(ClientLevel level, Kind kind, double x, double y, double z, double r, double g, double b) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level || mc.player == null || !ClientWindState.hasWindState() || ClientWindState.dimensionWindDisabled()) return;
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) return;
        BlockPos at = BlockPos.containing(x, y, z);
        if (level.isOutsideBuildHeight(at) || !level.hasChunkAt(at)) return;
        var camera = mc.gameRenderer.getMainCamera().getPosition();
        double dx = camera.x - x, dy = camera.y - y, dz = camera.z - z;
        if (dx * dx + dy * dy + dz * dz > 32.0 * 32.0) return;
        // Foliage already scales its own rate for DECREASED/MINIMAL; streaks already reject MINIMAL.
        // Ambient pixels previously relied on the vanilla particle admission path.
        if (kind == Kind.AMBIENT_PIXEL) {
            ParticleStatus setting = mc.options.particles().get();
            if (setting == ParticleStatus.MINIMAL) return;
            if (setting == ParticleStatus.DECREASED && level.getRandom().nextInt(3) == 0) return;
        }
        Particle particle = provider(kind).createParticle(null, level, x, y, z, r, g, b);
        if (particle == null) return;
        if (particle instanceof WindParticleAccess access) access.livingwind$setParticleType(kind.id);
        mc.particleEngine.add(particle);
    }
    private static final class LocalSprites implements SpriteSet {
        private final ResourceLocation[] ids;
        private LocalSprites(ResourceLocation[] ids) { this.ids = ids; }
        private TextureAtlasSprite sprite(int index) {
            TextureAtlas atlas = (TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
            return atlas.getSprite(ids[index]);
        }
        @Override public TextureAtlasSprite get(int age, int lifetime) {
            return sprite(Mth.clamp((int)((long)age * (ids.length - 1) / Math.max(1, lifetime)), 0, ids.length - 1));
        }
        @Override public TextureAtlasSprite get(RandomSource random) { return sprite(random.nextInt(ids.length)); }
    }
}
