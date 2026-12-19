package com.astral.asttweaks.util;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * チャット欄とアクションバーへの表示（26.1 でメソッドが分かれた）。McClient から呼ぶ。
 */
final class Messages {
    private Messages() {}

    static void system(Component message) {
        McClient.chat().addMessage(message);
    }

    static void overlay(Player player, Component message) {
        player.displayClientMessage(message, true);
    }
}
