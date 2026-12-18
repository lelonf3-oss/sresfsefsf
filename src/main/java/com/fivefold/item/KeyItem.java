package com.fivefold.item;

import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class KeyItem extends Item {
    public KeyItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        String id = ModItems.keyId(stack);
        if (id.isEmpty()) {
            tooltip.add(Text.translatable("tooltip.fivefold.key_blank").formatted(Formatting.GRAY));
        } else {
            tooltip.add(Text.translatable("tooltip.fivefold.key_id", id.substring(0, 8)).formatted(Formatting.GRAY));
        }
    }
}
