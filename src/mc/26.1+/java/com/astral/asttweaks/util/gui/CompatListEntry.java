package com.astral.asttweaks.util.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.ObjectSelectionList;

/**
 * ObjectSelectionList.Entry の描画・クリックのシグネチャ差を吸収する。
 */
public abstract class CompatListEntry<E extends CompatListEntry<E>> extends ObjectSelectionList.Entry<E> {

    /** x, y, entryWidth, entryHeight は行の内容領域 */
    protected abstract void drawEntry(Gfx gfx, int x, int y, int entryWidth, int entryHeight,
                                      int mouseX, int mouseY, boolean hovered, float delta);

    protected boolean onMouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    @Override
    public final void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) {
        drawEntry(new Gfx(graphics), getContentX(), getContentY(), getContentWidth(), getContentHeight(),
                mouseX, mouseY, hovered, delta);
    }

    @Override
    public final boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return GuiEvents.withMouse(event, doubleClick, () -> onMouseClicked(event.x(), event.y(), event.button()));
    }
}
