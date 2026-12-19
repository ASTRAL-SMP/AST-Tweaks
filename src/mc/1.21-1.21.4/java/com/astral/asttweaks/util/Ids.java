package com.astral.asttweaks.util;

import net.minecraft.resources.ResourceLocation;

/**
 * ResourceLocation（1.21.11 から Identifier）の生成。1.21 からコンストラクタが非公開になった。
 */
public final class Ids {
    private Ids() {}

    public static ResourceLocation of(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    public static ResourceLocation mc(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }
}
