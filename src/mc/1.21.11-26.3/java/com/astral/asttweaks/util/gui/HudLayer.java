package com.astral.asttweaks.util.gui;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

/**
 * HUD に描画レイヤーを足す（HudElement のシグネチャが 26.4 で変わった）。
 */
public final class HudLayer {
    private HudLayer() {}

    public static void addLast(Identifier id, Consumer<Gfx> drawer) {
        HudElementRegistry.addLast(id, (graphics, deltaTracker) -> drawer.accept(new Gfx(graphics)));
    }
}
