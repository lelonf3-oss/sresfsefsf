package com.fivefold.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import net.minecraft.item.ItemStack;

/** Vanilla refuses to save stacks above 99 (count codec is limited to 1..99). Lift that limit. */
@Mixin(ItemStack.class)
public abstract class ItemStackCodecMixin {
    @ModifyConstant(method = {"<clinit>", "/lambda\\$static\\$\\d+/"}, constant = @Constant(intValue = 99))
    private static int fivefold$liftCountLimit(int original) {
        return Integer.MAX_VALUE;
    }
}
