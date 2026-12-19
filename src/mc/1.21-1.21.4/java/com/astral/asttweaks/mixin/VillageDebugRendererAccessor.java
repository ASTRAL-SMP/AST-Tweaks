package com.astral.asttweaks.mixin;

import java.util.Map;
import java.util.UUID;
import net.minecraft.client.renderer.debug.BrainDebugRenderer;
import net.minecraft.network.protocol.common.custom.BrainDebugPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BrainDebugRenderer.class)
public interface VillageDebugRendererAccessor {

    @Accessor("brainDumpsPerEntity")
    Map<UUID, BrainDebugPayload.BrainDump> getBrains();
}
