package com.astral.asttweaks.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * エンチャント判定のバージョン差分を吸収する。
 * 1.21 からエンチャントはレジストリキー（Holder）で扱う。
 */
public final class Enchants {
    private Enchants() {}

    public static boolean has(ItemStack stack, Enchantment enchantment) {
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack) > 0;
    }

    /** 砥石で外せる（呪い以外の）エンチャントがあるか */
    public static boolean hasRemovable(ItemStack stack) {
        for (Enchantment enchantment : EnchantmentHelper.getEnchantments(stack).keySet()) {
            if (!enchantment.isCurse()) return true;
        }
        return false;
    }

    /** エンチャント適性（エンチャントテーブルでの付きやすさ） */
    public static int enchantability(ItemStack stack) {
        return stack.getItem().getEnchantmentValue();
    }
}
