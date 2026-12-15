package com.macatmovie.livingwind.balloon;
import com.macatmovie.livingwind.balloon.ConfettiData;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.wind.GameplayShelter;
import com.macatmovie.livingwind.wind.ShelterRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;
import java.util.Arrays;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.registry.ModItems;
import com.macatmovie.livingwind.item.BalloonItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** One transient entity for an entire released bunch. Its origin is the loose end of the strings. */
public final class LooseBalloons extends Entity implements ConfettiData.Holder {
    private CompoundTag paper;
    public CompoundTag paper(){return paper;}
    public void paper(CompoundTag value){paper=value;}
    private static final EntityDataAccessor<net.minecraft.world.item.ItemStack> CONTENTS = SynchedEntityData.defineId(LooseBalloons.class, EntityDataSerializers.ITEM_STACK);
    private int[] colors = new int[0];
    private static final EntityDataAccessor<Boolean> TIED = SynchedEntityData.defineId(LooseBalloons.class, EntityDataSerializers.BOOLEAN);
    public boolean tied() { return entityData.get(TIED); }
    private java.util.UUID holder;
    private int missingTicks;
    private double driftX, driftZ;
    private double crownHeight, layoutScale;
    private int layoutCount;
    private boolean resting;

    private double exposure, flowX, flowZ;
    private double contactRadius;
    private Vec3[] slots = new Vec3[0];

    double windExposure() { return exposure; }

