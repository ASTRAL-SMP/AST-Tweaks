package com.astral.asttweaks.util.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.resources.Identifier;

/**
 * Gfx のうち 26.4 で呼び方が変わった描画（テクスチャ・スプライト・ウィジェット）。
 * 26.4 ではパイプラインが GuiPipeline になり、マウス座標は GuiGraphicsExtractor が持つ。
 */
final class GuiDraw {
    private GuiDraw() {}

    static void texture(GuiGraphicsExtractor g, Identifier texture, int x, int y, int u, int v, int width, int height) {
        g.blit(GuiPipeline.TEXTURED, texture, x, y, u, v, width, height, 256, 256);
    }

    static void sprite(GuiGraphicsExtractor g, Identifier sprite, int x, int y, int width, int height) {
        g.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, width, height);
    }

    static void widget(GuiGraphicsExtractor g, Renderable widget, int mouseX, int mouseY, float delta) {
        widget.extractRenderState(g);
    }
}
