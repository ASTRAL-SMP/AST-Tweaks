package com.astral.asttweaks.feature.voidtrade.gui;

import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.EditBox;

/**
 * Void Trade の画面で使う、1.20.2 で変わったウィジェット API の差を吸収する。
 */
final class VoidTradeGuiCompat {
    private VoidTradeGuiCompat() {}

    /** リストを left に置き、画面側の背景を隠さないようにリスト自身の背景を消す */
    static void placeList(AbstractSelectionList<?> list, int left) {
        list.setLeftPos(left);
        list.setRenderBackground(false);
        list.setRenderTopAndBottom(false);
    }

    /** カーソルの点滅を進める */
    static void tickFields(EditBox... fields) {
        for (EditBox field : fields) {
            field.tick();
        }
    }
}
