package com.astral.asttweaks.util.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * CompatScreen の描画部分。描画メソッドのシグネチャが 26.4 で変わったので、ここだけ範囲別にしている。
 */
public abstract class CompatScreenRender extends Screen {
    protected CompatScreenRender(Component title) {
        super(title);
    }

    /** 画面全体の描画。登録済みウィジェットは renderWidgets で描く */
    protected abstract void draw(Gfx gfx, int mouseX, int mouseY, float delta);

    @Override
    public final void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        draw(new Gfx(graphics), mouseX, mouseY, delta);
    }

    protected void renderWidgets(Gfx gfx, int mouseX, int mouseY, float delta) {
        super.extractRenderState(gfx.g, mouseX, mouseY, delta);
    }
}
