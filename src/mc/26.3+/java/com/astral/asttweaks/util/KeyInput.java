package com.astral.asttweaks.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.sdl.SDLMouse;

/**
 * キー・マウスボタンの押下状態の取得。
 * 26.3 で GLFW が SDL に置き換わり、キーコードの体系（InputConstants.KEY_*）も変わった。
 * 設定に保存されるコードはそのバージョンのネイティブ値。
 */
public final class KeyInput {
    private KeyInput() {}

    public static boolean isKeyDown(int code) {
        if (code < 0) return false;
        return InputConstants.isKeyDown(code);
    }

    /** button は SDL のボタン番号（左 1・中 2・右 3） */
    public static boolean isMouseDown(int button) {
        if (button < 1) return false;
        // 26.4 で MouseHandler からボタンの押下状態が消えたので、バニラと同じく SDL から直接読む
        return (SDLMouse.SDL_GetMouseState(null, null) & (1 << (button - 1))) != 0;
    }

    public static String keyName(int code) {
        return InputConstants.Type.KEYBOARD.getOrCreate(code).getDisplayName().getString();
    }

    public static String mouseName(int button) {
        return InputConstants.Type.MOUSE.getOrCreate(button).getDisplayName().getString();
    }

    /** 物理キーのコード（26.3 で GLFW のスキャンコードから SDL のキーコードになった） */
    public static int scancode(KeyEvent event) {
        return event.keycode();
    }
}
