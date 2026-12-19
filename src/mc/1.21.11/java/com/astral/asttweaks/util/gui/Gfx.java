package com.astral.asttweaks.util.gui;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * GUI 描画 API の世代差（PoseStack → GuiGraphics → GuiGraphicsExtractor）を吸収する。
 * 色は常に ARGB で渡す。
 */
public final class Gfx {
    public final GuiGraphics g;
    public Gfx(GuiGraphics g) { this.g = g; }

    public void fill(int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2, y2, color);
    }

    /** minX..maxX（両端含む）の横線 */
    public void hLine(int minX, int maxX, int y, int color) {
        g.hLine(minX, maxX, y, color);
    }

    /** minY..maxY（両端含まない）の縦線 */
    public void vLine(int x, int minY, int maxY, int color) {
        g.vLine(x, minY, maxY, color);
    }

    public void text(Font font, Component text, int x, int y, int color) {
        text(font, text, x, y, color, true);
    }

    public void text(Font font, Component text, int x, int y, int color, boolean shadow) {
        g.drawString(font, text, x, y, color, shadow);
    }

    public void text(Font font, String text, int x, int y, int color) {
        text(font, text, x, y, color, true);
    }

    public void text(Font font, String text, int x, int y, int color, boolean shadow) {
        g.drawString(font, text, x, y, color, shadow);
    }

    public void text(Font font, FormattedCharSequence text, int x, int y, int color) {
        text(font, text, x, y, color, true);
    }

    public void text(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        g.drawString(font, text, x, y, color, shadow);
    }

    public void centeredText(Font font, Component text, int centerX, int y, int color) {
        g.drawCenteredString(font, text, centerX, y, color);
    }

    public void centeredText(Font font, String text, int centerX, int y, int color) {
        g.drawCenteredString(font, text, centerX, y, color);
    }

    public void item(ItemStack stack, int x, int y) {
        g.renderItem(stack, x, y);
    }

    public void fakeItem(ItemStack stack, int x, int y) {
        g.renderFakeItem(stack, x, y);
    }

    public void itemDecorations(Font font, ItemStack stack, int x, int y) {
        g.renderItemDecorations(font, stack, x, y);
    }

    public void tooltip(Screen screen, Font font, Component text, int mouseX, int mouseY) {
        g.setTooltipForNextFrame(font, text, mouseX, mouseY);
    }

    public void tooltip(Screen screen, Font font, List<Component> lines, int mouseX, int mouseY) {
        g.setTooltipForNextFrame(font, lines, Optional.empty(), mouseX, mouseY);
    }

    public void tooltip(Screen screen, Font font, ItemStack stack, int mouseX, int mouseY) {
        g.setTooltipForNextFrame(font, stack, mouseX, mouseY);
    }

    /** 256x256 のテクスチャの一部を描く */
    public void texture(Identifier texture, int x, int y, int u, int v, int width, int height) {
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, 256, 256);
    }

    /** GUI アトラスのスプライトを描く */
    public void sprite(Identifier sprite, int x, int y, int width, int height) {
        g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
    }

    /** ウィジェットやリストを描く */
    public void widget(Renderable widget, int mouseX, int mouseY, float delta) {
        widget.render(g, mouseX, mouseY, delta);
    }

    /** 画面の背景（暗転やダート）。1.21.11 は Screen 側が描くので何もしない */
    public void background(Screen screen) {
    }

    public void pushPose() {
        g.pose().pushMatrix();
    }

    public void popPose() {
        g.pose().popMatrix();
    }

    public void translate(float x, float y) {
        g.pose().translate(x, y);
    }

    public void scale(float scale) {
        g.pose().scale(scale, scale);
    }

    public int guiWidth() {
        return g.guiWidth();
    }

    public int guiHeight() {
        return g.guiHeight();
    }
}
