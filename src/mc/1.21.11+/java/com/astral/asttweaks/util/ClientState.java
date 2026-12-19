package com.astral.asttweaks.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;

/**
 * 1.21.5 以降で読み書きの仕方が変わったクライアントの状態（F3 表示、選択中のホットバースロット）。McClient から呼ぶ。
 */
final class ClientState {
    private ClientState() {}

    static boolean isDebugOverlayVisible() {
        return Minecraft.getInstance().debugEntries.isOverlayVisible();
    }

    static int selectedSlot(Inventory inventory) {
        return inventory.getSelectedSlot();
    }

    static void setSelectedSlot(Inventory inventory, int slot) {
        inventory.setSelectedSlot(slot);
    }
}
