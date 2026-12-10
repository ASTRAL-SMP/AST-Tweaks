package com.astral.asttweaks.util.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * GUI 描画 API の世代差（PoseStack → GuiGraphics → GuiGraphicsExtractor）を吸収する。
 * 色は常に ARGB で渡す。
 */
public final class Gfx {
    public final PoseStack g;
    public Gfx(PoseStack g) { this.g = g; }

    public void fill(int x1, int y1, int x2, int y2, int color) {
        GuiComponent.fill(g, x1, y1, x2, y2, color);
    }

    /** minX..maxX（両端含む）の横線 */
    public void hLine(int minX, int maxX, int y, int color) {
        GuiComponent.fill(g, Math.min(minX, maxX), y, Math.max(minX, maxX) + 1, y + 1, color);
    }

    /** minY..maxY（両端含まない）の縦線 */
    public void vLine(int x, int minY, int maxY, int color) {
        GuiComponent.fill(g, x, Math.min(minY, maxY) + 1, x + 1, Math.max(minY, maxY), color);
    }

    public void text(Font font, Component text, int x, int y, int color) {
        text(font, text, x, y, color, true);
    }

    public void text(Font font, Component text, int x, int y, int color, boolean shadow) {
        if (shadow) font.drawShadow(g, text, x, y, color); else font.draw(g, text, x, y, color);
    }

    public void text(Font font, String text, int x, int y, int color) {
        text(font, text, x, y, color, true);
    }

    public void text(Font font, String text, int x, int y, int color, boolean shadow) {
        if (shadow) font.drawShadow(g, text, x, y, color); else font.draw(g, text, x, y, color);
    }

    public void text(Font font, FormattedCharSequence text, int x, int y, int color) {
        text(font, text, x, y, color, true);
    }

    public void text(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        if (shadow) font.drawShadow(g, text, x, y, color); else font.draw(g, text, x, y, color);
    }

    public void centeredText(Font font, Component text, int centerX, int y, int color) {
        GuiComponent.drawCenteredString(g, font, text, centerX, y, color);
    }

    public void centeredText(Font font, String text, int centerX, int y, int color) {
        GuiComponent.drawCenteredString(g, font, text, centerX, y, color);
    }

    public void item(ItemStack stack, int x, int y) {
        Minecraft.getInstance().getItemRenderer().renderAndDecorateItem(g, stack, x, y);
    }

    public void fakeItem(ItemStack stack, int x, int y) {
        Minecraft.getInstance().getItemRenderer().renderAndDecorateFakeItem(g, stack, x, y);
    }

    public void itemDecorations(Font font, ItemStack stack, int x, int y) {
        Minecraft.getInstance().getItemRenderer().renderGuiItemDecorations(g, font, stack, x, y);
    }

    public void tooltip(Screen screen, Font font, Component text, int mouseX, int mouseY) {
        screen.renderTooltip(g, text, mouseX, mouseY);
    }

    public void tooltip(Screen screen, Font font, List<Component> lines, int mouseX, int mouseY) {
        screen.renderComponentTooltip(g, lines, mouseX, mouseY);
    }

    public void tooltip(Screen screen, Font font, ItemStack stack, int mouseX, int mouseY) {
        screen.renderComponentTooltip(g, screen.getTooltipFromItem(stack), mouseX, mouseY);
    }

    /** 256x256 のテクスチャの一部を描く */
    public void texture(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        RenderSystem.setShaderTexture(0, texture);
        GuiComponent.blit(g, x, y, u, v, width, height, 256, 256);
    }

    /** ウィジェットやリストを描く */
    public void widget(Renderable widget, int mouseX, int mouseY, float delta) {
        widget.render(g, mouseX, mouseY, delta);
    }

    /** 画面の背景（暗転やダート）。26.1+ は Screen 側が描くので何もしない */
    public void background(Screen screen) {
        screen.renderBackground(g);
    }

    public void pushPose() {
        g.pushPose();
    }

    public void popPose() {
        g.popPose();
    }

    public void translate(float x, float y) {
        g.translate(x, y, 0);
    }

    public void scale(float scale) {
        g.scale(scale, scale, 1);
    }

    public int guiWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    public int guiHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }
}
