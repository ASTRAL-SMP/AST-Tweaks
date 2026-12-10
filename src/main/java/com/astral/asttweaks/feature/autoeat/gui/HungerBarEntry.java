package com.astral.asttweaks.feature.autoeat.gui;

import com.astral.asttweaks.util.gui.CompatConfigEntry;
import com.astral.asttweaks.util.gui.Gfx;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * A Cloth Config entry that displays a hunger bar visualization.
 */
public class HungerBarEntry extends CompatConfigEntry<Object> {
    private final Supplier<Integer> hungerThreshold;

    public HungerBarEntry(Supplier<Integer> hungerThreshold) {
        super(Component.literal(""));
        this.hungerThreshold = hungerThreshold;
    }

    @Override
    protected void drawEntry(Gfx gfx, int index, int y, int x, int entryWidth, int entryHeight,
                             int mouseX, int mouseY, boolean isSelected, float delta) {
        int threshold = this.hungerThreshold.get();
        int fullShanks = threshold / 2;
        boolean hasHalfShank = threshold % 2 == 1;

        int barX = x + entryWidth / 2 - 45;
        for (int i = 0; i < 10; i++) {
            HungerIcons.empty(gfx, barX + i * 9, y + 4);
            if (i < fullShanks) {
                HungerIcons.full(gfx, barX + i * 9, y + 4);
            } else if (i == fullShanks && hasHalfShank) {
                HungerIcons.half(gfx, barX + i * 9, y + 4);
            }
        }
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return Collections.emptyList();
    }

    @Override
    public List<AbstractWidget> narratables() {
        return Collections.emptyList();
    }

    @Override
    public Object getValue() {
        return null;
    }

    @Override
    public Optional<Object> getDefaultValue() {
        return Optional.empty();
    }
}
