package com.astral.asttweaks.util;

import net.minecraft.resources.Identifier;

/**
 * Identifier（1.21.11 以前は Identifier）の生成。1.21 からコンストラクタが非公開になった。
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
