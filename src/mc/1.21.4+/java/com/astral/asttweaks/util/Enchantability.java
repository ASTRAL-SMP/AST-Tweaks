package com.astral.asttweaks.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantable;

/**
 * エンチャント適性の読み取り。1.21.2 でアイテムのメソッドからデータコンポーネント（Enchantable）に移った。
 */
final class Enchantability {
    private Enchantability() {}

    static int of(ItemStack stack) {
        Enchantable enchantable = stack.get(DataComponents.ENCHANTABLE);
        return enchantable != null ? enchantable.value() : 0;
    }
}
