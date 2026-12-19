package com.astral.asttweaks.util.gui;

import net.minecraft.client.gui.GuiGraphics;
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
    public final void render(GuiGraphics graphics, int index, int y, int x, int entryWidth, int entryHeight,
                             int mouseX, int mouseY, boolean hovered, float delta) {
        drawEntry(new Gfx(graphics), x, y, entryWidth, entryHeight, mouseX, mouseY, hovered, delta);
    }

    @Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        return onMouseClicked(mouseX, mouseY, button);
    }
}
