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
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

public final class BalloonRenderer implements BlockEntityRenderer<BalloonBunchEntity> {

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

    @Override public AABB getRenderBoundingBox(BalloonBunchEntity bunch) {
        var pos = bunch.getBlockPos();
        double reach = BalloonIds.clientReach(bunch.count());
        return new AABB(pos).inflate(reach);
    }

    @Override public void render(BalloonBunchEntity bunch, float partialTick, PoseStack stack,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (bunch.getLevel() == null) return;
        var frame = com.macatmovie.livingwind.compat.BalloonFrame.at(bunch.getLevel(), bunch.getBlockPos(), partialTick);
        Vec3 tie = Vec3.atBottomCenterOf(bunch.getBlockPos());
        stack.pushPose();
        if (frame != null) {
            tie = frame.tie();
            stack.translate(.5, 0, .5);
            stack.mulPose(frame.worldToLocal());
            stack.translate(-.5, 0, -.5);
        }
        draw(bunch, net.minecraft.util.Mth.getSeed(bunch.getBlockPos()), bunch.colors(), tie,
            null, stack, buffers, light, overlay);
        stack.popPose();
    }

    public static void renderMob(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || BalloonTypes.clientMobBunches.isEmpty()) return;
        var mc = Minecraft.getInstance();
        var buffers = mc.renderBuffers().bufferSource();
        Vec3 camera = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        boolean drawn = false;
        for (var it = BalloonTypes.clientMobBunches.iterator(); it.hasNext();) {
            Mob mob = it.next();
            if (mob.isRemoved() || mob.level() != mc.level || !mob.hasData(BalloonTypes.COLORS)) { it.remove(); continue; }
            if (mob.isInvisibleTo(mc.player) || !mob.shouldRender(camera.x, camera.y, camera.z)) continue;
            int[] colors = MobBalloons.colors(mob);
            Vec3 tie = mob.getPosition(partial).add(0, mob.getBbHeight() * .82, 0);
            double reach = BalloonIds.clientReach(colors.length);
            if (!event.getFrustum().isVisible(new AABB(tie,tie).inflate(reach, .1, reach).expandTowards(0, reach, 0))) continue;
            var stack = event.getPoseStack();
            stack.pushPose();
            stack.translate(tie.x - camera.x - .5, tie.y - camera.y, tie.z - camera.z - .5);
            int light = mc.getEntityRenderDispatcher().getPackedLightCoords(mob, partial);
            draw(mob, mob.getUUID().getLeastSignificantBits(), colors, tie, mob, stack, buffers, light,
                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            stack.popPose();
            drawn = true;
        }
        if (drawn) buffers.endBatch(Sheets.cutoutBlockSheet());
    }

    /** Test already rendered geometry only on attack or use. */
    public static void attack(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        var mc = Minecraft.getInstance();
        boolean pickup = event.isUseItem();
        if ((!event.isAttack() && !pickup) || mc.player == null || mc.player.isSpectator() || mc.level == null) return;
        if (pickup && (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND
                || !mc.player.getMainHandItem().isEmpty())) return;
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
            if (pickup && key instanceof LooseBalloons loose) continue;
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
            event.setCanceled(true);
            event.setSwingHand(true);
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(best);
        }
    }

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

    static void draw(Object anchor, long seed, int[] colors, Vec3 tie, Entity owner, PoseStack stack,
                     MultiBufferSource buffers, int light, int overlay) {
        if (colors.length == 0) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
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
                && mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(tie) < 24 * 24) {
            breeze.contactTick = tick;
            contacts(breeze, tie, owner, colors.length, tick);
        } else if (tick - breeze.contactTick > 4 && breeze.contactTick != Long.MIN_VALUE) {
            for (int i = 0; i < colors.length; i++) motion.bob(i).obstacles = null;
            breeze.contactTick = Long.MIN_VALUE;
        }
        breeze.renderedTie = tie;
        breeze.renderedTick = mc.level.getGameTime();
        breeze.renderedColors = colors;
        var state = ModBlocks.BALLOON_BUNCH.get().defaultBlockState();
        var models = mc.getBlockRenderer();
        var model = models.getBlockModel(state);
        var bodies = buffers.getBuffer(Sheets.cutoutBlockSheet());
        var sprite = model.getParticleIcon();
        float u = sprite.getU(15.5F / 16);
        float v0 = sprite.getV(1.5F / 16), v1 = sprite.getV(15.5F / 16);

        for (int i = 0; i < colors.length; i++) {
            var bob = motion.bob(i);
            float x = motion.interpolate(bob.oldX, bob.x);
            float y = motion.interpolate(bob.oldY, bob.y);
            float z = motion.interpolate(bob.oldZ, bob.z);
            drawString(stack.last(), bodies, x, y, z, u, v0, v1, light, overlay);
            stack.pushPose();
            stack.translate(x, y, z);
            int rgb = colors[i];
            models.getModelRenderer().renderModel(stack.last(), bodies, state, model,
                ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F, light, overlay);
            stack.popPose();
        }
    }

    private static final int[] SMALL_STRIDES = {1, 2, 3};
    private static final int[] NEIGHBOUR_STRIDES = {3, 5, 8};
    private static final java.util.Map<Long, java.util.List<LivingEntity>> neighbours = new java.util.HashMap<>();
    private static long neighbourTick = Long.MIN_VALUE;

    public static void clearClient(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        com.macatmovie.livingwind.balloon.TetherSettings.accept(null);
        neighbours.clear();
        BalloonTypes.clientMobBunches.clear();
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
                    net.minecraft.sounds.SoundSource.BLOCKS, .42F, .95F + world.random.nextFloat() * .10F, false);
            }
        }
    }

    private static void drawString(PoseStack.Pose pose, VertexConsumer out, float x, float y, float z, float u, float v0, float v1, int light, int overlay) {
        float width = .012F;
        // Two fine crossing ribbons remain visible when viewed along either horizontal axis.
        for (int face = 0; face < 4; face++) {
            int plane = face / 2;
            width = -width;
            float wx = plane == 0 ? width : 0;
            float wz = plane == 0 ? 0 : width;
            vertex(pose, out, .5F - wx, 0, .5F - wz, u, v0, light, overlay);
            vertex(pose, out, .5F + wx, 0, .5F + wz, u, v0, light, overlay);
            vertex(pose, out, .5F + x + wx, y, .5F + z + wz, u, v1, light, overlay);
            vertex(pose, out, .5F + x - wx, y, .5F + z - wz, u, v1, light, overlay);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float x, float y, float z,
                               float u, float v, int light, int overlay) {
        out.addVertex(pose.pose(), x, y, z).setColor(-1).setUv(u, v)
            .setOverlay(overlay).setLight(light).setNormal(pose, 0, 1, 0);
    }
}
