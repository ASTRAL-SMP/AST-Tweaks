package com.astral.asttweaks.feature;

import com.astral.asttweaks.config.ModConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;

/**
 * 一部の Minecraft バージョンにしか無い機能の登録と設定画面への追加。
 * 1.21.4 以降: 該当する機能は無い。
 */
public final class VersionFeatures {
    private VersionFeatures() {}

    public static void register(FeatureManager manager) {
    }

    /** renderFix は設定画面の「描画修正」カテゴリ。それ以外のカテゴリは builder から作る */
    public static void addConfigEntries(ConfigBuilder builder, ConfigEntryBuilder entryBuilder,
                                        ConfigCategory renderFix, ModConfig config) {
    }
}
