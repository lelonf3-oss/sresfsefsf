package com.fivefold.item;

import com.fivefold.FivefoldConfig;
import com.fivefold.block.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * One rope ladder unrolls completely in one go, down to the ground or up to the ceiling.
 * - Click the top of a block: it grows upward. Click the underside of a block: it hangs down.
 * - Click the side of a block: looking down = hangs down, looking up = grows up.
 * - Right-click in the air: unrolls in front of you in the direction you look (down/up).
 */
public class RopeLadderItem extends Item {
    public RopeLadderItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext ctx) {
        Direction side = ctx.getSide();
        PlayerEntity player = ctx.getPlayer();
        int dir;
        if (side == Direction.UP) dir = 1;
        else if (side == Direction.DOWN) dir = -1;
        else dir = (player != null && player.getPitch() > 0) ? -1 : 1;
        BlockPos start = ctx.getBlockPos().offset(side);
        Direction facing = side.getAxis().isHorizontal() ? side
                : (player != null ? player.getHorizontalFacing().getOpposite() : Direction.NORTH);
        return unroll(ctx.getWorld(), player, ctx.getStack(), start, dir, facing);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        int dir = user.getPitch() > 0 ? -1 : 1;
        BlockPos start = user.getBlockPos().offset(user.getHorizontalFacing());
        if (dir > 0) start = start.up();
        ActionResult r = unroll(world, user, stack, start, dir, user.getHorizontalFacing().getOpposite());
        return switch (r) {
            case SUCCESS -> TypedActionResult.success(stack, world.isClient());
            default -> TypedActionResult.fail(stack);
        };
    }

    private ActionResult unroll(World world, PlayerEntity player, ItemStack stack, BlockPos start, int dir, Direction facing) {
        if (!FivefoldConfig.get().ropeLadder) {
            if (player != null && !world.isClient) player.sendMessage(Text.translatable("message.fivefold.feature_disabled"), true);
            return ActionResult.FAIL;
        }
        if (world.isClient) return ActionResult.SUCCESS;

        int max = FivefoldConfig.get().ropeMaxLength;
        BlockState rope = ModBlocks.ROPE_LADDER.getDefaultState().with(com.fivefold.block.RopeLadderBlock.FACING, facing);
        int placed = 0;
        for (int i = 0; i < max; i++) {
            BlockPos p = start.up(dir * i);
            if (world.isOutOfHeightLimit(p)) break;
            BlockState existing = world.getBlockState(p);
            if (!(existing.isAir() || existing.isReplaceable())) break;
            world.setBlockState(p, rope);
            placed++;
        }
        if (placed == 0) {
            if (player != null) player.sendMessage(Text.translatable("message.fivefold.no_space"), true);
            return ActionResult.FAIL;
        }
        world.playSound(null, start, SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.BLOCKS, 1f, 0.9f);
        if (player == null || !player.isCreative()) stack.decrement(1);
        return ActionResult.SUCCESS;
    }
}
