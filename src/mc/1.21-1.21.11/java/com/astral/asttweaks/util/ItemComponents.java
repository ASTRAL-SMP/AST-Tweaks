package com.astral.asttweaks.util;

import java.util.ArrayList;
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
        List<ItemStack> copies = new ArrayList<>();
        contents.nonEmptyItemsCopy().forEach(copies::add);
        return copies;
    }

    /** 26.1 より前はアイテムの生成時にコンポーネントが決まる */
    static boolean bound(Item item) {
        return true;
    }
}
