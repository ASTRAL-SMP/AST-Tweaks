package com.astral.asttweaks.util;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 食料情報のバージョン差分を吸収する。1.20.5 から食料はデータコンポーネントになった。
 */
public final class Foods {
    private Foods() {}

    public static FoodProperties of(ItemStack stack) {
        return stack.getItem().getFoodProperties();
    }

    public static FoodProperties of(Item item) {
        return item.getFoodProperties();
    }

    public static int nutrition(FoodProperties food) {
        return food.getNutrition();
    }

    /** 回復する満腹度（隠し満腹度）。旧版は nutrition * modifier * 2 で求める */
    public static float saturation(FoodProperties food) {
        return food.getNutrition() * food.getSaturationModifier() * 2.0f;
    }
}
