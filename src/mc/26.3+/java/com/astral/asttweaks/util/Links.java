package com.astral.asttweaks.util;

import com.mojang.blaze3d.Blaze3D;
import java.net.URI;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;

/**
 * 外部リンクを開く。
 */
public final class Links {
    private Links() {}

    /** バニラの確認画面を出し、承諾されたら URL をブラウザで開く。どちらを選んでも returnTo に戻る */
    public static void confirmAndOpen(String url, Screen returnTo) {
        // 26.3 で URL を開く処理が Blaze3D に移り、ConfirmLinkScreen も URI を受け取るようになった
        URI uri = URI.create(url);
        McClient.setScreen(new ConfirmLinkScreen(confirmed -> {
            if (confirmed) {
                Blaze3D.openUri(uri);
            }
            McClient.setScreen(returnTo);
        }, uri, true));
    }
}
