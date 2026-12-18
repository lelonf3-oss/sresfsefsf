package com.fivefold.item;

import static com.fivefold.FivefoldMod.id;

import com.fivefold.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public final class ModItems {
    private ModItems() {}

    public static final Item LOCK = Registry.register(Registries.ITEM, id("lock"),
            new Item(new Item.Settings().maxCount(16)));
    public static final Item KEY = Registry.register(Registries.ITEM, id("key"),
            new KeyItem(new Item.Settings().maxCount(1)));
    public static final Item ROPE_LADDER = Registry.register(Registries.ITEM, id("rope_ladder"),
            new RopeLadderItem(new Item.Settings().maxCount(16)));
    public static final Item LOG_PEELER = Registry.register(Registries.ITEM, id("log_peeler"),
            new BlockItem(ModBlocks.LOG_PEELER, new Item.Settings()));

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, id("main"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(LOCK))
                    .displayName(Text.translatable("itemGroup.fivefold"))
                    .entries((ctx, entries) -> {
                        entries.add(LOCK);
                        entries.add(LOG_PEELER);
                        entries.add(ROPE_LADDER);
                    })
                    .build());

    public static void init() {}

    public static ItemStack makeKey(String lockId) {
        ItemStack key = new ItemStack(KEY);
        NbtCompound nbt = new NbtCompound();
        nbt.putString("LockId", lockId);
        key.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        return key;
    }

    public static String keyId(ItemStack key) {
        NbtComponent c = key.get(DataComponentTypes.CUSTOM_DATA);
        return c == null ? "" : c.copyNbt().getString("LockId");
    }
}
