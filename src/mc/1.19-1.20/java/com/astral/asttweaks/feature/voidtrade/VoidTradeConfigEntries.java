package com.astral.asttweaks.feature.voidtrade;

import com.astral.asttweaks.ASTTweaks;
import com.astral.asttweaks.config.KeyComboEntry;
import com.astral.asttweaks.config.ModConfig;
import com.astral.asttweaks.feature.autoeat.gui.ButtonEntry;
import com.astral.asttweaks.feature.voidtrade.gui.VoidTradeWorkflowScreen;
import com.astral.asttweaks.util.KeyCombo;
import com.astral.asttweaks.util.McClient;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

/**
 * 設定画面の Void Trade カテゴリ（座標指定ワークフローのループ実行、1.20.1 以前のみ）。
 */
public final class VoidTradeConfigEntries {
    private VoidTradeConfigEntries() {}

    public static void add(ConfigBuilder builder, ConfigEntryBuilder entryBuilder, ModConfig config) {
        ConfigCategory voidTrade = builder.getOrCreateCategory(
                Component.translatable("config." + ASTTweaks.MOD_ID + ".category.voidtrade"));

        voidTrade.addEntry(entryBuilder
                .startBooleanToggle(
                        Component.translatable("config." + ASTTweaks.MOD_ID + ".voidtrade.enabled"),
                        config.voidTradeEnabled)
                .setDefaultValue(false)
                .setTooltip(Component.translatable("config." + ASTTweaks.MOD_ID + ".voidtrade.enabled.tooltip"))
                .setSaveConsumer(value -> config.voidTradeEnabled = value)
                .build());

        voidTrade.addEntry(entryBuilder
                .startIntField(
                        Component.translatable("config." + ASTTweaks.MOD_ID + ".voidtrade.loopCount"),
                        config.voidTradeLoopCount)
                .setMin(0).setMax(100000)
                .setDefaultValue(0)
                .setTooltip(Component.translatable("config." + ASTTweaks.MOD_ID + ".voidtrade.loopCount.tooltip"))
                .setSaveConsumer(value -> config.voidTradeLoopCount = value)
                .build());

        voidTrade.addEntry(entryBuilder
                .startIntField(
                        Component.translatable("config." + ASTTweaks.MOD_ID + ".voidtrade.stepTimeout"),
                        config.voidTradeStepTimeoutSeconds)
                .setMin(5).setMax(3600)
                .setDefaultValue(120)
                .setTooltip(Component.translatable("config." + ASTTweaks.MOD_ID + ".voidtrade.stepTimeout.tooltip"))
                .setSaveConsumer(value -> config.voidTradeStepTimeoutSeconds = value)
                .build());

        voidTrade.addEntry(entryBuilder
                .startIntField(
                        Component.translatable("config." + ASTTweaks.MOD_ID + ".voidtrade.extraWait"),
                        config.voidTradeExtraWaitTicks)
                .setMin(0).setMax(1200)
                .setDefaultValue(0)
                .setTooltip(Component.translatable("config." + ASTTweaks.MOD_ID + ".voidtrade.extraWait.tooltip"))
                .setSaveConsumer(value -> config.voidTradeExtraWaitTicks = value)
                .build());

        voidTrade.addEntry(new ButtonEntry(
                Component.translatable("config." + ASTTweaks.MOD_ID + ".voidtrade.workflow.button"),
                button -> McClient.setScreen(new VoidTradeWorkflowScreen(McClient.screen()))
        ));

        voidTrade.addEntry(new KeyComboEntry(
                Component.translatable("config." + ASTTweaks.MOD_ID + ".keybind.voidTradeToggle"),
                config.voidTradeToggleKey,
                new KeyCombo(-1, -1),
                combo -> config.voidTradeToggleKey.copyFrom(combo)));
    }
}
