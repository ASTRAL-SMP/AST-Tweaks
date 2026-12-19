package com.astral.asttweaks.util;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;

/**
 * 食料情報のバージョン差分を吸収する。1.20.5 から食料はデータコンポーネントになった。
 */
public final class Foods {
    private Foods() {}

    public static FoodProperties of(ItemStack stack) {
        return stack.get(DataComponents.FOOD);
    }

    public static FoodProperties of(Item item) {
        return ItemDisplay.componentsBound(item) ? item.components().get(DataComponents.FOOD) : null;
    }

    public static int nutrition(FoodProperties food) {
        return food.nutrition();
    }

    /** 回復する満腹度（隠し満腹度）。旧版は nutrition * modifier * 2 で求める */
    public static float saturation(FoodProperties food) {
        return food.saturation();
    }
}
