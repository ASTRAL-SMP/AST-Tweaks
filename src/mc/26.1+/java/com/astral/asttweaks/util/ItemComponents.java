package com.astral.asttweaks.util;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * データコンポーネントまわりで 26.1 に変わった API。Stacks と VanillaItemData から呼ぶ。
 */
final class ItemComponents {
    private ItemComponents() {}

    /** 空でないスタックのコピー */
    static List<ItemStack> nonEmptyCopies(ItemContainerContents contents) {
        return contents.nonEmptyItemCopyStream().toList();
    }

    static boolean bound(Item item) {
        return item.builtInRegistryHolder().areComponentsBound();
    }
}
