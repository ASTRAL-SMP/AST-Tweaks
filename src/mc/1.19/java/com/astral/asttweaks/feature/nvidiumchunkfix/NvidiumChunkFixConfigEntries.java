package com.astral.asttweaks.feature.nvidiumchunkfix;

import com.astral.asttweaks.ASTTweaks;
import com.astral.asttweaks.config.ModConfig;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.network.chat.Component;

/**
 * 設定画面の Nvidium Chunk Fix サブカテゴリ（Nvidium が破棄した地形の再ビルド、1.19.4 のみ）。
 */
public final class NvidiumChunkFixConfigEntries {
    private NvidiumChunkFixConfigEntries() {}

    public static void add(ConfigCategory renderFix, ConfigEntryBuilder entryBuilder, ModConfig config) {
        SubCategoryBuilder nvidiumChunkFixSub = entryBuilder.startSubCategory(
                Component.translatable("config." + ASTTweaks.MOD_ID + ".category.nvidiumchunkfix"))
                .setExpanded(true);

        nvidiumChunkFixSub.add(entryBuilder
                .startBooleanToggle(
                        Component.translatable("config." + ASTTweaks.MOD_ID + ".nvidiumchunkfix.enabled"),
                        config.nvidiumChunkFixEnabled)
                .setDefaultValue(false)
                .setTooltip(Component.translatable("config." + ASTTweaks.MOD_ID + ".nvidiumchunkfix.enabled.tooltip"))
                .setSaveConsumer(value -> config.nvidiumChunkFixEnabled = value)
                .build());

        renderFix.addEntry(nvidiumChunkFixSub.build());
    }
}
