package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.api.WindApi;
import java.util.Arrays;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** One transient entity for an entire released bunch. Its origin is the loose end of the strings. */
public final class LooseBalloons extends Entity {
    private static final EntityDataAccessor<CompoundTag> CONTENTS = SynchedEntityData.defineId(LooseBalloons.class, EntityDataSerializers.COMPOUND_TAG);
    private int[] colors = new int[0];
    private double driftX, driftZ;
    private double targetX, targetY, targetZ;
    private int lerpSteps;

    public LooseBalloons(EntityType<? extends LooseBalloons> type, Level level) { super(type, level); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data) { data.define(CONTENTS, new CompoundTag()); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (CONTENTS.equals(key)) colors = entityData.get(CONTENTS).getIntArray("Colors");
    }
    public int[] colors() { return colors; }
    public void colors(int[] values) {
        var tag = new CompoundTag();
        tag.putIntArray("Colors", BalloonIds.restore(values));
        entityData.set(CONTENTS, tag);
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { tag.putIntArray("Colors", colors); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { colors(tag.getIntArray("Colors")); }

    public static boolean release(ServerLevel level, Vec3 tie, int[] colors) {
        if (colors.length == 0) return false;
        var entity = new LooseBalloons(BalloonTypes.LOOSE.get(), level);
        entity.setPos(tie);
        entity.colors(colors);
        return level.addFreshEntity(entity);
    }

    @Override public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        targetX = x; targetY = y; targetZ = z; lerpSteps = Math.max(1, steps);
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            if (lerpSteps > 0) {
                setPos(getX() + (targetX - getX()) / lerpSteps, getY() + (targetY - getY()) / lerpSteps,
                    getZ() + (targetZ - getZ()) / lerpSteps);
                lerpSteps--;
            }
            return;
        }
        BalloonHits.track(level, this, blockPosition());
        if (colors.length == 0) { discard(); return; }
        if (tickCount == 1 || tickCount % 8 == 0) {
            var wind = WindApi.getAt(level, blockPosition());
            double scale = .11 / (1 + Math.max(0, wind.strength()));
            driftX = wind.windX() * scale;
            driftZ = wind.windZ() * scale;
        }
        Vec3 v = getDeltaMovement().lerp(new Vec3(driftX, .105, driftZ), .16);
        setDeltaMovement(v);
        move(MoverType.SELF, v);
        if (verticalCollision || getY() >= BalloonSettings.popHeight.get()) {
            BalloonBurst.send(level, this, -1, 0, position());
            level.playSound(null, getX(), getY() + 1, getZ(), BalloonTypes.POP.get(), SoundSource.BLOCKS, .9F, .96F + level.random.nextFloat() * .08F);
            discard();
        }
    }
}
