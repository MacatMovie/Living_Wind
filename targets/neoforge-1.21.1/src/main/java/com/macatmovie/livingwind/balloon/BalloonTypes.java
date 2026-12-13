package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.LivingWind;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.*;

public final class BalloonTypes {
    private static final DeferredRegister<AttachmentType<?>> DATA = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LivingWind.MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, LivingWind.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "livingwind_balloons");
    public static final java.util.Set<Mob> clientMobBunches =
        java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private static final net.neoforged.neoforge.attachment.AttachmentSyncHandler<int[]> SYNC =
        new net.neoforged.neoforge.attachment.AttachmentSyncHandler<>() {
            public int[] read(net.neoforged.neoforge.attachment.IAttachmentHolder owner, net.minecraft.network.RegistryFriendlyByteBuf buf, int[] previous) {
                int[] data = buf.readVarIntArray(BalloonIds.LIMIT);
                if (owner instanceof Mob mob) clientMobBunches.add(mob);
                return data;
            }
            public void write(net.minecraft.network.RegistryFriendlyByteBuf buf, int[] colors, boolean initial) {
                buf.writeVarIntArray(colors);
            }
        };
    public static final Supplier<AttachmentType<int[]>> COLORS = DATA.register("mob_balloons", () ->
        AttachmentType.builder(() -> new int[0]).serialize(Codec.INT_STREAM.xmap(s -> BalloonIds.restore(s.limit(BalloonIds.LIMIT).toArray()), Arrays::stream)).sync(SYNC).build());
    public static final Supplier<EntityType<com.macatmovie.livingwind.kite.KiteEntity>> KITE = ENTITIES.register("kite", () ->
        EntityType.Builder.<com.macatmovie.livingwind.kite.KiteEntity>of(com.macatmovie.livingwind.kite.KiteEntity::new, MobCategory.MISC)
            .sized(.65F,.8F).clientTrackingRange(8).updateInterval(2).build("livingwind:kite"));
    public static final Supplier<EntityType<LooseBalloons>> LOOSE = ENTITIES.register("loose_balloons", () ->
        EntityType.Builder.<LooseBalloons>of(LooseBalloons::new, MobCategory.MISC).sized(.45F, .55F)
            .clientTrackingRange(8).updateInterval(3).build("livingwind:loose_balloons"));
    public static final Supplier<SoundEvent> POP = sound("balloon_pop"), BUMP = sound("balloon_bump");
    private static Supplier<SoundEvent> sound(String id) {
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("livingwind_balloons", id)));
    }
    public static void register(IEventBus bus) { DATA.register(bus); ENTITIES.register(bus); SOUNDS.register(bus); }
    private BalloonTypes() {}
}
