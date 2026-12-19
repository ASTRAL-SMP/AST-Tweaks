package com.astral.asttweaks.feature.pickprotect;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * バニラのピックブロックがスタックを決める手順のうち、バージョンで違う部分。
 * 1.21.4 より前は、エンティティをピックできるのはクリエイティブだけ。
 */
final class PickBlockRules {
    private PickBlockRules() {}

    static boolean isCreative(LocalPlayer player) {
        return player.getAbilities().instabuild;
    }

    static boolean isControlDown(Minecraft client) {
        return Screen.hasControlDown();
    }

    /** ブロックをピックしたときに得られるスタック */
    static ItemStack blockStack(BlockState state, Level world, BlockPos pos, boolean includeData) {
        return state.getBlock().getCloneItemStack(world, pos, state);
    }

    /** エンティティをピックできるか */
    static boolean canPickEntity(boolean creative) {
        return creative;
    }
}