    // Only loose balloons need sideways airflow. Sample at the string end,
    // where a two-block doorway can admit wind even under a solid roof.
    private static double exposureAt(ServerLevel level, BlockPos pos) {
        if (GameplayShelter.entityExposed(level, pos)) return 1;
        if (GameplayShelter.usesDimensionShelter(level)) return 0;
        var rules = ShelterRules.serverRules();
        var cursor = pos.mutable();
        double openings = 0;
        int visible = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            cursor.set(pos);
            for (int step = 1; step <= 6; step++) {
                cursor.move(side);
                if (!level.hasChunkAt(cursor)) break;
                var state = level.getBlockState(cursor);
                var rule = ShelterRules.mode(rules, state);
                if (rule == ShelterRules.Mode.BLOCKING) break;
                if (rule == null && !state.is(BlockTags.LEAVES)
                        && !(state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN))
                        && (!state.getFluidState().isEmpty() || !state.getCollisionShape(level, cursor).isEmpty())) break;
                if (GameplayShelter.openSky(level, cursor)) {
                    openings += 1 - (step - 1) * .055;
                    visible++;
                    break;
                }
            }
        }
        return visible == 4 ? .95 : openings * .25 * (.72 + visible * .06);
    }

    // Cache the same bent tether positions used by the projectile hit test.
    // Nearby moving players affect the whole bunch once per contact sample.
    private void updateContacts() {
        double seed = BalloonLayout.seed(getUUID().getLeastSignificantBits());
        if (slots.length != layoutCount) slots = new Vec3[layoutCount];
        contactRadius = 0;
        left = right = front = back = .25;
        bottom = Double.POSITIVE_INFINITY;
        top = 0;
        for (int i = 0; i < slots.length; i++) {
            Vec3 v = BalloonLayout.slot(layoutCount, i, colors[i] >>> 24, seed, layoutScale)
                .windOffset(flowX, flowZ);
            slots[i] = v;
            left = Math.max(left, .30 - v.x);
            right = Math.max(right, .30 + v.x);
            front = Math.max(front, .30 - v.z);
            back = Math.max(back, .30 + v.z);
            bottom = Math.min(bottom, v.y);
            top = Math.max(top, v.y + .56);
            contactRadius = Math.max(contactRadius, v.length());
        }
    }

    private double left, right, front, back, bottom, top;

    // Sweep from the string axis to the leading edges. Starting from a thin
    // slice also detects a wall newly intersected when the wind bends a tether.
    private double slide(ServerLevel level, AABB slice, Direction.Axis axis,
                         double delta, double negative, double positive) {
        double reach = delta > 0 ? positive : -negative;
        double sweep = delta + reach;
        AABB path = axis == Direction.Axis.X ? slice.expandTowards(sweep, 0, 0)
                : slice.expandTowards(0, 0, sweep);
        double free = net.minecraft.world.phys.shapes.Shapes.collide(axis, slice,
                level.getBlockCollisions(this, path), sweep);
        if (free == sweep) return delta;
        // Correct a changed tilt gradually. Check the opposite side before backing away.
        double allowed = free - reach;
        if (allowed * delta >= 0) return allowed;
        double correction = net.minecraft.util.Mth.clamp(allowed, -.08, .08);
        double opposite = correction + (correction > 0 ? positive : -negative);
        AABB reverse = axis == Direction.Axis.X ? slice.expandTowards(opposite, 0, 0)
                : slice.expandTowards(0, 0, opposite);
        return net.minecraft.world.phys.shapes.Shapes.collide(axis, slice,
                level.getBlockCollisions(this, reverse), opposite) == opposite ? correction : 0;
    }

    private Vec3 slideCrown(ServerLevel level, Vec3 v) {
        if (v.horizontalDistanceSqr() < 1E-12) return v;
        double x = getX(), z = getZ(), low = getY() + bottom + .025;
        double high = getY() + top - .015;
        double dx = v.x, dz = v.z;
        if (Math.abs(dx) > 1E-7)
            dx = slide(level, new AABB(x-.001, low, z-front, x+.001, high, z+back),
                    Direction.Axis.X, dx, left, right);
        x += dx;
        if (Math.abs(dz) > 1E-7)
            dz = slide(level, new AABB(x-left, low, z-.001, x+right, high, z+.001),
                    Direction.Axis.Z, dz, front, back);
        return new Vec3(dx, v.y, dz);
    }

    // Server player movement packets do not reliably populate deltaMovement.
    // Reuse a single displacement sample across all nearby bunches on this tick.
    private static final java.util.Map<net.minecraft.server.level.ServerPlayer, Walk> WALK =
        new java.util.WeakHashMap<>();
    private static final class Walk {
        long time = Long.MIN_VALUE;
        double x, y, z, dx, dy, dz;
        void sample(net.minecraft.server.level.ServerPlayer player, long tick) {
            if (tick == time) return;
            long elapsed = tick - time;
            if (elapsed > 0 && elapsed <= 2) {
                dx = (player.getX() - x) / elapsed;
                dy = (player.getY() - y) / elapsed;
                dz = (player.getZ() - z) / elapsed;
            } else dx = dy = dz = 0;
            time = tick;
            x = player.getX(); y = player.getY(); z = player.getZ();
        }
    }

    private void nudge(ServerLevel level) {
        double range = contactRadius + 1.2;
        for (var player : level.players()) {
            if (player.isSpectator() || !player.isAlive() || player.isPassenger()
                    || Math.abs(player.getX()-getX()) > range || Math.abs(player.getZ()-getZ()) > range
                    || player.getBoundingBox().maxY < getY() - contactRadius
                    || player.getY() > getY() + contactRadius + .7) continue;
            Walk walk = WALK.computeIfAbsent(player, ignored -> new Walk());
            walk.sample(player, level.getGameTime());
            double dx = walk.dx, dz = walk.dz, up = walk.dy;
            double speed = Math.hypot(dx, dz);
            if ((speed < .008 && up < .08) || speed > 1.5 || Math.abs(up) > 1.5) continue;
            AABB body = player.getBoundingBox().expandTowards(-dx, -up, -dz).inflate(.04);
            for (Vec3 slot : slots) {
                double x = getX()+slot.x, y = getY()+slot.y, z = getZ()+slot.z;
                if (!body.intersects(x-.25, y, z-.25, x+.25, y+.57, z+.25)) continue;
                double awayX = x-player.getX(), awayZ = z-player.getZ();
                if (speed >= .008 && dx*awayX + dz*awayZ < -.12*speed && up < .08) continue;
                if (speed < .008) {
                    double distance = Math.hypot(awayX, awayZ);
                    if (distance < .01) continue;
                    dx = awayX / distance;
                    dz = awayZ / distance;
                } else {
                    dx /= speed;
                    dz /= speed;
                }
                double push = Math.min(.13, speed*.34 + Math.max(0, up)*.15);
                Vec3 velocity = getDeltaMovement();
                double vx = velocity.x + dx*push, vz = velocity.z + dz*push;
                double cap = .40 / Math.max(.40, Math.hypot(vx, vz));
                setDeltaMovement(vx*cap, velocity.y, vz*cap);
                resting = false;
                break;
            }
        }
    }

    // The entity starts at the string end. Cache the highest calm tether slot
    // and the 9-pixel balloon body, rather than testing every balloon each tick.
    private double crownHeight() {
        double scale = TetherSettings.scale(false);
        if (layoutCount != colors.length || layoutScale != scale) {
            layoutCount = colors.length;
            layoutScale = scale;
            double top = 0;
            for (int i = 0; i < layoutCount; i++) {
                top = Math.max(top, BalloonLayout.slot(layoutCount, i, colors[i] >>> 24, 0, scale).y());
            }
            crownHeight = top + 9.0 / 16.0 + .005;
            updateContacts();
        }
        return crownHeight;
    }

    public static InteractionResult interact(Player player,InteractionHand hand,Mob mob) {
        var stack=player.getItemInHand(hand);
        boolean adding=stack.is(ModItems.BALLOON.get());
        if (!adding && !stack.is(Items.SHEARS)) return InteractionResult.PASS;
        if (!mob.isAlive() || player.isSpectator() || !player.mayBuild() || !mob.level().mayInteract(player,mob.blockPosition()))
            return InteractionResult.PASS;
        if (adding && !mob.canBeLeashed()) return InteractionResult.PASS;
        var near=mob.level().getEntitiesOfClass(LooseBalloons.class,mob.getBoundingBox().inflate(4),
            group->mob.getUUID().equals(group.holder));
        if (!(mob.level() instanceof ServerLevel level)) return adding ? InteractionResult.SUCCESS : InteractionResult.PASS;
        var group=near.isEmpty()?null:near.get(0);
        Vec3 tie=mob.position().add(0,mob.getBbHeight()*.82,0);
        if (adding) {
            if (group==null) {
                group=new LooseBalloons(BalloonTypes.LOOSE.get(),level);
                group.holder=mob.getUUID();
                group.setPos(tie);
                group.colors(BalloonIds.append(new int[0],BalloonItem.color(stack)));
                if (!level.addFreshEntity(group)) return InteractionResult.FAIL;
            } else {
                if (group.colors.length>=WindConfig.MOB_LIMIT.get()) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.livingwind.balloon_mob_full"));
                    return InteractionResult.FAIL;
                }
                group.colors(BalloonIds.append(group.colors,BalloonItem.color(stack)));
            }
            ConfettiData.add(group,group.colors.length-1,ConfettiData.read(stack));
            if (!player.isCreative()) stack.shrink(1);
            level.playSound(null,mob.blockPosition(),net.minecraft.sounds.SoundEvents.LEAD_TIED,SoundSource.PLAYERS,.55F,1F);
        } else {
            if (group==null || group.colors.length==0) return InteractionResult.PASS;
            int last=group.colors.length-1;
            if (!release(level,tie,new int[]{group.colors[last]},ConfettiData.single(group,last))) return InteractionResult.FAIL;
            group.colors(BalloonIds.without(group.colors,last,group));
            if (last==0) group.discard();
            stack.hurtAndBreak(1,player,hand==InteractionHand.MAIN_HAND?EquipmentSlot.MAINHAND:EquipmentSlot.OFFHAND);
            level.playSound(null,mob.blockPosition(),net.minecraft.sounds.SoundEvents.SHEEP_SHEAR,SoundSource.PLAYERS,.65F,1F);
        }
        return InteractionResult.SUCCESS;
    }

    private boolean follow(ServerLevel level) {
        if (holder==null) return false;
        Entity owner=level.getEntity(holder);
        if (owner==null && ++missingTicks<=100) return true;
        if (!(owner instanceof Mob mob) || !mob.isAlive()) { holder=null; entityData.set(TIED,false); return false; }
        missingTicks=0;
        setPos(mob.position().add(0,mob.getBbHeight()*.82,0));
        if (atPopHeight()) {
            popBunch(level);
            return true;
        }
        if (mob.isPassenger() || mob.isNoGravity() || mob.isInWater() || mob.isInLava()) return true;
        double lift=WindConfig.LIFT.get();
        if (lift<=0) return true;
        double volume=Math.max(.18,mob.getBbWidth()*mob.getBbWidth()*mob.getBbHeight());
        double ratio=Math.min(4,colors.length/Math.max(1.0,Math.round(volume/lift)));
        if (ratio>=.5) mob.resetFallDistance();
        Vec3 v=mob.getDeltaMovement();
        double vertical=v.y+.0784*Math.min(1,ratio);
        if (ratio>=1) {
            double target=WindConfig.ASCEND.get()?Math.min(.25,(ratio-1)*.12):0;
            vertical+=(target-vertical)*.16;
        }
        mob.setDeltaMovement(v.x,vertical,v.z);
        return true;
    }

    public LooseBalloons(EntityType<? extends LooseBalloons> type, Level level) { super(type, level); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data) { data.define(TIED, false); data.define(CONTENTS, net.minecraft.world.item.ItemStack.EMPTY); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (CONTENTS.equals(key)) {
            var data=entityData.get(CONTENTS).get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            colors=data==null?new int[0]:data.copyTag().getIntArray("Colors").orElseGet(()->new int[0]);
        }
    }
    public int[] colors() { return colors; }
    public void colors(int[] values) {
        entityData.set(TIED,holder != null);
        var tag = new CompoundTag();
        tag.putIntArray("Colors", BalloonIds.restore(values));
        var stack=new net.minecraft.world.item.ItemStack(com.macatmovie.livingwind.registry.ModItems.BALLOON.get());
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(tag));
        entityData.set(CONTENTS,stack);
    }
    @Override protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput tag) { tag.putIntArray("Colors", colors); if(paper!=null)tag.putIntArray("LivingWindPaper",ConfettiData.save(this,colors.length)); if(holder!=null) tag.store("Holder",net.minecraft.core.UUIDUtil.CODEC,holder); }
    @Override protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput tag) { ConfettiData.load(this,tag.getIntArray("LivingWindPaper").orElse(new int[0])); holder=tag.read("Holder",net.minecraft.core.UUIDUtil.CODEC).orElse(null); colors(tag.getIntArray("Colors").orElseGet(()->new int[0])); }

    public static boolean release(ServerLevel level, Vec3 tie, int[] colors) {
        return release(level,tie,colors,null);
    }
    public static boolean release(ServerLevel level, Vec3 tie,int[] colors,CompoundTag fill) {
        if (colors.length == 0) return false;
        var entity = new LooseBalloons(BalloonTypes.LOOSE.get(), level);
        entity.setPos(tie);
        entity.colors(colors); ConfettiData.set(entity,fill);
        return level.addFreshEntity(entity);
    }

    @Override public boolean hurtServer(ServerLevel level,net.minecraft.world.damagesource.DamageSource source,float amount) {
        if(colors.length==0)return false;
        BalloonBurst.send(level, this, colors.length - 1, colors[colors.length - 1], position().add(0, 1.3, 0));
        colors(BalloonIds.without(colors,colors.length-1,this));
        level.playSound(null,blockPosition(),BalloonTypes.POP.get(),SoundSource.BLOCKS,.98F,1F);
        if(colors.length==0)discard();
        return true;
    }
    @Override public boolean isPickable() { return true; }
    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }

        if (colors.length == 0) { discard(); return; }
        if (tickCount<=1) BalloonHits.track(level,this);
        if (follow(level)) return;
        if (tickCount == 1 || (tickCount + getId()) % 8 == 0) {
            var wind = WindApi.getAt(level, blockPosition());
            double scale = .33 / (1 + Math.max(0, wind.strength()));
            exposure = exposureAt(level, blockPosition());
            scale *= exposure;
            double strength = wind.strength() * exposure;
            double gust = strength / (.65 + strength);
            double angle = Math.toRadians(wind.directionDegrees());
            double nextX = -Math.sin(angle)*gust, nextZ = Math.cos(angle)*gust;
            if (Math.abs(nextX-flowX) + Math.abs(nextZ-flowZ) > .015) {
                flowX = nextX;
                flowZ = nextZ;
                if (layoutCount == colors.length) updateContacts();
            }
            driftX = wind.windX() * scale;
            driftZ = wind.windZ() * scale;
        }
        int limit = WindConfig.POP_HEIGHT.get();
        if (getY() < limit) {
            double extra = Math.max(0, crownHeight() - getBbHeight());
            if ((tickCount + getId()) % 2 == 0) nudge(level);
            // Stagger rechecks in decorated rooms. Resume rising after a roof
            // is removed, and wake immediately for wind or a changed bunch.
            if (resting && layoutCount == colors.length && driftX == 0 && driftZ == 0
                    && (tickCount + getId()) % 6 != 0) return;
            Vec3 v = getDeltaMovement().lerp(new Vec3(driftX, .105, driftZ), .16);
            v = slideCrown(level, v);
            var box = getBoundingBox().move(v.x, 0, v.z);
            double sweep = extra + Math.max(0, v.y);
            double space = net.minecraft.world.phys.shapes.Shapes.collide(net.minecraft.core.Direction.Axis.Y,
                box, level.getBlockCollisions(this, box.expandTowards(0, sweep, 0)), sweep);
            if (v.y > 0 && space >= extra) {
                AABB crown = new AABB(getX()+v.x-left, getY()+bottom, getZ()+v.z-front,
                        getX()+v.x+right, getY()+top, getZ()+v.z+back);
                double lift = net.minecraft.world.phys.shapes.Shapes.collide(Direction.Axis.Y, crown,
                        level.getBlockCollisions(this, crown.expandTowards(0, v.y, 0)), v.y);
                space = Math.min(space, extra + lift);
            }
            // Ease the string end down if released directly under a low roof.
            double dy = Math.max(-.12, Math.min(v.y, space - extra));
            boolean capped = dy + 1.0e-7 < v.y;
            resting = capped && Math.abs(dy) < 1.0e-6 && v.horizontalDistanceSqr() < 1.0e-8;
            setDeltaMovement(resting ? Vec3.ZERO : new Vec3(v.x, capped ? 0 : dy, v.z));
            if (!resting) move(MoverType.SELF, new Vec3(v.x, dy, v.z));
        }
        if (atPopHeight()) popBunch(level);
    }
    private boolean atPopHeight() {
        return getY() >= com.macatmovie.livingwind.config.WindConfig.POP_HEIGHT.get();
    }

    private void popBunch(ServerLevel level) {
        BalloonBurst.send(level, this, -1, 0, position());
        level.playSound(null, getX(), getY() + 1, getZ(), BalloonTypes.POP.get(), SoundSource.BLOCKS, .9F, .96F + level.getRandom().nextFloat() * .08F);
        discard();
    }
}
