package com.astral.asttweaks.config;

import com.astral.asttweaks.feature.voidtrade.VoidTradePreset;
import com.astral.asttweaks.feature.voidtrade.VoidTradeStep;
import com.astral.asttweaks.util.KeyCombo;
import java.util.ArrayList;
import java.util.List;

/**
 * 一部の Minecraft バージョンにしか無い機能の設定項目。ModConfig がこれを継承するので、
 * ModConfig のフィールドとして読み書きでき、同じ asttweaks.json に保存される。
 */
public abstract class VersionSpecificConfig {
    // Nvidium Chunk Fix (Nvidium が VRAM 上限で破棄したリージョンが描画されないまま残る問題の修正、1.19.4 のみ)
    public boolean nvidiumChunkFixEnabled = false;

    // Void Trade (座標指定のワークフローをループ実行してボイドトレードを自動化)
    public boolean voidTradeEnabled = false;
    public int voidTradeLoopCount = 0;                      // 0 = 停止するまで無限ループ
    public int voidTradeStepTimeoutSeconds = 120;           // 移動・取引画面待ち等のタイムアウト
    public int voidTradeExtraWaitTicks = 0;                 // 待機ステップに一律で足す tick 数（ラグ対策）
    public List<VoidTradeStep> voidTradeSteps = new ArrayList<>();
    public List<VoidTradePreset> voidTradePresets = new ArrayList<>();
    public KeyCombo voidTradeToggleKey = new KeyCombo(-1, -1);

    /** 読み込んだ設定から、このクラスの項目を写す */
    protected void loadVersionSpecific(VersionSpecificConfig loaded) {
        this.nvidiumChunkFixEnabled = loaded.nvidiumChunkFixEnabled;
        this.voidTradeEnabled = loaded.voidTradeEnabled;
        this.voidTradeLoopCount = Math.max(0, loaded.voidTradeLoopCount);
        this.voidTradeExtraWaitTicks = Math.max(0, loaded.voidTradeExtraWaitTicks);
        if (loaded.voidTradeStepTimeoutSeconds > 0) {
            this.voidTradeStepTimeoutSeconds = loaded.voidTradeStepTimeoutSeconds;
        }
        if (loaded.voidTradeSteps != null) {
            this.voidTradeSteps = sanitizeSteps(loaded.voidTradeSteps);
        }
        if (loaded.voidTradePresets != null) {
            this.voidTradePresets = new ArrayList<>();
            for (VoidTradePreset preset : loaded.voidTradePresets) {
                if (preset != null && preset.name != null && preset.steps != null) {
                    preset.steps = sanitizeSteps(preset.steps);
                    this.voidTradePresets.add(preset);
                }
            }
        }
        if (loaded.voidTradeToggleKey != null) {
            this.voidTradeToggleKey.copyFrom(loaded.voidTradeToggleKey);
        }
    }

    /**
     * 未知の種別（新しい版で保存された設定など）は Gson が null にするので捨て、欠けた値を補う。
     */
    private static List<VoidTradeStep> sanitizeSteps(List<VoidTradeStep> steps) {
        List<VoidTradeStep> result = new ArrayList<>();
        for (VoidTradeStep step : steps) {
            if (step != null && step.sanitize()) {
                result.add(step);
            }
        }
        return result;
    }
}
