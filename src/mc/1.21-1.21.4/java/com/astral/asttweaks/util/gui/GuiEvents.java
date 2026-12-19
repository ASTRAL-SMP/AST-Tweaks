package com.astral.asttweaks.util.gui;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.events.GuiEventListener;

/**
 * 入力イベントの世代差を吸収する。1.21.9 からイベントが record（MouseButtonEvent 等）になった。
 * CompatScreen / CompatListEntry が処理中のイベントを保持し、子ウィジェットへの転送に使う。
 */
public final class GuiEvents {
    private GuiEvents() {}

    public static boolean click(GuiEventListener target, double x, double y, int button) {
        return target.mouseClicked(x, y, button);
    }

    public static boolean release(GuiEventListener target, double x, double y, int button) {
        return target.mouseReleased(x, y, button);
    }

    public static boolean drag(GuiEventListener target, double x, double y, int button, double deltaX, double deltaY) {
        return target.mouseDragged(x, y, button, deltaX, deltaY);
    }

    public static boolean scroll(GuiEventListener target, double x, double y, double amount) {
        return target.mouseScrolled(x, y, 0, amount);
    }

    public static boolean keyPress(GuiEventListener target, int keyCode, int scancode, int modifiers) {
        return target.keyPressed(keyCode, scancode, modifiers);
    }

    public static boolean keyRelease(GuiEventListener target, int keyCode, int scancode, int modifiers) {
        return target.keyReleased(keyCode, scancode, modifiers);
    }

    public static boolean charType(GuiEventListener target, int codepoint, int modifiers) {
        return target.charTyped((char) codepoint, modifiers);
    }
}
