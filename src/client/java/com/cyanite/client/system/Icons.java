package com.cyanite.client.system;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Item stacks for menu icons. Items only get their data once you've joined a world, and making a stack before
 * then crashes, so until then these are empty.
 */
public final class Icons {
    private static final Map<Object, ItemStack> CACHE = new HashMap<>();

    private Icons() {
    }

    public static boolean ready(ItemLike item) {
        return item.asItem().builtInRegistryHolder().areComponentsBound();
    }

    public static ItemStack of(ItemLike item) {
        return of(item.asItem(), item, () -> new ItemStack(item));
    }

    /** A stack that needs more than the item: made once, under {@code key}. */
    public static ItemStack of(Object key, ItemLike item, Supplier<ItemStack> make) {
        if (!ready(item)) return ItemStack.EMPTY;
        return CACHE.computeIfAbsent(key, k -> make.get());
    }
}
