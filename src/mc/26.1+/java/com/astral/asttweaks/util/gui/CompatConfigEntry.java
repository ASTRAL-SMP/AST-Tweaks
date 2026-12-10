package com.astral.asttweaks.util.gui;

import me.shedaniel.clothconfig2.gui.entries.TooltipListEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Cloth Config の設定行（TooltipListEntry）の描画・入力メソッドのシグネチャ差を吸収する。
 * サブクラスは drawEntry と、必要なら on* のフックを実装し、Cloth Config 既定の処理が必要なら super* を呼ぶ。
 */
public abstract class CompatConfigEntry<T> extends TooltipListEntry<T> {
    protected CompatConfigEntry(Component fieldName) {
        super(fieldName, null);
    }

    /** 行の描画。Cloth Config 側の描画の後に呼ばれる */
    protected abstract void drawEntry(Gfx gfx, int index, int y, int x, int entryWidth, int entryHeight,
                                      int mouseX, int mouseY, boolean isSelected, float delta);

    protected boolean onMouseClicked(double mouseX, double mouseY, int button) {
        return superMouseClicked(mouseX, mouseY, button);
    }

    protected boolean onMouseReleased(double mouseX, double mouseY, int button) {
        return superMouseReleased(mouseX, mouseY, button);
    }

    protected boolean onKeyPressed(int keyCode, int scancode, int modifiers) {
        return superKeyPressed(keyCode, scancode, modifiers);
    }

    protected boolean onKeyReleased(int keyCode, int scancode, int modifiers) {
        return superKeyReleased(keyCode, scancode, modifiers);
    }

    @Override
    public final void extractRenderState(GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth, int entryHeight,
                                         int mouseX, int mouseY, boolean isSelected, float delta) {
        super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isSelected, delta);
        drawEntry(new Gfx(graphics), index, y, x, entryWidth, entryHeight, mouseX, mouseY, isSelected, delta);
    }

    @Override
    public final boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return GuiEvents.withMouse(event, doubleClick, () -> onMouseClicked(event.x(), event.y(), event.button()));
    }

    protected boolean superMouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(GuiEvents.mouseEvent(mouseX, mouseY, button), GuiEvents.doubleClick());
    }

    @Override
    public final boolean mouseReleased(MouseButtonEvent event) {
        return GuiEvents.withMouse(event, false, () -> onMouseReleased(event.x(), event.y(), event.button()));
    }

    protected boolean superMouseReleased(double mouseX, double mouseY, int button) {
        return super.mouseReleased(GuiEvents.mouseEvent(mouseX, mouseY, button));
    }

    @Override
    public final boolean keyPressed(KeyEvent event) {
        return GuiEvents.withKey(event, () -> onKeyPressed(event.key(), GuiEvents.scancode(event), event.modifiers()));
    }

    protected boolean superKeyPressed(int keyCode, int scancode, int modifiers) {
        return super.keyPressed(GuiEvents.keyEvent(keyCode, scancode, modifiers));
    }

    @Override
    public final boolean keyReleased(KeyEvent event) {
        return GuiEvents.withKey(event, () -> onKeyReleased(event.key(), GuiEvents.scancode(event), event.modifiers()));
    }

    protected boolean superKeyReleased(int keyCode, int scancode, int modifiers) {
        return super.keyReleased(GuiEvents.keyEvent(keyCode, scancode, modifiers));
    }
}
