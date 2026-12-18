package com.fivefold.mixin;

import com.fivefold.FivefoldConfig;
import net.minecraft.entity.player.PlayerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Picking up items must also respect the larger stack size. */
@Mixin(PlayerInventory.class)
public abstract class PlayerInventoryMixin {
    @Redirect(method = "addStack(ILnet/minecraft/item/ItemStack;)I", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerInventory;getMaxCountPerStack()I"))
    private int fivefold$unlimitedPickup(PlayerInventory self) {
        return FivefoldConfig.get().stackSizeEnabled ? Integer.MAX_VALUE / 2 : 99;
    }
}
