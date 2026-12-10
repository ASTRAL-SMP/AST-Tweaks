package com.astral.asttweaks.feature.autoeat.gui;

import com.astral.asttweaks.util.Ids;
import com.astral.asttweaks.util.gui.Gfx;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * 満腹度アイコン（9x9）の描画。1.20.2 以降は HUD アイコンが 1 つずつスプライトになっている。
 */
final class HungerIcons {
    private static final Identifier FOOD_EMPTY_SPRITE = Ids.mc("hud/food_empty");
    private static final Identifier FOOD_HALF_SPRITE = Ids.mc("hud/food_half");
    private static final Identifier FOOD_FULL_SPRITE = Ids.mc("hud/food_full");

    private HungerIcons() {}

    static void empty(Gfx gfx, int x, int y) {
        gfx.g.blitSprite(RenderPipelines.GUI_TEXTURED, FOOD_EMPTY_SPRITE, x, y, 9, 9);
    }

    static void full(Gfx gfx, int x, int y) {
        gfx.g.blitSprite(RenderPipelines.GUI_TEXTURED, FOOD_FULL_SPRITE, x, y, 9, 9);
    }

    static void half(Gfx gfx, int x, int y) {
        gfx.g.blitSprite(RenderPipelines.GUI_TEXTURED, FOOD_HALF_SPRITE, x, y, 9, 9);
    }
}
