package com.astral.asttweaks.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * 1.20 で名前が変わった Entity のアクセサ。1.19 と 1.20 の両方で使うコード（src/mc/1.19-1.20）から呼ぶ。
 */
public final class EntityCompat {
    private EntityCompat() {}

    public static Level level(Entity entity) {
        return entity.getLevel();
    }

    public static boolean onGround(Entity entity) {
        return entity.isOnGround();
    }
}
