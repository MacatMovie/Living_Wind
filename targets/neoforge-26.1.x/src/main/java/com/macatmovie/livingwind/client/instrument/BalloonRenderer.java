package com.macatmovie.livingwind.client.instrument;

import com.macatmovie.livingwind.block.entity.BalloonBunchEntity;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.WeakHashMap;
import com.macatmovie.livingwind.balloon.*;
import com.macatmovie.livingwind.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

public final class BalloonRenderer implements BlockEntityRenderer<BalloonBunchEntity,BalloonRenderer.State> {

    private static final WeakHashMap<Object, Breeze> breezes = new WeakHashMap<>();

    public BalloonRenderer(BlockEntityRendererProvider.Context context) {}

    // One positional wind sample per visible anchor every four ticks. The cache owns no world references.
    private static final class Breeze {
        final BalloonMotion motion;
        long sampled = Long.MIN_VALUE;
        double windX, windZ;

        final long born = (long)InstrumentAnimationClock.now();
        long contactTick = Long.MIN_VALUE;
        long nextBumpTick;
        Vec3 renderedTie;
        int[] renderedColors;
        long renderedTick;

        Breeze(long seed) {
            motion = new BalloonMotion(BalloonLayout.seed(seed));
        }

        void sample(BlockPos pos, long tick) {
            if (sampled != Long.MIN_VALUE && tick >= sampled && tick - sampled < 4) return;
            double strength = ClientWindState.hasServerState() && !ClientWindState.dimensionWindDisabled()
                ? ClientWindState.strengthAt(pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5)
                    * WindShelter.exposureForStaticAnimation(pos) : 0;
            double radians = Math.toRadians(ClientWindState.directionDegrees());
            double gust = Math.max(0, strength) / (.65 + Math.max(0, strength));
            windX = -Math.sin(radians) * gust;
            windZ = Math.cos(radians) * gust;
            sampled = tick;
        }
    }

    private static final Identifier TEXTURE=com.macatmovie.livingwind.LivingWind.id("textures/item/balloon.png");
    public static final class State extends BlockEntityRenderState {
        final Group group = new Group();
    }
    static final class Group {
        int[] colors = new int[0];
        float[] xyz = new float[0];
        Vec3 eye = Vec3.ZERO;
    }
    // Normal section rendering handles visible posts. If an entire section or
    // post was culled before reaching the renderer, recover the visible canopy
    // after vanilla extraction. All work here is per bunch, never per balloon.
    public AABB getRenderBoundingBox(BalloonBunchEntity bunch) {
        return new AABB(bunch.getBlockPos()).inflate(BalloonIds.clientReach(bunch.count()));
    }

    private BalloonRenderer() {}
    private static final BalloonRenderer fallback = new BalloonRenderer();

