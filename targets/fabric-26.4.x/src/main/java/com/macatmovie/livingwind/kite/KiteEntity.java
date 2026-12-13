package com.macatmovie.livingwind.kite;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.registry.ModItems;
import com.macatmovie.livingwind.wind.GameplayShelter;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import com.macatmovie.livingwind.balloon.TetherSettings;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.*;

public final class KiteEntity extends Entity {
    public static final double LINE = 10;
    private static final EntityDataAccessor<Integer> HOLDER = SynchedEntityData.defineId(KiteEntity.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<BlockPos>> FENCE = SynchedEntityData.defineId(KiteEntity.class,EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<ItemStack> MODEL = SynchedEntityData.defineId(KiteEntity.class, EntityDataSerializers.ITEM_STACK);

    public ItemStack modelStack() { return entityData.get(MODEL); }
    void setModelStack(ItemStack stack) {
        ItemStack model = stack.copyWithCount(1);
        KiteItem.link(model, null);
        entityData.set(MODEL, model);
    }

    private UUID holderUuid;
    private boolean held;
    private int missing;
    private double windX,windZ;
    private Vec3 previousAnchor;
    private double lane, targetLane;
    private long formationCheck;

    // One query per group per second, with no collision checks between pairs.
    private void updateFormation(ServerLevel level, Vec3 tie) {
        if (held) { lane = targetLane = 0; return; }
        if (level.getGameTime() >= formationCheck) {
            var fence = entityData.get(FENCE);
            var group = level.getEntitiesOfClass(KiteEntity.class, new AABB(tie,tie).inflate(LINE+2),
                other -> !other.held && !other.isRemoved() && fence.equals(other.entityData.get(FENCE))
                    && java.util.Objects.equals(holderUuid, other.holderUuid));
            group.sort(java.util.Comparator.comparing(KiteEntity::getUUID));
            // Keep adjacent sails about 2.6 blocks apart even when the line is nearly vertical.
            double radius = Math.max(2.4,position().subtract(tie).horizontalDistance());
            double step = Math.min(2*Math.asin(1.3/radius), 2.6 / Math.max(1,group.size()-1));
            for (int i = 0; i < group.size(); i++) {
                var kite = group.get(i);
                kite.targetLane = (i - (group.size()-1)*.5)*step;
                kite.formationCheck = level.getGameTime()+20;
            }
        }
        lane += .09*(targetLane-lane);
    }

    public KiteEntity(EntityType<? extends KiteEntity> type, Level level) { super(type,level); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(MODEL, new ItemStack(ModItems.KITE.get())); b.define(HOLDER,-1); b.define(FENCE,Optional.empty()); }

    void attach(LivingEntity holder, BlockPos fence) {
        holderUuid = holder == null ? null : holder.getUUID();
        held = holder instanceof Player;
        entityData.set(HOLDER,holder == null ? -1 : holder.getId());
        entityData.set(FENCE,Optional.ofNullable(fence));
        previousAnchor = anchor();
        missing = 0;
    }
    boolean heldBy(Player player) { return held && player.getUUID().equals(holderUuid); }
    boolean tiedTo(Mob mob, BlockPos fence) {
        return fence != null ? entityData.get(FENCE).filter(fence::equals).isPresent()
            : mob != null && entityData.get(HOLDER)==mob.getId();
    }
    public Vec3 anchor() { return anchor(1); }
    public Vec3 anchor(float partial) {
        var fence = entityData.get(FENCE);
        if (fence.isPresent()) return Vec3.atBottomCenterOf(fence.get()).add(0,1,0);
        Entity holder = level().getEntity(entityData.get(HOLDER));
        if (holder == null) return position();
        Vec3 at = level().isClientSide() ? holder.getPosition(partial) : holder.position();
        if (holder instanceof Player p) {
            double yaw = Math.toRadians(p.getYRot());
            boolean right = p.getMainArm() == HumanoidArm.RIGHT;
            if (getUUID().equals(KiteItem.link(p.getOffhandItem()))) right = !right;
            double grip = right ? -.32 : .32;
            return at.add(grip*Math.cos(yaw)-.22*Math.sin(yaw), p.getEyeHeight()*.73,
                grip*Math.sin(yaw)+.22*Math.cos(yaw));
        }
        return at.add(0,holder.getBbHeight()*.82,0);
    }
    @Override public boolean hurtServer(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) { return false; }
    @Override public float getPickRadius() { return .35F; }
    @Override public boolean isPickable() { return true; }
    @Override public InteractionResult interact(Player player, InteractionHand hand, Vec3 point) {
        if (player.isSpectator() || !player.mayBuild() || !level().mayInteract(player,blockPosition())) return InteractionResult.PASS;
        if (!level().isClientSide()) {
            if (held && !heldBy(player)) return InteractionResult.PASS;
            recover(player);
        }
        return InteractionResult.SUCCESS;
    }
    void recover(Player player) {
        if (isRemoved()) return;
        if (!held) {
            ItemStack item = modelStack().copy();
            if (!player.addItem(item)) spawnAtLocation((ServerLevel)level(),item);
        } else if (held) {
            for (var hand : InteractionHand.values()) {
                var stack = player.getItemInHand(hand);
                if (getUUID().equals(KiteItem.link(stack))) KiteItem.link(stack,null);
            }
        }
        discard();
    }
    private void loseAnchor() {
        if (!held && level() instanceof ServerLevel server) {
            Vec3 drop = previousAnchor == null ? position() : previousAnchor;
            Block.popResource(server,BlockPos.containing(drop),modelStack().copy());
        }
        discard();
    }

    // Server tracking sends a sample every two ticks. Advance both endpoints
    // even off screen so looking back at a flying kite never replays old motion.
    private Vec3 previousSample, oldVisual, visual;
    private float sampleYaw, oldVisualYaw, visualYaw;
    private void sampleFlight() {
        Vec3 next=position();
        float yaw=getYRot();
        if (previousSample==null || next.distanceToSqr(previousSample)>16) {
            oldVisual=visual=next;
            oldVisualYaw=visualYaw=yaw;
        } else {
            oldVisual=visual;
            oldVisualYaw=visualYaw;
            visual=previousSample.lerp(next,.5);
            visualYaw=net.minecraft.util.Mth.rotLerp(.5f,sampleYaw,yaw);
        }
        previousSample=next;
        sampleYaw=yaw;
    }
    public Vec3 visualPosition(float partial) {
        return visual==null ? position() : oldVisual.lerp(visual,partial);
    }
    public float visualHeading(float partial) {
        return visual==null ? getYRot() : net.minecraft.util.Mth.rotLerp(partial,oldVisualYaw,visualYaw);
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) {
            sampleFlight();
            return;
        }
        var fence = entityData.get(FENCE);
        if (fence.isPresent()) {
            if (!level.hasChunkAt(fence.get())) return;
            if (!TetherSettings.canTie(level.getBlockState(fence.get()),false)) { loseAnchor(); return; }
        } else {
            Entity owner = holderUuid == null ? null : level.getEntity(holderUuid);
            if (owner == null) {
                // A mob's anchor chunk may load later than the kite's chunk.
                if (held || previousAnchor != null && level.hasChunkAt(BlockPos.containing(previousAnchor)) && ++missing > 100) loseAnchor();
                return;
            }
            if (!owner.isAlive()) { loseAnchor(); return; }
            missing=0; entityData.set(HOLDER,owner.getId());
            if (owner instanceof Player p && !getUUID().equals(KiteItem.link(p.getMainHandItem()))
                    && !getUUID().equals(KiteItem.link(p.getOffhandItem()))) { discard(); return; }
        }
        Vec3 tie=anchor(), offset=position().subtract(tie);
        if (offset.lengthSqr()> (LINE+5)*(LINE+5)) { loseAnchor(); return; }
        Vec3 motion = previousAnchor==null ? Vec3.ZERO : tie.subtract(previousAnchor);
        previousAnchor=tie;
        if (tickCount==1 || tickCount%5==0) {
            var wind=WindApi.getAt(level,blockPosition());
            // Sample the sail above the contact surface when resting on a slab or fence.
            BlockPos sail = onGround() ? BlockPos.containing(getX(), getY() + .75, getZ()) : blockPosition();
            double scale=GameplayShelter.entityExposed(level,sail) ? .36 : 0;
            windX=wind.windX()*scale; windZ=wind.windZ()*scale;
        }
        updateFormation(level,tie);
        double cos = Math.cos(lane), sin = Math.sin(lane);
        Vec3 v=KiteFlight.step(offset,getDeltaMovement(),motion,windX*cos-windZ*sin,windX*sin+windZ*cos,LINE);
        setDeltaMovement(v); move(MoverType.SELF,v);
        if (verticalCollision) setDeltaMovement(getDeltaMovement().multiply(.7,0,.7));
        Vec3 facing=tie.subtract(position());
        if (facing.horizontalDistanceSqr() > .09) {
            float heading = (float)Math.toDegrees(Math.atan2(facing.x, facing.z));
            setYRot(getYRot() + Math.clamp(net.minecraft.util.Mth.wrapDegrees(heading-getYRot()), -16F, 16F));
        }
    }
    @Override protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput t) {
        t.store("KiteItem", ItemStack.CODEC, modelStack());
        if(holderUuid!=null)t.store("Holder",net.minecraft.core.UUIDUtil.CODEC,holderUuid);
        entityData.get(FENCE).ifPresent(pos -> t.putLong("Fence",pos.asLong()));
        t.putBoolean("Held",held);
        if(previousAnchor!=null)t.putLong("LastAnchor",BlockPos.containing(previousAnchor).asLong());
    }
    @Override protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput t) {
        t.read("KiteItem", ItemStack.CODEC)
            .filter(stack -> stack.is(ModItems.KITE.get())).ifPresent(this::setModelStack);
        holderUuid=t.read("Holder",net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        entityData.set(FENCE,t.getLong("Fence").map(BlockPos::of));
        held=t.getBooleanOr("Held",false);
        previousAnchor=t.getLong("LastAnchor").map(BlockPos::of).map(Vec3::atCenterOf).orElse(position());
    }
}
