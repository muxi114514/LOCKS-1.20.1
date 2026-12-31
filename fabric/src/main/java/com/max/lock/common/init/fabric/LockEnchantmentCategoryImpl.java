package com.max.lock.common.init.fabric;

import net.minecraft.world.item.enchantment.EnchantmentCategory;

public final class LockEnchantmentCategoryImpl {
    private LockEnchantmentCategoryImpl() {
    }

    // Fabric can't add enchantment categories, so this stays the category used before
    public static EnchantmentCategory lock() {
        return EnchantmentCategory.WEAPON;
    }
}
