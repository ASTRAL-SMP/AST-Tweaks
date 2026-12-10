package com.astral.asttweaks.feature.lavahighlight;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.world.level.material.Fluids;

/**
 * 溶岩の描画に色付けを差し込む。1.20.1 以前は FluidRenderHandler を登録する。
 */
final class LavaRenderHook {
    private LavaRenderHook() {}

    static void register(LavaHighlightConfig config) {
        // Register handler after client starts (when textures are available)
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            LavaFluidRenderHandler customHandler = new LavaFluidRenderHandler(config);
            FluidRenderHandlerRegistry.INSTANCE.register(Fluids.LAVA, customHandler);
            FluidRenderHandlerRegistry.INSTANCE.register(Fluids.FLOWING_LAVA, customHandler);
        });
    }
}
