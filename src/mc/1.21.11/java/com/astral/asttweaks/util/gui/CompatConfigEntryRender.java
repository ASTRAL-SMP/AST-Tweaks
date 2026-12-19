package com.astral.asttweaks.util.gui;

import me.shedaniel.clothconfig2.gui.entries.TooltipListEntry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * CompatConfigEntry の描画部分。描画メソッドの名前とシグネチャがバージョンで変わるので、ここだけ範囲別にしている。
 */
public abstract class CompatConfigEntryRender<T> extends TooltipListEntry<T> {
    protected CompatConfigEntryRender(Component fieldName) {
        super(fieldName, null);
    }

    /** 行の描画。Cloth Config 側の描画の後に呼ばれる */
    protected abstract void drawEntry(Gfx gfx, int index, int y, int x, int entryWidth, int entryHeight,
                                      int mouseX, int mouseY, boolean isSelected, float delta);

    @Override
    public final void render(GuiGraphics graphics, int index, int y, int x, int entryWidth, int entryHeight,
                             int mouseX, int mouseY, boolean isSelected, float delta) {
        super.render(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isSelected, delta);
        drawEntry(new Gfx(graphics), index, y, x, entryWidth, entryHeight, mouseX, mouseY, isSelected, delta);
    }
}
