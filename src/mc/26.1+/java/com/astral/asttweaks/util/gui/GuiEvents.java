package com.astral.asttweaks.util.gui;

import com.astral.asttweaks.util.KeyInput;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

/**
 * 入力イベントの世代差を吸収する。26.1 からイベントが record（MouseButtonEvent 等）になった。
 * CompatScreen / CompatListEntry が処理中のイベントを保持し、子ウィジェットへの転送に使う。
 */
public final class GuiEvents {
    private GuiEvents() {}

    private static MouseButtonEvent mouse;
    private static boolean doubleClick;
    private static KeyEvent key;

    public static boolean withMouse(MouseButtonEvent event, boolean isDoubleClick, BooleanSupplier body) {
        MouseButtonEvent prev = mouse;
        boolean prevDouble = doubleClick;
        mouse = event;
        doubleClick = isDoubleClick;
        try {
            return body.getAsBoolean();
        } finally {
            mouse = prev;
            doubleClick = prevDouble;
        }
    }

    public static boolean withKey(KeyEvent event, BooleanSupplier body) {
        KeyEvent prev = key;
        key = event;
        try {
            return body.getAsBoolean();
        } finally {
            key = prev;
        }
    }

    public static MouseButtonEvent mouseEvent(double x, double y, int button) {
        int modifiers = mouse != null ? mouse.modifiers() : 0;
        return new MouseButtonEvent(x, y, new MouseButtonInfo(button, modifiers));
    }

    public static boolean doubleClick() {
        return doubleClick;
    }

    public static KeyEvent keyEvent(int keyCode, int scancode, int modifiers) {
        return new KeyEvent(keyCode, scancode, modifiers);
    }

    public static int scancode(KeyEvent event) {
        return KeyInput.scancode(event);
    }

    public static boolean click(GuiEventListener target, double x, double y, int button) {
        return target.mouseClicked(mouseEvent(x, y, button), doubleClick);
    }

    public static boolean release(GuiEventListener target, double x, double y, int button) {
        return target.mouseReleased(mouseEvent(x, y, button));
    }

    public static boolean drag(GuiEventListener target, double x, double y, int button, double deltaX, double deltaY) {
        return target.mouseDragged(mouseEvent(x, y, button), deltaX, deltaY);
    }

    public static boolean scroll(GuiEventListener target, double x, double y, double amount) {
        return target.mouseScrolled(x, y, 0, amount);
    }

    public static boolean keyPress(GuiEventListener target, int keyCode, int scancode, int modifiers) {
        return target.keyPressed(keyEvent(keyCode, scancode, modifiers));
    }

    public static boolean keyRelease(GuiEventListener target, int keyCode, int scancode, int modifiers) {
        return target.keyReleased(keyEvent(keyCode, scancode, modifiers));
    }

    public static boolean charType(GuiEventListener target, int codepoint, int modifiers) {
        return target.charTyped(new CharacterEvent(codepoint));
    }
}
