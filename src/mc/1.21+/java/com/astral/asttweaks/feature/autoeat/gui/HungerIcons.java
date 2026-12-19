package com.astral.asttweaks.feature.autoeat.gui;

import com.astral.asttweaks.util.Ids;
import com.astral.asttweaks.util.gui.Gfx;

/**
 * 満腹度アイコン（9x9）の描画。1.20.2 以降は HUD アイコンが 1 つずつスプライトになっている。
 * スプライト ID の型名がバージョンで違う（ResourceLocation / Identifier）ので、定数にせず描くたびに作る。
 */
final class HungerIcons {
    private HungerIcons() {}

    static void empty(Gfx gfx, int x, int y) {
        gfx.sprite(Ids.mc("hud/food_empty"), x, y, 9, 9);
    }

    static void full(Gfx gfx, int x, int y) {
        gfx.sprite(Ids.mc("hud/food_full"), x, y, 9, 9);
    }

    static void half(Gfx gfx, int x, int y) {
        gfx.sprite(Ids.mc("hud/food_half"), x, y, 9, 9);
    }
}
