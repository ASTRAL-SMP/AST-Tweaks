package com.astral.asttweaks.util;

import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Util;

/**
 * 外部リンクを開く。
 */
public final class Links {
    private Links() {}

    /** バニラの確認画面を出し、承諾されたら URL をブラウザで開く。どちらを選んでも returnTo に戻る */
    public static void confirmAndOpen(String url, Screen returnTo) {
        McClient.setScreen(new ConfirmLinkScreen(confirmed -> {
            if (confirmed) {
                Util.getPlatform().openUri(url);
            }
            McClient.setScreen(returnTo);
        }, url, true));
    }
}
