package com.astral.asttweaks.util;

import java.util.concurrent.Executor;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.Commands;
import net.minecraft.server.WorldLoader;

/**
 * VanillaItemData がバニラのデータパックを読むときの、バージョンで違う呼び出し。
 */
final class VanillaLoad {
    private VanillaLoad() {}

    /** 画面を切り替えて、次のフレームを待たずに描く */
    static void showNow(Minecraft minecraft, Screen screen) {
        minecraft.forceSetScreen(screen);
    }

    static WorldLoader.InitConfig initConfig(WorldLoader.PackConfig packs) {
        // 2 は関数の権限レベル（ゲームマスター）
        return new WorldLoader.InitConfig(packs, Commands.CommandSelection.INTEGRATED, 2);
    }

    static Executor backgroundExecutor() {
        return Util.backgroundExecutor();
    }
}
