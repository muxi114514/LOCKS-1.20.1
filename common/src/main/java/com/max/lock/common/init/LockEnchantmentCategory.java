package com.max.lock.common.init;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/** The enchantment category of the lock enchantments. */
public final class LockEnchantmentCategory {
    private LockEnchantmentCategory() {
    }

    @ExpectPlatform
    public static EnchantmentCategory lock() {
        throw new AssertionError("未实现平台方法");
    }
}
