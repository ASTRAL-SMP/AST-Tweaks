package com.astral.asttweaks.feature.inventorysort;

import com.astral.asttweaks.config.ModConfig;
import com.astral.asttweaks.feature.FeatureManager;
import com.astral.asttweaks.util.gui.Gfx;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

/**
 * コンテナ画面の右上に出すソートボタンの描画とクリック処理。HandledScreenMixin から呼ばれる。
 */
public final class InventorySortButtons {
    private static final int SIZE = 9;

    private InventorySortButtons() {}

    public static void render(Gfx gfx, Screen screen, Font font, AbstractContainerMenu menu,
                              int leftPos, int topPos, int imageWidth, int imageHeight, int mx, int my) {
        ModConfig cfg = ModConfig.getInstance();
        if (!cfg.inventorySortEnabled || !cfg.inventorySortShowButton) return;

        InventorySortFeature f = FeatureManager.getInstance().getInventorySortFeature();
        if (f == null) return;

        boolean hasC = hasExternalContainer(menu);

        // Player button
        int px = leftPos + imageWidth - SIZE - 7;
        int py = hasC ? topPos + imageHeight - 94 : topPos + 4;
        boolean hp = mx >= px && mx < px + SIZE && my >= py && my < py + SIZE;
        drawBtn(gfx, px, py, hp);
        if (hp) gfx.tooltip(screen, font, Component.translatable("gui.asttweaks.inventorysort.player"), mx, my);

        // Container button
        if (hasC) {
            int cx = leftPos + imageWidth - SIZE - 7;
            int cy = topPos + 4;
            boolean hc = mx >= cx && mx < cx + SIZE && my >= cy && my < cy + SIZE;
            drawBtn(gfx, cx, cy, hc);
            if (hc) gfx.tooltip(screen, font, Component.translatable("gui.asttweaks.inventorysort.container"), mx, my);
        }
    }

    /** ソートボタンが押されていればソートを実行して true を返す（呼び出し側でクリックを消費する） */
    public static boolean click(AbstractContainerMenu menu, int leftPos, int topPos, int imageWidth, int imageHeight,
                                double mx, double my, int button) {
        if (button != 0) return false;

        ModConfig cfg = ModConfig.getInstance();
        if (!cfg.inventorySortEnabled || !cfg.inventorySortShowButton) return false;

        InventorySortFeature f = FeatureManager.getInstance().getInventorySortFeature();
        if (f == null) return false;

        boolean hasC = hasExternalContainer(menu);

        int px = leftPos + imageWidth - SIZE - 7;
        int py = hasC ? topPos + imageHeight - 94 : topPos + 4;

        if (mx >= px && mx < px + SIZE && my >= py && my < py + SIZE) {
            f.performPlayerSort();
            return true;
        }

        if (hasC) {
            int cx = leftPos + imageWidth - SIZE - 7;
            int cy = topPos + 4;
            if (mx >= cx && mx < cx + SIZE && my >= cy && my < cy + SIZE) {
                f.performContainerSort();
                return true;
            }
        }
        return false;
    }

    /**
     * Check if the current screen has an external container (chest, shulker, etc.)
     * Returns false for player inventory screen.
     */
    private static boolean hasExternalContainer(AbstractContainerMenu menu) {
        // PlayerScreenHandler is the player's own inventory screen (E key)
        if (menu instanceof InventoryMenu) {
            return false;
        }
        // For other screens, check if slot 0 is NOT a PlayerInventory slot
        if (!menu.slots.isEmpty()) {
            Slot firstSlot = menu.getSlot(0);
            return !(firstSlot.container instanceof Inventory);
        }
        return false;
    }

    private static void drawBtn(Gfx m, int x, int y, boolean hover) {
        int bg = hover ? 0xFFAAAAAA : 0xFF8B8B8B;
        int light = hover ? 0xFFFFFFFF : 0xFFCCCCCC;
        int dark = 0xFF373737;
        int icon = 0xFF3F3F3F;

        // Background
        m.fill(x, y, x + SIZE, y + SIZE, bg);

        // 3D borders
        m.fill(x, y, x + SIZE - 1, y + 1, light);
        m.fill(x, y, x + 1, y + SIZE - 1, light);
        m.fill(x + 1, y + SIZE - 1, x + SIZE, y + SIZE, dark);
        m.fill(x + SIZE - 1, y + 1, x + SIZE, y + SIZE, dark);

        // Sort icon (3 lines)
        int cx = x + SIZE / 2;
        m.fill(cx - 3, y + 2, cx + 3, y + 3, icon);
        m.fill(cx - 2, y + 4, cx + 2, y + 5, icon);
        m.fill(cx - 1, y + 6, cx + 1, y + 7, icon);
    }
}
