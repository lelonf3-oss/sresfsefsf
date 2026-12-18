package com.fivefold.mixin;

import com.fivefold.FivefoldConfig;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Slots normally hold at most 99 items; let the item's own max stack size decide instead. */
@Mixin(Slot.class)
public abstract class SlotMixin {
    @Inject(method = "getMaxItemCount()I", at = @At("RETURN"), cancellable = true)
    private void fivefold$unlimitedSlot(CallbackInfoReturnable<Integer> cir) {
        if (FivefoldConfig.get().stackSizeEnabled && cir.getReturnValue() >= 99) {
            cir.setReturnValue(Integer.MAX_VALUE);
        }
    }
}
