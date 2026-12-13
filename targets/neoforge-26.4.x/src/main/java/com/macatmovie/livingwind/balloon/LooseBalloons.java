package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.api.WindApi;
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
public final class LooseBalloons extends Entity {
    private static final EntityDataAccessor<net.minecraft.world.item.ItemStack> CONTENTS = SynchedEntityData.defineId(LooseBalloons.class, EntityDataSerializers.ITEM_STACK);
    private int[] colors = new int[0];
    private static final EntityDataAccessor<Boolean> TIED = SynchedEntityData.defineId(LooseBalloons.class, EntityDataSerializers.BOOLEAN);
    public boolean tied() { return entityData.get(TIED); }
    private java.util.UUID holder;
    private int missingTicks;
    private double driftX, driftZ;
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
            if (!player.isCreative()) stack.shrink(1);
            level.playSound(null,mob.blockPosition(),net.minecraft.sounds.SoundEvents.LEAD_TIED,SoundSource.PLAYERS,.55F,1F);
        } else {
            if (group==null || group.colors.length==0) return InteractionResult.PASS;
            int last=group.colors.length-1;
            if (!release(level,tie,new int[]{group.colors[last]})) return InteractionResult.FAIL;
            group.colors(BalloonIds.without(group.colors,last));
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
    @Override protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput tag) { tag.putIntArray("Colors", colors); if(holder!=null) tag.store("Holder",net.minecraft.core.UUIDUtil.CODEC,holder); }
    @Override protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput tag) { holder=tag.read("Holder",net.minecraft.core.UUIDUtil.CODEC).orElse(null); colors(tag.getIntArray("Colors").orElseGet(()->new int[0])); }

    public static boolean release(ServerLevel level, Vec3 tie, int[] colors) {
        if (colors.length == 0) return false;
        var entity = new LooseBalloons(BalloonTypes.LOOSE.get(), level);
        entity.setPos(tie);
        entity.colors(colors);
        return level.addFreshEntity(entity);
    }

    @Override public boolean hurtServer(ServerLevel level,net.minecraft.world.damagesource.DamageSource source,float amount) {
        if(colors.length==0)return false;
        BalloonBurst.send(level, this, colors.length - 1, colors[colors.length - 1], position().add(0, 1.3, 0));
        colors(BalloonIds.without(colors,colors.length-1));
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
        if (tickCount == 1 || tickCount % 8 == 0) {
            var wind = WindApi.getAt(level, blockPosition());
            double scale = .11 / (1 + Math.max(0, wind.strength()));
            driftX = wind.windX() * scale;
            driftZ = wind.windZ() * scale;
        }
        Vec3 v = getDeltaMovement().lerp(new Vec3(driftX, .105, driftZ), .16);
        setDeltaMovement(v);
        move(MoverType.SELF, v);
        if (verticalCollision || atPopHeight()) popBunch(level);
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
