package com.astral.asttweaks.util.gui;

import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

/**
 * KeyEvent / CharacterEvent の生成（引数がバージョンで変わる）。
 */
final class KeyEvents {
    private KeyEvents() {}

    static KeyEvent of(int keyCode, int scancode, int modifiers) {
        return new KeyEvent(keyCode, scancode, modifiers);
    }

    static CharacterEvent character(int codepoint, int modifiers) {
        return new CharacterEvent(codepoint, modifiers);
    }
}
