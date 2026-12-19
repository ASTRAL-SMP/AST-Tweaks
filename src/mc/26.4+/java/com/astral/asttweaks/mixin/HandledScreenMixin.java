package com.astral.asttweaks.mixin;

import com.astral.asttweaks.feature.inventorysort.InventorySortButtons;
import com.astral.asttweaks.util.gui.Gfx;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * コンテナ画面にインベントリソートのボタンを足す。描画とクリック処理の本体は InventorySortButtons にある。
 */
@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin<T extends AbstractContainerMenu> extends Screen {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow @Final protected int imageWidth;
    @Shadow @Final protected int imageHeight;
    @Shadow @Final protected T menu;

    protected HandledScreenMixin(Component title) {
        super(title);
    }

    // 26.4 から描画メソッドはマウス座標を受け取らず、GuiGraphicsExtractor から取る
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void astTweaks$render(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        InventorySortButtons.render(new Gfx(graphics), this, this.font, menu,
                leftPos, topPos, imageWidth, imageHeight, graphics.mouseX(), graphics.mouseY());
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void astTweaks$click(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (InventorySortButtons.click(menu, leftPos, topPos, imageWidth, imageHeight, event.x(), event.y(), event.button())) {
            cir.setReturnValue(true);
        }
    }
}
