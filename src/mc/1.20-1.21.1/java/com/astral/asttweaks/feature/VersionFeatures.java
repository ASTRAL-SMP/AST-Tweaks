package com.astral.asttweaks.feature;

import com.astral.asttweaks.config.ModConfig;
import com.astral.asttweaks.feature.voidtrade.VoidTradeConfigEntries;
import com.astral.asttweaks.feature.voidtrade.VoidTradeFeature;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;

/**
 * 一部の Minecraft バージョンにしか無い機能の登録と設定画面への追加。
 * 1.20〜1.21.1: Void Trade（1.21.1 以前）。
 */
public final class VersionFeatures {
    private VersionFeatures() {}

    public static void register(FeatureManager manager) {
        manager.registerFeature(new VoidTradeFeature());
    }

    /** renderFix は設定画面の「描画修正」カテゴリ。それ以外のカテゴリは builder から作る */
    public static void addConfigEntries(ConfigBuilder builder, ConfigEntryBuilder entryBuilder,
                                        ConfigCategory renderFix, ModConfig config) {
        VoidTradeConfigEntries.add(builder, entryBuilder, config);
    }
}
