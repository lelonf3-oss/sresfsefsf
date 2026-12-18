package com.fivefold.block;

import com.fivefold.FivefoldConfig;
import com.fivefold.mixin.AxeItemAccessor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * 27 slots. Put logs into any slot (or use a hopper); they are stripped one by one,
 * four per second. Hoppers can only extract finished (non-strippable) items.
 */
public class PeelerBlockEntity extends BlockEntity implements SidedInventory, NamedScreenHandlerFactory {
    private static final int SIZE = 27;
    private static final int TICKS_PER_LOG = 5;

    private final DefaultedList<ItemStack> items = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
    private int cooldown = 0;

    public PeelerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.PEELER_BE, pos, state);
    }

    /** The stripped item for a strippable log/wood item, or null. */
    @Nullable
    public static Item strippedOf(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem bi)) return null;
        Block out = AxeItemAccessor.fivefold$getStrippedBlocks().get(bi.getBlock());
        return out == null ? null : out.asItem();
    }

    public static void tick(World world, BlockPos pos, BlockState state, PeelerBlockEntity be) {
        if (world.isClient || !FivefoldConfig.get().logPeeler) return;
        if (++be.cooldown < TICKS_PER_LOG) return;
        be.cooldown = 0;
        for (ItemStack s : be.items) {
            Item out = strippedOf(s);
            if (out == null) continue;
            s.decrement(1);
            if (be.tryInsert(new ItemStack(out))) {
                be.markDirty();
            } else {
                s.increment(1); // no room for the result
            }
            return;
        }
    }

    private boolean tryInsert(ItemStack stack) {
        for (ItemStack s : items) {
            if (!s.isEmpty() && ItemStack.areItemsAndComponentsEqual(s, stack) && s.getCount() < s.getMaxCount()) {
                s.increment(1);
                return true;
            }
        }
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, stack);
                return true;
            }
        }
        return false;
    }

    // ---------- persistence ----------
    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        super.readNbt(nbt, lookup);
        items.clear();
        for (int i = 0; i < SIZE; i++) items.add(ItemStack.EMPTY);
        Inventories.readNbt(nbt, items, lookup);
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        super.writeNbt(nbt, lookup);
        Inventories.writeNbt(nbt, items, lookup);
    }

    // ---------- screen ----------
    @Override
    public Text getDisplayName() {
        return Text.translatable("container.fivefold.log_peeler");
    }

    @Nullable
    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return GenericContainerScreenHandler.createGeneric9x3(syncId, playerInventory, this);
    }

    // ---------- inventory ----------
    @Override
    public int size() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) if (!s.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getStack(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack r = Inventories.splitStack(items, slot, amount);
        if (!r.isEmpty()) markDirty();
        return r;
    }

    @Override
    public ItemStack removeStack(int slot) {
        return Inventories.removeStack(items, slot);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > stack.getMaxCount()) stack.setCount(stack.getMaxCount());
        markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return Inventory.canPlayerUse(this, player);
    }

    @Override
    public void clear() {
        items.clear();
        for (int i = 0; i < SIZE; i++) items.add(ItemStack.EMPTY);
    }

    // ---------- hopper support ----------
    @Override
    public int[] getAvailableSlots(Direction side) {
        int[] all = new int[SIZE];
        for (int i = 0; i < SIZE; i++) all[i] = i;
        return all;
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        return strippedOf(stack) != null;
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        return strippedOf(stack) == null;
    }
}
