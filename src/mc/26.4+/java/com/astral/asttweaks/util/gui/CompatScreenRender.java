package com.astral.asttweaks.util.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * CompatScreen の描画部分。26.4 から描画メソッドはマウス座標と delta を受け取らず、GuiGraphicsExtractor から取る。
 */
public abstract class CompatScreenRender extends Screen {
    protected CompatScreenRender(Component title) {
        super(title);
    }

    /** 画面全体の描画。登録済みウィジェットは renderWidgets で描く */
    protected abstract void draw(Gfx gfx, int mouseX, int mouseY, float delta);

    @Override
    public final void extractRenderState(GuiGraphicsExtractor graphics) {
        draw(new Gfx(graphics), graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    }

    protected void renderWidgets(Gfx gfx, int mouseX, int mouseY, float delta) {
        super.extractRenderState(gfx.g);
    }
}
