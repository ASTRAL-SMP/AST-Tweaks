package com.astral.asttweaks.feature;

import com.astral.asttweaks.config.ModConfig;
import com.astral.asttweaks.feature.nvidiumchunkfix.NvidiumChunkFixConfigEntries;
import com.astral.asttweaks.feature.nvidiumchunkfix.NvidiumChunkFixFeature;
import com.astral.asttweaks.feature.voidtrade.VoidTradeConfigEntries;
import com.astral.asttweaks.feature.voidtrade.VoidTradeFeature;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;

/**
 * 一部の Minecraft バージョンにしか無い機能の登録と設定画面への追加。
 * 1.19: Void Trade（1.20.1 以前）と Nvidium Chunk Fix（1.19.4 のみ）。
 */
public final class VersionFeatures {
    private VersionFeatures() {}

    public static void register(FeatureManager manager) {
        manager.registerFeature(new VoidTradeFeature());
        manager.registerFeature(new NvidiumChunkFixFeature());
    }

    /** renderFix は設定画面の「描画修正」カテゴリ。それ以外のカテゴリは builder から作る */
    public static void addConfigEntries(ConfigBuilder builder, ConfigEntryBuilder entryBuilder,
                                        ConfigCategory renderFix, ModConfig config) {
        NvidiumChunkFixConfigEntries.add(renderFix, entryBuilder, config);
        VoidTradeConfigEntries.add(builder, entryBuilder, config);
    }
}
