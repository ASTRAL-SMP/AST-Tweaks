package com.astral.asttweaks.util.gui;

import net.minecraft.client.gui.components.AbstractWidget;

/**
 * ウィジェットの表示切り替え（26.4 で visible が protected になった）。
 */
public final class Widgets {
    private Widgets() {}

    public static void setVisible(AbstractWidget widget, boolean visible) {
        widget.setVisible(visible);
    }
}
