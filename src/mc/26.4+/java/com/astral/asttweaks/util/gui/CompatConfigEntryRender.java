package com.astral.asttweaks.util.gui;

import me.shedaniel.clothconfig2.gui.entries.TooltipListEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * CompatConfigEntry の描画部分。26.4 からマウス座標と delta は GuiGraphicsExtractor から取る。
 */
public abstract class CompatConfigEntryRender<T> extends TooltipListEntry<T> {
    protected CompatConfigEntryRender(Component fieldName) {
        super(fieldName, null);
    }

    /** 行の描画。Cloth Config 側の描画の後に呼ばれる */
    protected abstract void drawEntry(Gfx gfx, int index, int y, int x, int entryWidth, int entryHeight,
                                      int mouseX, int mouseY, boolean isSelected, float delta);

    @Override
    public final void extractRenderState(GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth, int entryHeight,
                                         boolean isSelected) {
        super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, isSelected);
        drawEntry(new Gfx(graphics), index, y, x, entryWidth, entryHeight,
                graphics.mouseX(), graphics.mouseY(), isSelected, graphics.partialTicks());
    }
}
