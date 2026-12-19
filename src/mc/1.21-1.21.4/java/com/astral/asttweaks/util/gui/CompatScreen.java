package com.astral.asttweaks.util.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 描画・入力メソッドのシグネチャ差を吸収した Screen。
 * サブクラスは draw / onMouseClicked などのフックを実装し、親の処理が必要なら renderWidgets / super* を呼ぶ。
 */
public abstract class CompatScreen extends Screen {
    private boolean backgroundDrawn;

    protected CompatScreen(Component title) {
        super(title);
    }

    /** 画面全体の描画。登録済みウィジェットは renderWidgets で描く */
    protected abstract void draw(Gfx gfx, int mouseX, int mouseY, float delta);

    protected boolean onMouseClicked(double mouseX, double mouseY, int button) {
        return superMouseClicked(mouseX, mouseY, button);
    }

    protected boolean onMouseReleased(double mouseX, double mouseY, int button) {
        return superMouseReleased(mouseX, mouseY, button);
    }

    protected boolean onMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return superMouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    /** amount は縦スクロール量 */
    protected boolean onMouseScrolled(double mouseX, double mouseY, double amount) {
        return superMouseScrolled(mouseX, mouseY, amount);
    }

    protected boolean onKeyPressed(int keyCode, int scancode, int modifiers) {
        return superKeyPressed(keyCode, scancode, modifiers);
    }

    protected boolean onKeyReleased(int keyCode, int scancode, int modifiers) {
        return superKeyReleased(keyCode, scancode, modifiers);
    }

    protected boolean onCharTyped(int codepoint, int modifiers) {
        return superCharTyped(codepoint, modifiers);
    }

    @Override
    public final void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // 1.21 の Screen.render は自分で背景を描く。draw の中で renderWidgets より前に描いたものが
        // 背景で隠れないよう、背景は先に 1 回だけ描き、Screen.render からの呼び出しは止める
        super.renderBackground(graphics, mouseX, mouseY, delta);
        backgroundDrawn = true;
        try {
            draw(new Gfx(graphics), mouseX, mouseY, delta);
        } finally {
            backgroundDrawn = false;
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (!backgroundDrawn) {
            super.renderBackground(graphics, mouseX, mouseY, delta);
        }
    }

    protected void renderWidgets(Gfx gfx, int mouseX, int mouseY, float delta) {
        super.render(gfx.g, mouseX, mouseY, delta);
    }

    @Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        return onMouseClicked(mouseX, mouseY, button);
    }

    protected boolean superMouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public final boolean mouseReleased(double mouseX, double mouseY, int button) {
        return onMouseReleased(mouseX, mouseY, button);
    }

    protected boolean superMouseReleased(double mouseX, double mouseY, int button) {
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public final boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return onMouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    protected boolean superMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public final boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return onMouseScrolled(mouseX, mouseY, scrollY);
    }

    protected boolean superMouseScrolled(double mouseX, double mouseY, double amount) {
        return super.mouseScrolled(mouseX, mouseY, 0, amount);
    }

    @Override
    public final boolean keyPressed(int keyCode, int scancode, int modifiers) {
        return onKeyPressed(keyCode, scancode, modifiers);
    }

    protected boolean superKeyPressed(int keyCode, int scancode, int modifiers) {
        return super.keyPressed(keyCode, scancode, modifiers);
    }

    @Override
    public final boolean keyReleased(int keyCode, int scancode, int modifiers) {
        return onKeyReleased(keyCode, scancode, modifiers);
    }

    protected boolean superKeyReleased(int keyCode, int scancode, int modifiers) {
        return super.keyReleased(keyCode, scancode, modifiers);
    }

    @Override
    public final boolean charTyped(char chr, int modifiers) {
        return onCharTyped(chr, modifiers);
    }

    protected boolean superCharTyped(int codepoint, int modifiers) {
        return super.charTyped((char) codepoint, modifiers);
    }
}
