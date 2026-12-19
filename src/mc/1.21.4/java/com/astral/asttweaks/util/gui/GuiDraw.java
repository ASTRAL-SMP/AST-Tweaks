package com.astral.asttweaks.util.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Gfx のうち 1.20 と 1.21 で呼び方が変わった描画（テクスチャ・スプライト・画面の背景）。
 * 1.21.2 からテクスチャとスプライトの描画に RenderType を渡す。
 */
final class GuiDraw {
    private GuiDraw() {}

    static void texture(GuiGraphics g, ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        g.blit(RenderType::guiTextured, texture, x, y, u, v, width, height, 256, 256);
    }

    static void sprite(GuiGraphics g, ResourceLocation sprite, int x, int y, int width, int height) {
        g.blitSprite(RenderType::guiTextured, sprite, x, y, width, height);
    }

    /** 1.21 は CompatScreen が先に描くので何もしない */
    static void background(GuiGraphics g, Screen screen) {
    }
}
