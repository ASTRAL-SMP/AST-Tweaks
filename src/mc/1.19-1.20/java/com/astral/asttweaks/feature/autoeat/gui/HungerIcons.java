package com.astral.asttweaks.feature.autoeat.gui;

import com.astral.asttweaks.util.Ids;
import com.astral.asttweaks.util.gui.Gfx;
import net.minecraft.resources.ResourceLocation;

/**
 * 満腹度アイコン（9x9）の描画。1.20.2 より前は HUD アイコンが 1 枚のテクスチャにまとまっている。
 */
final class HungerIcons {
    private static final ResourceLocation ICONS = Ids.mc("textures/gui/icons.png");

    private HungerIcons() {}

    static void empty(Gfx gfx, int x, int y) {
        gfx.texture(ICONS, x, y, 16, 27, 9, 9);
    }

    static void full(Gfx gfx, int x, int y) {
        gfx.texture(ICONS, x, y, 52, 27, 9, 9);
    }

    static void half(Gfx gfx, int x, int y) {
        gfx.texture(ICONS, x, y, 61, 27, 9, 9);
    }
}
