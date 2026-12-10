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
 * 26.2 で置き場所が変わったもの（画面、HUD、チャット、チャンク再構築）は ClientParts にある。
 */
public final class McClient {
    private McClient() {}

    public static Screen screen() {
        return ClientParts.screen();
    }

    public static void setScreen(Screen screen) {
        ClientParts.setScreen(screen);
    }

    public static boolean isHudHidden() {
        return ClientParts.isHudHidden();
    }

    /** F3 のデバッグ表示が出ているか */
    public static boolean isDebugOverlayVisible() {
        return Minecraft.getInstance().debugEntries.isOverlayVisible();
    }

    public static ChatComponent chat() {
        return ClientParts.chat();
    }

    /** チャット欄にクライアント側だけのメッセージを出す */
    public static void systemMessage(Component message) {
        chat().addClientSystemMessage(message);
    }

    /** 全チャンクの再構築を要求する */
    public static void reloadLevelRenderer() {
        ClientParts.reloadLevelRenderer();
    }

    /** アクションバー（ホットバー上）にメッセージを出す */
    public static void overlay(Player player, Component message) {
        player.sendOverlayMessage(message);
    }

    public static int selectedSlot(Inventory inventory) {
        return inventory.getSelectedSlot();
    }

    public static void setSelectedSlot(Inventory inventory, int slot) {
        inventory.setSelectedSlot(slot);
    }

    public static void moveCursorToStart(EditBox field) {
        field.moveCursorToStart(false);
    }
}
