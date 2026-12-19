package com.astral.asttweaks.feature.lavahighlight;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluids;

/**
 * 溶岩の描画に色付けを差し込む。26.1 以降は色付け（tint source）付きの流体モデルを登録する。
 */
final class LavaRenderHook {
    private LavaRenderHook() {}

    static void register(LavaHighlightConfig config) {
        // Same textures as vanilla's lava model; only the tint source is added
        FluidModel.Unbaked lavaModel = new FluidModel.Unbaked(
                new Material(Identifier.withDefaultNamespace("block/lava_still")),
                new Material(Identifier.withDefaultNamespace("block/lava_flow")),
                null,
                new LavaTintSource(config));
        FluidRenderingRegistry.register(Fluids.LAVA, lavaModel);
        // 26.3 までは流水が別の流体（flowing_lava）。26.4 で LAVA にまとまった
        BuiltInRegistries.FLUID.getOptional(Identifier.withDefaultNamespace("flowing_lava"))
                .ifPresent(flowing -> FluidRenderingRegistry.register(flowing, lavaModel));
    }
}