    public static void includeVisibleBunches(net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent event) {
        var level = event.getLevel();
        var camera = event.getCamera().position();
        var states = event.getRenderState().blockEntityRenderStates;
        java.util.Set<BlockPos> queued = null;
        for (var bunch : BalloonBunchEntity.clientBunches()) {
            if (bunch.isRemoved() || bunch.getLevel() != level || bunch.count() == 0) continue;
            var pos = bunch.getBlockPos();
            double distanceSq = Vec3.atCenterOf(pos).distanceToSqr(camera);
            if (distanceSq >= 64 * 64) continue;
            if (queued == null) {
                queued = new java.util.HashSet<>();
                for (var existing : states) {
                    if (existing instanceof State balloons) queued.add(balloons.blockPos);
                }
            }
            if (queued.contains(pos)) continue;
            // Do not repeat the rejected frustum test when looking up from
            // beside the post or moving through the bunch. Further away,
            // keep culling groups outside the view to limit geometry work.
            double close = BalloonIds.clientReach(bunch.count()) + 8;
            var frustum = event.getFrustum();
            if (distanceSq > close * close && frustum != null &&
                    !frustum.isVisible(fallback.getRenderBoundingBox(bunch))) continue;
            if (!level.hasChunkAt(pos) || level.getBlockEntity(pos) != bunch) continue;
            State state = fallback.createRenderState();
            // The spring clock in sample() supplies its own partial tick.
            fallback.extractRenderState(bunch, state, 0f, camera, null);
            states.add(state);
            queued.add(pos);
        }
    }

    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(BalloonBunchEntity bunch,State state,float partial,Vec3 camera,ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(bunch,state,partial,camera,overlay);
        var pos=bunch.getBlockPos();
        sample(state.group,bunch,net.minecraft.util.Mth.getSeed(pos),bunch.colors(),Vec3.atBottomCenterOf(pos),null);
    }
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera) {
        draw(state.group,pose,collector,state.lightCoords);
    }
    static void sample(Group group,Object anchor,long seed,int[] colors,Vec3 tie,Entity owner) {
        group.colors=colors;
        if(colors.length==0)return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        group.eye = mc.gameRenderer.getMainCamera().position().subtract(tie);
        double time = InstrumentAnimationClock.now();
        long tick = (long)time;
        Breeze breeze = breezes.computeIfAbsent(anchor, ignored -> new Breeze(seed));
        breeze.sample(BlockPos.containing(tie), tick);
        double fx = breeze.windX, fz = breeze.windZ;
        if (owner instanceof Mob) {
            fx -= Math.clamp((owner.getX() - owner.xo) * 1.8, -.65, .65);
            fz -= Math.clamp((owner.getZ() - owner.zo) * 1.8, -.65, .65);
            double scale = Math.max(1, Math.hypot(fx, fz)); fx /= scale; fz /= scale;
        }
        BalloonMotion motion = breeze.motion;
        motion.advance(colors, time, mc.isPaused(), fx, fz);
        if (!mc.isPaused() && tick != breeze.contactTick && (breeze.contactTick == Long.MIN_VALUE || tick - breeze.contactTick >= 3)
                && mc.player != null && mc.player.position().distanceToSqr(tie) < 24 * 24) {
            breeze.contactTick = tick;
            contacts(breeze, tie, owner, colors.length, tick);
        } else if (tick - breeze.contactTick > 4 && breeze.contactTick != Long.MIN_VALUE) {
            for (int i = 0; i < colors.length; i++) motion.bob(i).obstacles = null;
            breeze.contactTick = Long.MIN_VALUE;
        }
        breeze.renderedTie = tie;
        breeze.renderedTick = mc.level.getGameTime();
        breeze.renderedColors = colors;
        if (group.xyz.length!=3*colors.length) group.xyz=new float[3*colors.length];
        for (int i=0;i<colors.length;i++) {
            var bob=motion.bob(i);
            group.xyz[3*i]=motion.interpolate(bob.oldX,bob.x);
            group.xyz[3*i+1]=motion.interpolate(bob.oldY,bob.y);
            group.xyz[3*i+2]=motion.interpolate(bob.oldZ,bob.z);
        }
    }
    static void draw(Group group,PoseStack pose,SubmitNodeCollector collector,int light) {
        collector.submitCustomGeometry(pose,RenderTypes.entityCutout(TEXTURE),(matrix,out)->{
            for(int i=0;i<group.colors.length;i++){
                float x=group.xyz[3*i],y=group.xyz[3*i+1],z=group.xyz[3*i+2];
                drawString(matrix,out,group.eye,x,y,z,15.5f/16,1.5f/16,15.5f/16,light,OverlayTexture.NO_OVERLAY);
                int color=group.colors[i]|0xff000000;
                for (float[] v : BODY) {
                    out.addVertex(matrix.pose(),x+v[0],y+v[1],z+v[2]).setColor(v[8]==0?color:-1)
                        .setUv(v[3],v[4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(matrix,v[5],v[6],v[7]);
                }
            }
        });
    }
    // Local position, texture coordinates, face normal and tint index.
    private static final float[][] BODY = {
        {0.5625f, 0.0625f, 0.4375f, 0.625f, 0.375f, 0f, 0f, -1f, 0f},
        {0.5625f, 0f, 0.4375f, 0.625f, 0.4375f, 0f, 0f, -1f, 0f},
        {0.4375f, 0f, 0.4375f, 0.75f, 0.4375f, 0f, 0f, -1f, 0f},
        {0.4375f, 0.0625f, 0.4375f, 0.75f, 0.375f, 0f, 0f, -1f, 0f},
        {0.5625f, 0.0625f, 0.5625f, 0.625f, 0.375f, 1f, 0f, 0f, 0f},
        {0.5625f, 0f, 0.5625f, 0.625f, 0.4375f, 1f, 0f, 0f, 0f},
        {0.5625f, 0f, 0.4375f, 0.75f, 0.4375f, 1f, 0f, 0f, 0f},
        {0.5625f, 0.0625f, 0.4375f, 0.75f, 0.375f, 1f, 0f, 0f, 0f},
        {0.4375f, 0.0625f, 0.5625f, 0.625f, 0.375f, 0f, 0f, 1f, 0f},
        {0.4375f, 0f, 0.5625f, 0.625f, 0.4375f, 0f, 0f, 1f, 0f},
        {0.5625f, 0f, 0.5625f, 0.75f, 0.4375f, 0f, 0f, 1f, 0f},
        {0.5625f, 0.0625f, 0.5625f, 0.75f, 0.375f, 0f, 0f, 1f, 0f},
        {0.4375f, 0.0625f, 0.4375f, 0.625f, 0.375f, -1f, 0f, 0f, 0f},
        {0.4375f, 0f, 0.4375f, 0.625f, 0.4375f, -1f, 0f, 0f, 0f},
        {0.4375f, 0f, 0.5625f, 0.75f, 0.4375f, -1f, 0f, 0f, 0f},
        {0.4375f, 0.0625f, 0.5625f, 0.75f, 0.375f, -1f, 0f, 0f, 0f},
        {0.71875f, 0.5625f, 0.2875f, 0f, 0.5f, 0f, 0f, -1f, 0f},
        {0.71875f, 0.0625f, 0.2875f, 0f, 1f, 0f, 0f, -1f, 0f},
        {0.28125f, 0.0625f, 0.2875f, 0.4375f, 1f, 0f, 0f, -1f, 0f},
        {0.28125f, 0.5625f, 0.2875f, 0.4375f, 0.5f, 0f, 0f, -1f, 0f},
        {0.71875f, 0.5625f, 0.725f, 0f, 0.5f, 1f, 0f, 0f, 0f},
        {0.71875f, 0.0625f, 0.725f, 0f, 1f, 1f, 0f, 0f, 0f},
        {0.71875f, 0.0625f, 0.2875f, 0.4375f, 1f, 1f, 0f, 0f, 0f},
        {0.71875f, 0.5625f, 0.2875f, 0.4375f, 0.5f, 1f, 0f, 0f, 0f},
        {0.28125f, 0.5625f, 0.725f, 0f, 0.5f, 0f, 0f, 1f, 0f},
        {0.28125f, 0.0625f, 0.725f, 0f, 1f, 0f, 0f, 1f, 0f},
        {0.71875f, 0.0625f, 0.725f, 0.4375f, 1f, 0f, 0f, 1f, 0f},
        {0.71875f, 0.5625f, 0.725f, 0.4375f, 0.5f, 0f, 0f, 1f, 0f},
        {0.28125f, 0.5625f, 0.2875f, 0f, 0.5f, -1f, 0f, 0f, 0f},
        {0.28125f, 0.0625f, 0.2875f, 0f, 1f, -1f, 0f, 0f, 0f},
        {0.28125f, 0.0625f, 0.725f, 0.4375f, 1f, -1f, 0f, 0f, 0f},
        {0.28125f, 0.5625f, 0.725f, 0.4375f, 0.5f, -1f, 0f, 0f, 0f},
        {0.28125f, 0.5625f, 0.2875f, 0f, 0f, 0f, 1f, 0f, 0f},
        {0.28125f, 0.5625f, 0.725f, 0f, 0.4375f, 0f, 1f, 0f, 0f},
        {0.71875f, 0.5625f, 0.725f, 0.4375f, 0.4375f, 0f, 1f, 0f, 0f},
        {0.71875f, 0.5625f, 0.2875f, 0.4375f, 0f, 0f, 1f, 0f, 0f},
        {0.28125f, 0.0625f, 0.725f, 0.4375f, 0f, 0f, -1f, 0f, 0f},
        {0.28125f, 0.0625f, 0.2875f, 0.4375f, 0.4375f, 0f, -1f, 0f, 0f},
        {0.71875f, 0.0625f, 0.2875f, 0.875f, 0.4375f, 0f, -1f, 0f, 0f},
        {0.71875f, 0.0625f, 0.725f, 0.875f, 0f, 0f, -1f, 0f, 0f},
        {0.725f, 0.5f, 0.28125f, 0.4375f, 0.4375f, 0f, 0f, -1f, -1f},
        {0.725f, 0.375f, 0.28125f, 0.4375f, 0.5625f, 0f, 0f, -1f, -1f},
        {0.275f, 0.375f, 0.28125f, 0.875f, 0.5625f, 0f, 0f, -1f, -1f},
        {0.275f, 0.5f, 0.28125f, 0.875f, 0.4375f, 0f, 0f, -1f, -1f},
        {0.725f, 0.5f, 0.73125f, 0.4375f, 0.4375f, 1f, 0f, 0f, -1f},
        {0.725f, 0.375f, 0.73125f, 0.4375f, 0.5625f, 1f, 0f, 0f, -1f},
        {0.725f, 0.375f, 0.28125f, 0.875f, 0.5625f, 1f, 0f, 0f, -1f},
        {0.725f, 0.5f, 0.28125f, 0.875f, 0.4375f, 1f, 0f, 0f, -1f},
        {0.275f, 0.5f, 0.73125f, 0.4375f, 0.4375f, 0f, 0f, 1f, -1f},
        {0.275f, 0.375f, 0.73125f, 0.4375f, 0.5625f, 0f, 0f, 1f, -1f},
        {0.725f, 0.375f, 0.73125f, 0.875f, 0.5625f, 0f, 0f, 1f, -1f},
        {0.725f, 0.5f, 0.73125f, 0.875f, 0.4375f, 0f, 0f, 1f, -1f},
        {0.275f, 0.5f, 0.28125f, 0.4375f, 0.4375f, -1f, 0f, 0f, -1f},
        {0.275f, 0.375f, 0.28125f, 0.4375f, 0.5625f, -1f, 0f, 0f, -1f},
        {0.275f, 0.375f, 0.73125f, 0.875f, 0.5625f, -1f, 0f, 0f, -1f},
        {0.275f, 0.5f, 0.73125f, 0.875f, 0.4375f, -1f, 0f, 0f, -1f},
    };
    /** Use the local spring pose, including wind, contraption transforms and mob motion. */
    public static void burst(BalloonBurst burst) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Object anchor = burst.entityId() >= 0 ? mc.level.getEntity(burst.entityId())
                : mc.level.hasChunkAt(burst.block()) ? mc.level.getBlockEntity(burst.block()) : null;
        Breeze breeze = anchor == null ? null : breezes.get(anchor);
        boolean fresh = breeze != null && breeze.renderedTie != null
                && mc.level.getGameTime() - breeze.renderedTick <= 4;
        if (burst.slot() >= 0) {
            int i = burst.slot();
            Vec3 center = burst.point();
            if (fresh && i < breeze.renderedColors.length && breeze.renderedColors[i] == burst.packed())
                center = burstCenter(breeze, i);
            BalloonScrap.emit(mc, center, burst.packed(), false);
        } else if (fresh) {
            int count = breeze.renderedColors.length;
            int samples = Math.min(8, count);
            for (int k = 0; k < samples; k++) {
                int i = (2 * k + 1) * count / (2 * samples);
                BalloonScrap.emit(mc, burstCenter(breeze, i), breeze.renderedColors[i], count > 3);
            }
        }
    }

    static Vec3 confettiCenter(Object anchor, int index, Vec3 fallback) {
        Breeze breeze = breezes.get(anchor);
        if (breeze == null || breeze.renderedTie == null || index < 0 || index >= breeze.renderedColors.length
                || Minecraft.getInstance().level.getGameTime() - breeze.renderedTick > 4) return fallback;
        return burstCenter(breeze, index);
    }

    private static Vec3 burstCenter(Breeze breeze, int index) {
        var motion = breeze.motion;
        var bob = motion.bob(index);
        return breeze.renderedTie.add(motion.interpolate(bob.oldX, bob.x),
                motion.interpolate(bob.oldY, bob.y) + .3125, motion.interpolate(bob.oldZ, bob.z));
    }

    private static final int[] SMALL_STRIDES = {1, 2, 3};
    private static final int[] NEIGHBOUR_STRIDES = {3, 5, 8};
    private static final java.util.Map<Long, java.util.List<LivingEntity>> neighbours = new java.util.HashMap<>();
    private static long neighbourTick = Long.MIN_VALUE;

    public static void clearClient() {
        com.macatmovie.livingwind.balloon.TetherSettings.accept(null);
        neighbours.clear();

        breezes.clear();
        neighbourTick = Long.MIN_VALUE;
    }

    private static void contacts(Breeze breeze, Vec3 tie, Entity owner, int count, long tick) {
        var world = Minecraft.getInstance().level;
        // Nearby fence posts share a single spatial query per cell per sample.
        if (neighbourTick != tick) { neighbours.clear(); neighbourTick = tick; }
        BlockPos cell = BlockPos.containing(tie.x / 8, tie.y / 8, tie.z / 8);
        var nearby = neighbours.computeIfAbsent(cell.asLong(), ignored -> {
            int x = cell.getX()*8, y = cell.getY()*8, z = cell.getZ()*8;
            return world.getEntitiesOfClass(LivingEntity.class, new AABB(x-13, y-2, z-13, x+21, y+21, z+21),
                e -> e.isAlive() && !e.isSpectator());
        });
        var boxes = nearby.stream().filter(e -> e != owner).map(e -> e.getBoundingBox()
            .inflate(.25, .30, .25).move(-tie.x, -tie.y - .30, -tie.z)).toArray(AABB[]::new);
        for (int i = 0; i < count; i++) {
            var b = breeze.motion.bob(i);
            b.obstacles = boxes.length == 0 ? null : boxes;
            boolean tapped = b.displaced && !b.touching;
            b.touching = b.displaced;
            b.displaced = false;
            // Adjacent spiral turns are the usual neighbours. Bound work to three comparisons per balloon.
            int overlaps = 0;
            for (int stride : count <= 8 ? SMALL_STRIDES : NEIGHBOUR_STRIDES) {
                if (i < stride) break;
                var other = breeze.motion.bob(i - stride);
                double dx = b.x-other.x, dy = b.y-other.y, dz = b.z-other.z;
                double distanceSq = dx*dx + dy*dy + dz*dz;
                int bit = 1 << stride;
                boolean touching = (b.brushing & bit) != 0;
                double threshold = touching ? .55 : .45;
                if (distanceSq < threshold * threshold) {
                    overlaps |= bit;
                    double closing = dx*(b.vx-other.vx) + dy*(b.vy-other.vy) + dz*(b.vz-other.vz);
                    if (!touching && closing < -.012 && tick - breeze.born > 12) tapped = true;
                }
            }
            b.brushing = overlaps;
            if (tapped && tick >= breeze.nextBumpTick && (b.lastTap == Long.MIN_VALUE || tick - b.lastTap >= 5)) {
                b.lastTap = tick;
                breeze.nextBumpTick = tick + 12;
                world.playLocalSound(tie.x+b.x, tie.y+b.y+.3, tie.z+b.z, BalloonTypes.BUMP.get(),
                    net.minecraft.sounds.SoundSource.BLOCKS, .42F, .95F + world.getRandom().nextFloat() * .10F, false);
            }
        }
    }

    private static void drawString(PoseStack.Pose pose, VertexConsumer out, Vec3 eye, float x, float y, float z, float u, float v0, float v1, int light, int overlay) {
        // A single strip perpendicular to both the tether and the sight line.
        // Its width stays constant as the camera moves, with no overlapping backs.
        double wx = y * eye.z - z * eye.y;
        double wy = z * eye.x - x * eye.z;
        double wz = x * eye.y - y * eye.x;
        double lengthSq = wx * wx + wy * wy + wz * wz;
        if (lengthSq < 1.0e-14) return; // End-on, no projected line.
        double scale = .012 / Math.sqrt(lengthSq);
        float dx = (float)(wx * scale), dy = (float)(wy * scale), dz = (float)(wz * scale);
        vertex(pose, out, .5F - dx, -dy, .5F - dz, u, v0, light, overlay);
        vertex(pose, out, .5F + dx,  dy, .5F + dz, u, v0, light, overlay);
        vertex(pose, out, .5F + x + dx, y + dy, .5F + z + dz, u, v1, light, overlay);
        vertex(pose, out, .5F + x - dx, y - dy, .5F + z - dz, u, v1, light, overlay);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float x, float y, float z,
                               float u, float v, int light, int overlay) {
        out.addVertex(pose.pose(), x, y, z).setColor(-1).setUv(u, v)
            .setOverlay(overlay).setLight(light).setNormal(pose, 0, 1, 0);
    }
    public static boolean interact(boolean pickup) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator() || mc.level == null || (pickup && !mc.player.getMainHandItem().isEmpty())) return false;
        var player = mc.player;
        Vec3 eye = player.getEyePosition();
        double range = player.entityInteractionRange();
        if (mc.hitResult != null && mc.hitResult.getType() != net.minecraft.world.phys.HitResult.Type.MISS)
            range = Math.min(range, eye.distanceTo(mc.hitResult.getLocation()));
        Vec3 end = eye.add(player.getLookAngle().scale(range));
        BalloonStrike best = null;
        double nearest = range * range;
        for (var entry : breezes.entrySet()) {
            var b = entry.getValue();
            if (b.renderedTie == null || mc.level.getGameTime() - b.renderedTick > 2
                    || b.renderedTie.distanceTo(eye) > range + BalloonIds.clientReach(b.renderedColors.length)) continue;
            Object key = entry.getKey();
            if (pickup && key instanceof LooseBalloons loose && !loose.tied()) continue;
            if (key instanceof BalloonBunchEntity block && (block.isRemoved() || block.getLevel() != mc.level)
                    || key instanceof Entity entity && (entity.isRemoved() || entity.level() != mc.level)) continue;
            for (int i = 0; i < b.renderedColors.length; i++) {
                var bob = b.motion.bob(i);
                Vec3 neck = b.renderedTie.add(b.motion.interpolate(bob.oldX,bob.x), b.motion.interpolate(bob.oldY,bob.y),
                    b.motion.interpolate(bob.oldZ,bob.z));
                var box = new AABB(neck.x-.23,neck.y,neck.z-.23,neck.x+.23,neck.y+.57,neck.z+.23);
                Vec3 point = box.contains(eye) ? eye : box.clip(eye,end).orElse(null);
                if (point == null || point.distanceToSqr(eye) > nearest) continue;
                nearest = point.distanceToSqr(eye);
                best = new BalloonStrike(key instanceof Entity e ? e.getId() : -1,
                    key instanceof BalloonBunchEntity block ? block.getBlockPos() : BlockPos.ZERO, BalloonIds.hitToken(b.renderedColors,i), point, pickup);
            }
        }
        if (best != null) {
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(best);
            return true;
        }
        return false;
    }

}
