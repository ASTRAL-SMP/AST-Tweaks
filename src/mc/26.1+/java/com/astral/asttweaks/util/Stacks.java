package com.astral.asttweaks.util;

import java.util.List;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * アイテムスタックの分類と付加データの読み取り。26.1 以降はアイテムタグとデータコンポーネントで判定する。
 */
public final class Stacks {
    private Stacks() {}

    /** 剣か斧 */
    public static boolean isWeapon(ItemStack stack) {
        return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES);
    }

    /** 剣と斧を除く道具 */
    public static boolean isTool(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES);
    }

    public static boolean isArmor(ItemStack stack) {
        return stack.is(ItemTags.HEAD_ARMOR) || stack.is(ItemTags.CHEST_ARMOR)
                || stack.is(ItemTags.LEG_ARMOR) || stack.is(ItemTags.FOOT_ARMOR);
    }

    /** 付加データ（コンポーネントの差分）を文字列にしたもの。無ければ空文字 */
    public static String dataKey(ItemStack stack) {
        DataComponentPatch patch = stack.getComponentsPatch();
        return patch.isEmpty() ? "" : patch.toString();
    }

    /** シュルカーボックスの中身（空でないスタックのコピー） */
    public static List<ItemStack> containerContents(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .nonEmptyItemCopyStream().toList();
    }
}
