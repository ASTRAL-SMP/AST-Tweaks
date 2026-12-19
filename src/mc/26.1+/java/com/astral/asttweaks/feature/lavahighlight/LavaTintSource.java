package com.astral.asttweaks.feature.lavahighlight;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tints lava source / flowing blocks. Used by both the vanilla fluid renderer and Sodium,
 * which reads the tint source of the registered fluid model.
 */
public class LavaTintSource implements BlockTintSource {
    private final LavaHighlightConfig config;

    public LavaTintSource(LavaHighlightConfig config) {
        this.config = config;
    }

    @Override
    public int color(BlockState state) {
        return config.tintColor(state.getFluidState().isSource());
    }
}
