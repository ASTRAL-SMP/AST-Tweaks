package com.astral.asttweaks.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

/**
 * キー・マウスボタンの押下状態の取得。
 * 26.3 で GLFW が SDL に置き換わり、キーコードの体系（InputConstants.KEY_*）も変わった。
 * 設定に保存されるコードはそのバージョンのネイティブ値。
 */
public final class KeyInput {
    private KeyInput() {}

    public static boolean isKeyDown(int code) {
        if (code < 0) return false;
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), code);
    }

    public static boolean isMouseDown(int button) {
        if (button < 0) return false;
        return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().handle(), button) == GLFW.GLFW_PRESS;
    }

    public static String keyName(int code) {
        return InputConstants.Type.KEYSYM.getOrCreate(code).getDisplayName().getString();
    }

    public static String mouseName(int button) {
        return InputConstants.Type.MOUSE.getOrCreate(button).getDisplayName().getString();
    }

    /** 物理キーのコード（26.3 で GLFW のスキャンコードから SDL のキーコードになった） */
    public static int scancode(KeyEvent event) {
        return event.scancode();
    }
}
