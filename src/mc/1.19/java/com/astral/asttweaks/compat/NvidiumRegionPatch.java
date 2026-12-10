package com.astral.asttweaks.compat;

import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;

/**
 * Nvidium Chunk Fix の mixin が前提とするリージョン管理（RenderPipeline.removeRegion 等）が、
 * 入っている Nvidium にあるかどうかの判定。
 */
public final class NvidiumRegionPatch {
    // 0.1.12 で導入され、0.2.0 で Sodium 0.5 向けに作り直されている
    private static final String MIN_VERSION = "0.1.12-alpha";
    private static final String MAX_VERSION_EXCLUSIVE = "0.2.0-alpha";
    private static Boolean supported = null;

    private NvidiumRegionPatch() {}

    /**
     * Whether the installed Nvidium matches the internals the Nvidium Chunk Fix mixins patch.
     * Only uses loader metadata (no Nvidium classes), so it is safe to call from a mixin plugin.
     */
    public static boolean isSupported() {
        if (supported == null) {
            supported = detect();
        }
        return supported;
    }

    private static boolean detect() {
        FabricLoader loader = FabricLoader.getInstance();
        Optional<ModContainer> nvidium = loader.getModContainer("nvidium");
        if (nvidium.isEmpty() || !loader.isModLoaded("sodium")) {
            return false;
        }
        Version version = nvidium.get().getMetadata().getVersion();
        try {
            return version.compareTo(SemanticVersion.parse(MIN_VERSION)) >= 0
                    && version.compareTo(SemanticVersion.parse(MAX_VERSION_EXCLUSIVE)) < 0;
        } catch (VersionParsingException e) {
            return false;
        }
    }
}
