package com.max.lock.common.init.forge;

import com.max.lock.common.item.LockItem;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public final class LockEnchantmentCategoryImpl {
    // own category, so the lock enchantments don't show up for weapons
    private static final EnchantmentCategory LOCK = EnchantmentCategory.create("LOCK", item -> item instanceof LockItem);

    private LockEnchantmentCategoryImpl() {
    }

    public static EnchantmentCategory lock() {
        return LOCK;
    }
}
