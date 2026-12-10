package com.astral.asttweaks.feature.autorestock;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;

/**
 * 設定に保存するアイテムの付加データ（AutoRestockEntry.nbt）の読み書き。
 * 1.20.1 以前はアイテムの NBT をそのまま文字列にする。
 */
final class AutoRestockItemData {
    private AutoRestockItemData() {}

    /** stack の付加データ（耐久値を除く）を保存用の文字列にする。無ければ空文字 */
    static String encode(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        if (nbt == null) {
            return "";
        }
        CompoundTag normalized = nbt.copy();
        normalized.remove(ItemStack.TAG_DAMAGE);
        return normalized.isEmpty() ? "" : normalized.toString();
    }

    /** 保存した文字列を stack に適用する。解釈できなければ false */
    static boolean apply(ItemStack stack, String data) {
        try {
            stack.setTag(TagParser.parseTag(data));
            return true;
        } catch (CommandSyntaxException e) {
            return false;
        }
    }

    /** 保存済みのエントリを今の形式に直す。変更があれば true（この版では直すものが無い） */
    static boolean upgrade(List<AutoRestockEntry> entries) {
        return false;
    }
}
