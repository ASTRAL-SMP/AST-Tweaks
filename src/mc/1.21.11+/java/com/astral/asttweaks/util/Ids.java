package com.astral.asttweaks.util;

import net.minecraft.resources.Identifier;

/**
 * Identifier（1.21.4 以前は ResourceLocation）の生成。
 */
public final class Ids {
    private Ids() {}

    public static Identifier of(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    public static Identifier mc(String path) {
        return Identifier.withDefaultNamespace(path);
    }
}
