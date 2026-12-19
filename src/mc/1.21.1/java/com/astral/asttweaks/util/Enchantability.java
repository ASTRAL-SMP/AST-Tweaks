package com.astral.asttweaks.util;

import net.minecraft.world.item.ItemStack;

/**
 * エンチャント適性の読み取り。1.21.2 でアイテムのメソッドからデータコンポーネント（Enchantable）に移った。
 */
final class Enchantability {
    private Enchantability() {}

    static int of(ItemStack stack) {
        return stack.getItem().getEnchantmentValue();
    }
}
