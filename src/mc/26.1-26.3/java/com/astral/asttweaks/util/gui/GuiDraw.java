package com.astral.asttweaks.util.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Gfx のうち 26.4 で呼び方が変わった描画（テクスチャ・スプライト・ウィジェット）。
 */
final class GuiDraw {
    private GuiDraw() {}

    static void texture(GuiGraphicsExtractor g, Identifier texture, int x, int y, int u, int v, int width, int height) {
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, 256, 256);
    }

    static void sprite(GuiGraphicsExtractor g, Identifier sprite, int x, int y, int width, int height) {
        g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
    }

    static void widget(GuiGraphicsExtractor g, Renderable widget, int mouseX, int mouseY, float delta) {
        widget.extractRenderState(g, mouseX, mouseY, delta);
    }
}
