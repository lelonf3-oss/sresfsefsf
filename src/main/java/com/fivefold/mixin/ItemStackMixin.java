package com.fivefold.mixin;

import com.fivefold.FivefoldConfig;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "getMaxCount", at = @At("RETURN"), cancellable = true)
    private void fivefold$customMaxCount(CallbackInfoReturnable<Integer> cir) {
        FivefoldConfig cfg = FivefoldConfig.get();
        if (cfg.stackSizeEnabled && cir.getReturnValue() == 64) {
            cir.setReturnValue(cfg.stackSize);
        }
    }
}
