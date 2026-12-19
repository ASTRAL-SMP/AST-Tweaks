package com.astral.asttweaks.feature.voidtrade.gui;

import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.EditBox;

/**
 * Void Trade の画面で使う、1.20.2 で変わったウィジェット API の差を吸収する。
 */
final class VoidTradeGuiCompat {
    private VoidTradeGuiCompat() {}

    /** リストを left に置く。背景は 1.20.5 から半透明になったので、そのまま描かせる */
    static void placeList(AbstractSelectionList<?> list, int left) {
        list.setX(left);
    }

    /** 1.20.2 からカーソルの点滅は時刻で決まるので、何もしない */
    static void tickFields(EditBox... fields) {
    }
}
