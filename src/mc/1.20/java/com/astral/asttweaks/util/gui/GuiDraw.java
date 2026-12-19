package com.astral.asttweaks.util.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;

/**
 * Gfx のうち 1.20 と 1.21 で呼び方が変わった描画（テクスチャ・スプライト・画面の背景）。
 */
final class GuiDraw {
    private GuiDraw() {}

    static void texture(GuiGraphics g, ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        g.blit(texture, x, y, u, v, width, height);
    }

    static void sprite(GuiGraphics g, ResourceLocation sprite, int x, int y, int width, int height) {
        throw new UnsupportedOperationException("GUI sprites do not exist before 1.20.2");
    }

    static void background(GuiGraphics g, Screen screen) {
        screen.renderBackground(g);
    }
}
