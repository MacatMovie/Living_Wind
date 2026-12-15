package com.macatmovie.livingwind.balloon;

import com.macatmovie.livingwind.block.entity.BalloonBunchEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import java.util.Arrays;

/** Sparse server-side pockets. NeoForge persists the holder data with the entity or block entity. */
public final class ConfettiData {
    private static final String KEY = "livingwind:confetti";
    public static final int CAPACITY = 8;
    public static final int MAX_VALUES = CAPACITY * PaperPalette.LIMIT;
    private static final int[] EMPTY = {};
    private ConfettiData() {}

    private static CompoundTag data(Object owner) {
        return owner instanceof BalloonBunchEntity block ? block.getPersistentData() : ((Entity)owner).getPersistentData();
    }

    public static CompoundTag pockets(Object owner) {
        CompoundTag tag = data(owner);
        return tag.contains(KEY) ? tag.getCompound(KEY) : null;
    }

    static void set(Object owner, CompoundTag pockets) {
        if (pockets == null || pockets.isEmpty()) data(owner).remove(KEY);
        else data(owner).put(KEY, pockets);
    }

    private static int[] read(CompoundTag tag, String key) {
        if (tag == null || !tag.contains(key)) return EMPTY;
        int[] values = tag.getIntArray(key);
        return values.length <= MAX_VALUES ? values : Arrays.copyOf(values, MAX_VALUES);
    }

    public static int[] read(ItemStack stack) {
        CustomData tag = stack.get(DataComponents.CUSTOM_DATA);
        return tag == null ? EMPTY : read(tag.copyTag(), KEY);
    }

    public static void write(ItemStack stack, int[] colors) {
        if (colors.length > 0) CustomData.update(DataComponents.CUSTOM_DATA, stack,
                tag -> tag.putIntArray(KEY, Arrays.copyOf(colors, Math.min(colors.length, MAX_VALUES))));
    }

    public static int[] at(Object owner, int index) {
        return read(pockets(owner), Integer.toString(index));
    }

    public static void add(Object owner, int index, int[] colors) {
        if (colors.length == 0) return;
        CompoundTag pockets = pockets(owner);
        if (pockets == null) pockets = new CompoundTag();
        pockets.putIntArray(Integer.toString(index), colors);
        set(owner, pockets);
    }

    static CompoundTag single(Object owner, int index) {
        int[] colors = at(owner, index);
        if (colors.length == 0) return null;
        CompoundTag result = new CompoundTag();
        result.putIntArray("0", colors);
        return result;
    }

    static void remap(Object owner, int[] sources) {
        CompoundTag old = pockets(owner);
        CompoundTag next = new CompoundTag();
        for (int i = 0; i < sources.length; i++) {
            var entry = old.get(Integer.toString(sources[i]));
            if (entry != null) next.put(Integer.toString(i), entry);
        }
        set(owner, next);
    }
}
