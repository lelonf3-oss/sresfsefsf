package com.fivefold.lock;

import com.fivefold.FivefoldConfig;
import com.fivefold.item.ModItems;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Keys & locks: lock chests, barrels, shulker boxes, doors, trapdoors and fence gates. */
public final class LockEvents {
    private LockEvents() {}

    public static void register() {
        UseBlockCallback.EVENT.register(LockEvents::onUse);
        PlayerBlockBreakEvents.BEFORE.register(LockEvents::onBreak);
    }

    public static boolean lockable(BlockState s) {
        var b = s.getBlock();
        return b instanceof ChestBlock || b instanceof BarrelBlock || b instanceof ShulkerBoxBlock
                || b instanceof DoorBlock || b instanceof TrapdoorBlock || b instanceof FenceGateBlock;
    }

    /** All positions that share one lock (both halves of a double chest, lower half of a door). */
    private static List<BlockPos> related(BlockState s, BlockPos pos) {
        pos = pos.toImmutable();
        if (s.getBlock() instanceof DoorBlock && s.contains(DoorBlock.HALF)) {
            return List.of(s.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.down() : pos);
        }
        if (s.getBlock() instanceof ChestBlock && s.contains(ChestBlock.CHEST_TYPE)
                && s.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
            return List.of(pos, pos.offset(ChestBlock.getFacing(s)));
        }
        return List.of(pos);
    }

    private static BlockPos ownPos(BlockState s, BlockPos pos) {
        if (s.getBlock() instanceof DoorBlock && s.contains(DoorBlock.HALF)
                && s.get(DoorBlock.HALF) == DoubleBlockHalf.UPPER) {
            return pos.down();
        }
        return pos.toImmutable();
    }

    private static ItemStack pickKeyOrLock(PlayerEntity p) {
        ItemStack main = p.getMainHandStack();
        if (main.isOf(ModItems.KEY) || main.isOf(ModItems.LOCK)) return main;
        ItemStack off = p.getOffHandStack();
        if (off.isOf(ModItems.KEY) || off.isOf(ModItems.LOCK)) return off;
        return ItemStack.EMPTY;
    }

    private static void msg(PlayerEntity p, String key) {
        p.sendMessage(Text.translatable("message.fivefold." + key), true);
    }

    private static ActionResult onUse(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
        if (!FivefoldConfig.get().keysAndLocks || player.isSpectator() || hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (!lockable(state)) return ActionResult.PASS;

        ItemStack held = pickKeyOrLock(player);
        if (world.isClient) {
            return held.isEmpty() ? ActionResult.PASS : ActionResult.SUCCESS;
        }

        ServerWorld sw = (ServerWorld) world;
        LockData data = LockData.get(sw);
        List<BlockPos> rel = related(state, pos);
        LockData.Entry entry = data.find(rel);

        // --- Lock item: install a new lock and receive the matching key ---
        if (held.isOf(ModItems.LOCK)) {
            if (entry != null) {
                msg(player, "already_has_lock");
                return ActionResult.SUCCESS;
            }
            String id = UUID.randomUUID().toString();
            data.put(rel, id, true);
            if (!player.isCreative()) held.decrement(1);
            player.getInventory().offerOrDrop(ModItems.makeKey(id));
            world.playSound(null, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, SoundCategory.BLOCKS, 1f, 1.2f);
            msg(player, "lock_installed");
            return ActionResult.SUCCESS;
        }

        // --- Key item: lock / unlock (sneak = remove the lock) ---
        if (held.isOf(ModItems.KEY)) {
            if (entry == null) {
                msg(player, "no_lock_here");
                return ActionResult.SUCCESS;
            }
            if (!entry.id.equals(ModItems.keyId(held))) {
                world.playSound(null, pos, SoundEvents.BLOCK_CHEST_LOCKED, SoundCategory.BLOCKS, 1f, 1f);
                msg(player, "wrong_key");
                return ActionResult.SUCCESS;
            }
            if (player.isSneaking()) {
                data.removeAll(rel);
                player.getInventory().offerOrDrop(new ItemStack(ModItems.LOCK));
                world.playSound(null, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, SoundCategory.BLOCKS, 1f, 0.8f);
                msg(player, "lock_removed");
            } else if (entry.locked) {
                data.setLocked(rel, false);
                world.playSound(null, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, SoundCategory.BLOCKS, 1f, 1.2f);
                msg(player, "unlocked");
            } else {
                data.setLocked(rel, true);
                world.playSound(null, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, SoundCategory.BLOCKS, 1f, 1.2f);
                msg(player, "locked");
            }
            return ActionResult.SUCCESS;
        }

        // --- Anything else: blocked while locked ---
        if (entry == null || !entry.locked) return ActionResult.PASS;
        boolean placingBlocks = player.isSneaking()
                && (!player.getMainHandStack().isEmpty() || !player.getOffHandStack().isEmpty());
        if (placingBlocks) return ActionResult.PASS;
        world.playSound(null, pos, SoundEvents.BLOCK_CHEST_LOCKED, SoundCategory.BLOCKS, 1f, 1f);
        msg(player, "is_locked");
        return ActionResult.FAIL;
    }

    private static boolean onBreak(World world, PlayerEntity player, BlockPos pos, BlockState state, BlockEntity be) {
        if (world.isClient || !FivefoldConfig.get().keysAndLocks || !lockable(state)) return true;
        LockData data = LockData.get((ServerWorld) world);
        LockData.Entry entry = data.find(related(state, pos));
        if (entry == null) return true;
        boolean admin = player.isCreative() && player instanceof ServerPlayerEntity sp
                && sp.getCommandSource().hasPermissionLevel(2);
        if (entry.locked && !admin) {
            world.playSound(null, pos, SoundEvents.BLOCK_CHEST_LOCKED, SoundCategory.BLOCKS, 1f, 1f);
            msg(player, "cannot_break");
            return false;
        }
        data.remove(ownPos(state, pos));
        return true;
    }
}
