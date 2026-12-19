package com.astral.asttweaks.feature.lavahighlight;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

/**
 * 溶岩の描画に色付けを差し込む。1.21 系はバニラと同じテクスチャの FluidRenderHandler を登録し、色だけ変える。
 */
final class LavaRenderHook {
    private LavaRenderHook() {}

    static void register(LavaHighlightConfig config) {
        FluidRenderHandlerRegistry.INSTANCE.register(Fluids.LAVA, Fluids.FLOWING_LAVA,
                new SimpleFluidRenderHandler(SimpleFluidRenderHandler.LAVA_STILL, SimpleFluidRenderHandler.LAVA_FLOWING) {
                    @Override
                    public int getFluidColor(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos, FluidState state) {
                        return config.tintColor(state.isSource());
                    }
                });
    }
}
