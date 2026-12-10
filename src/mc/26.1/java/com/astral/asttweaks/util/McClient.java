package com.astral.asttweaks.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

/**
 * Minecraft クライアント API のバージョン差分を吸収する。
 * 26.2 で画面管理が Minecraft から Gui に、HUD の表示状態とチャットが Hud に移った。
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

    public static ChatComponent chat() {
        return Minecraft.getInstance().gui.getChat();
    }

    /** 全チャンクの再構築を要求する */
    public static void reloadLevelRenderer() {
        Minecraft.getInstance().levelRenderer.allChanged();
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
}
