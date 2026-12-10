package com.astral.asttweaks.feature.autoeat.gui;

import com.astral.asttweaks.util.gui.CompatConfigEntry;
import com.astral.asttweaks.util.gui.Gfx;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * A Cloth Config entry that displays a button.
 */
public class ButtonEntry extends CompatConfigEntry<Void> {
    private final Button button;

    public ButtonEntry(Component buttonText, Button.OnPress onPress) {
        super(Component.literal(""));
        this.button = Button.builder(buttonText, onPress).build();
    }

    @Override
    protected void drawEntry(Gfx gfx, int index, int y, int x, int entryWidth, int entryHeight,
                             int mouseX, int mouseY, boolean isSelected, float delta) {
        this.button.setX(x + (entryWidth - 150) / 2);
        this.button.setY(y);
        this.button.setWidth(150);
        gfx.widget(this.button, mouseX, mouseY, delta);
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return Collections.singletonList(this.button);
    }

    @Override
    public List<AbstractWidget> narratables() {
        return Collections.singletonList(this.button);
    }

    @Override
    public Void getValue() {
        return null;
    }

    @Override
    public Optional<Void> getDefaultValue() {
        return Optional.empty();
    }
}
