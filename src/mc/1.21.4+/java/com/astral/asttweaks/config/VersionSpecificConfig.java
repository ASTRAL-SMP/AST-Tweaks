package com.astral.asttweaks.config;

/**
 * 一部の Minecraft バージョンにしか無い機能の設定項目。ModConfig がこれを継承する。
 * 1.21.4 以降には該当する機能（Void Trade、Nvidium Chunk Fix）が無いので空。
 */
public abstract class VersionSpecificConfig {
    /** 読み込んだ設定から、このクラスの項目を写す */
    protected void loadVersionSpecific(VersionSpecificConfig loaded) {
    }
}
