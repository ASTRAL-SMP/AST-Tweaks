package com.astral.asttweaks.util.gui;

import me.shedaniel.clothconfig2.gui.entries.TooltipListEntry;
import net.minecraft.client.gui.GuiGraphics;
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
    public final void render(GuiGraphics graphics, int index, int y, int x, int entryWidth, int entryHeight,
                             int mouseX, int mouseY, boolean isSelected, float delta) {
        super.render(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isSelected, delta);
        drawEntry(new Gfx(graphics), index, y, x, entryWidth, entryHeight, mouseX, mouseY, isSelected, delta);
    }

    @Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        return onMouseClicked(mouseX, mouseY, button);
    }

    protected boolean superMouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public final boolean mouseReleased(double mouseX, double mouseY, int button) {
        return onMouseReleased(mouseX, mouseY, button);
    }

    protected boolean superMouseReleased(double mouseX, double mouseY, int button) {
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public final boolean keyPressed(int keyCode, int scancode, int modifiers) {
        return onKeyPressed(keyCode, scancode, modifiers);
    }

    protected boolean superKeyPressed(int keyCode, int scancode, int modifiers) {
        return super.keyPressed(keyCode, scancode, modifiers);
    }

    @Override
    public final boolean keyReleased(int keyCode, int scancode, int modifiers) {
        return onKeyReleased(keyCode, scancode, modifiers);
    }

    protected boolean superKeyReleased(int keyCode, int scancode, int modifiers) {
        return super.keyReleased(keyCode, scancode, modifiers);
    }
}
