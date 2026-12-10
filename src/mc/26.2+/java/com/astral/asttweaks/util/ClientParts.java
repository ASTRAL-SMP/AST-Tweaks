package com.astral.asttweaks.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.Screen;

/**
 * 26.2 で画面管理が Minecraft から Gui に、HUD の表示状態とチャットが Hud に移った。
 * McClient から呼ぶ。
 */
final class ClientParts {
    private ClientParts() {}

    static Screen screen() {
        return Minecraft.getInstance().gui.screen();
    }

    static void setScreen(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    static boolean isHudHidden() {
        return Minecraft.getInstance().gui.hud.isHidden();
    }

    static ChatComponent chat() {
        return Minecraft.getInstance().gui.hud.getChat();
    }

    static void reloadLevelRenderer() {
        Minecraft.getInstance().levelExtractor.allChanged();
    }
}
