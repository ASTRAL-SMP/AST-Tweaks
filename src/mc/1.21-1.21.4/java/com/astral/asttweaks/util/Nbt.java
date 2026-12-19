package com.astral.asttweaks.util;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;

/**
 * NBT の読み書き。1.21.5 で値の取り出しが Optional / 既定値つきの形に変わった。
 */
public final class Nbt {
    private Nbt() {}

    public static CompoundTag parse(String text) throws CommandSyntaxException {
        return TagParser.parseTag(text);
    }

    /** key の複合タグ。無ければ空のタグ */
    public static CompoundTag compound(CompoundTag tag, String key) {
        return tag.getCompound(key);
    }

    public static String string(CompoundTag tag, String key, String fallback) {
        return tag.contains(key, Tag.TAG_STRING) ? tag.getString(key) : fallback;
    }

    public static Set<String> keys(CompoundTag tag) {
        return tag.getAllKeys();
    }

    /** 今のバージョンのデータバージョン */
    public static int dataVersion() {
        return SharedConstants.getCurrentVersion().getDataVersion().getVersion();
    }
}
