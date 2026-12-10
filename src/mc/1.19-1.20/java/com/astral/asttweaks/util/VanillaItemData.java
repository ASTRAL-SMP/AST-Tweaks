package com.astral.asttweaks.util;

import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;

/**
 * Item components and static tags are bound only when a world's data is loaded, so on
 * the title screen item lists would be empty. Before opening such a screen there, this
 * loads the vanilla data pack the same way vanilla's "Create New World" screen does
 * (which also binds them as a side effect).
 * 1.20.1 以前はアイテムデータが常に利用できるので、単に画面を開くだけ。
 */
public final class VanillaItemData {

    private VanillaItemData() {}

    /** 1.20.1 以前はアイテムデータが常に利用できる */
    public static boolean componentsBound(Item item) {
        return true;
    }

    /**
     * Opens the screen built by {@code factory} (given the current screen as parent),
     * loading vanilla item data first if no world has been loaded yet.
     */
    public static void open(Function<Screen, Screen> factory) {
        open(factory, false);
    }

    /**
     * Like {@link #open(Function)}; with {@code needsRegistries} the vanilla registries are
     * also loaded when outside a world (e.g. after leaving one), for {@link #registries()}.
     */
    public static void open(Function<Screen, Screen> factory, boolean needsRegistries) {
        Screen parent = McClient.screen();
        McClient.setScreen(factory.apply(parent));
    }

    /**
     * Registries loaded by {@link #open} while outside a world; null once a world is joined
     * (and always null before 26.1).
     */
    public static RegistryAccess registries() {
        return null;
    }

}
