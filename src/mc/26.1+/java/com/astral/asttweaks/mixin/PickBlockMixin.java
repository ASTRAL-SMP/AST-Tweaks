package com.astral.asttweaks.mixin;

import com.astral.asttweaks.feature.pickprotect.PickBlockRedirect;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * バニラのピックブロックの直前で Pick Protect を挟む。処理の本体は PickBlockRedirect にある。
 */
@Mixin(Minecraft.class)
public abstract class PickBlockMixin {
    @Inject(method = "pickBlockOrEntity", at = @At("HEAD"), cancellable = true)
    private void asttweaks$onPickBlockOrEntity(CallbackInfo ci) {
        if (PickBlockRedirect.beforePick((Minecraft) (Object) this)) {
            ci.cancel();
        }
    }
}
