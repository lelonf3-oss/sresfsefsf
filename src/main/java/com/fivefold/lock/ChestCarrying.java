package com.fivefold.lock;

import com.fivefold.FivefoldConfig;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldEvents;

/** Breaking a filled chest/barrel with a Silk Touch axe keeps the contents inside the item. */
public final class ChestCarrying {
    private ChestCarrying() {}

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register(ChestCarrying::onBreak);
    }

    private static boolean onBreak(World world, PlayerEntity player, BlockPos pos, BlockState state, BlockEntity be) {
        if (world.isClient || !FivefoldConfig.get().chestCarrying) return true;
        if (!(be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity)) return true;

        ItemStack tool = player.getMainHandStack();
        if (!(tool.getItem() instanceof AxeItem)) return true;
        var silk = world.getRegistryManager().getWrapperOrThrow(RegistryKeys.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH);
        if (EnchantmentHelper.getLevel(silk, tool) <= 0) return true;

        Inventory inv = (Inventory) be;
        if (inv.isEmpty()) return true; // empty containers drop normally

        ItemStack drop = new ItemStack(state.getBlock().asItem());
        drop.applyComponentsFrom(be.createComponentMap()); // keeps a custom name
        NbtCompound nbt = be.createComponentlessNbt(world.getRegistryManager());
        BlockItem.setBlockEntityData(drop, be.getType(), nbt);

        for (int i = 0; i < inv.size(); i++) inv.setStack(i, ItemStack.EMPTY);
        world.syncWorldEvent(WorldEvents.BLOCK_BROKEN, pos, Block.getRawIdFromState(state));
        world.removeBlock(pos, false);
        Block.dropStack(world, pos, drop);
        tool.damage(1, player, EquipmentSlot.MAINHAND);
        return false; // we handled the break ourselves
    }
}
