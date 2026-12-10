package com.astral.asttweaks.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;

/**
 * エンチャント判定のバージョン差分を吸収する。
 * 1.21 からエンチャントはレジストリキー（Holder）で扱う。
 */
public final class Enchants {
    private Enchants() {}

    public static boolean has(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        for (Holder<Enchantment> holder : stack.getEnchantments().keySet()) {
            if (holder.is(enchantment)) return true;
        }
        return false;
    }

    /** 砥石で外せる（呪い以外の）エンチャントがあるか */
    public static boolean hasRemovable(ItemStack stack) {
        for (Holder<Enchantment> holder : EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet()) {
            if (!holder.is(EnchantmentTags.CURSE)) return true;
        }
        return false;
    }

    /** エンチャント適性（エンチャントテーブルでの付きやすさ） */
    public static int enchantability(ItemStack stack) {
        Enchantable enchantable = stack.get(DataComponents.ENCHANTABLE);
        return enchantable != null ? enchantable.value() : 0;
    }
}
