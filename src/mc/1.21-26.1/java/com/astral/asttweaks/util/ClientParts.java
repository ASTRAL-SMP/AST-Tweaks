package com.astral.asttweaks.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.Screen;

/**
 * 26.2 で置き場所が変わるもの。26.1 では Minecraft と Gui にある。
 * McClient から呼ぶ。
 */
final class ClientParts {
    private ClientParts() {}

    static Screen screen() {
        return Minecraft.getInstance().screen;
    }

    static void setScreen(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }

    static boolean isHudHidden() {
        return Minecraft.getInstance().options.hideGui;
    }

    static ChatComponent chat() {
        return Minecraft.getInstance().gui.getChat();
    }

    static void reloadLevelRenderer() {
        Minecraft.getInstance().levelRenderer.allChanged();
    }
}
