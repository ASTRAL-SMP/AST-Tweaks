package com.astral.asttweaks.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;

/**
 * アイテムスタックの分類と付加データの読み取り。1.20.1 以前はアイテムのクラスと NBT で判定する。
 */
public final class Stacks {
    private Stacks() {}

    /** 剣か斧 */
    public static boolean isWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof SwordItem || item instanceof AxeItem;
    }

    /** 剣と斧を除く道具 */
    public static boolean isTool(ItemStack stack) {
        return stack.getItem() instanceof TieredItem && !isWeapon(stack);
    }

    public static boolean isArmor(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem;
    }

    /** 付加データ（NBT）を文字列にしたもの。無ければ空文字 */
    public static String dataKey(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().toString() : "";
    }

    /** シュルカーボックスの中身（空でないスタックのコピー） */
    public static List<ItemStack> containerContents(ItemStack stack) {
        CompoundTag blockEntityTag = stack.getTagElement("BlockEntityTag");
        if (blockEntityTag == null || !blockEntityTag.contains("Items", Tag.TAG_LIST)) {
            return Collections.emptyList();
        }
        List<ItemStack> result = new ArrayList<>();
        ListTag items = blockEntityTag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            ItemStack contentStack = ItemStack.of(items.getCompound(i));
            if (!contentStack.isEmpty()) {
                result.add(contentStack);
            }
        }
        return result;
    }
}
