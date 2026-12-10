package com.astral.asttweaks.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

/**
 * Minecraft クライアント API のバージョン差分を吸収する。
 */
public final class McClient {
    private McClient() {}

    public static Screen screen() {
        return Minecraft.getInstance().screen;
    }

    public static void setScreen(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }

    public static boolean isHudHidden() {
        return Minecraft.getInstance().options.hideGui;
    }

    /** F3 のデバッグ表示が出ているか */
    public static boolean isDebugOverlayVisible() {
        return Minecraft.getInstance().options.renderDebug;
    }

    public static ChatComponent chat() {
        return Minecraft.getInstance().gui.getChat();
    }

    /** チャット欄にクライアント側だけのメッセージを出す */
    public static void systemMessage(Component message) {
        chat().addMessage(message);
    }

    /** 全チャンクの再構築を要求する */
    public static void reloadLevelRenderer() {
        Minecraft.getInstance().levelRenderer.allChanged();
    }

    /** アクションバー（ホットバー上）にメッセージを出す */
    public static void overlay(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    public static int selectedSlot(Inventory inventory) {
        return inventory.selected;
    }

    public static void setSelectedSlot(Inventory inventory, int slot) {
        inventory.selected = slot;
    }

    public static void moveCursorToStart(EditBox field) {
        field.moveCursorToStart();
    }
}
