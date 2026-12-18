package com.fivefold.block;

import com.fivefold.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Looks and climbs like a vanilla ladder (tagged minecraft:climbable) but needs no support block. */
public class RopeLadderBlock extends Block {
    public static final MapCodec<RopeLadderBlock> CODEC = createCodec(RopeLadderBlock::new);
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    private static final VoxelShape NORTH_SHAPE = Block.createCuboidShape(0, 0, 13, 16, 16, 16);
    private static final VoxelShape SOUTH_SHAPE = Block.createCuboidShape(0, 0, 0, 16, 16, 3);
    private static final VoxelShape WEST_SHAPE = Block.createCuboidShape(13, 0, 0, 16, 16, 16);
    private static final VoxelShape EAST_SHAPE = Block.createCuboidShape(0, 0, 0, 3, 16, 16);

    public RopeLadderBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case NORTH -> NORTH_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            default -> EAST_SHAPE;
        };
    }

    @Override
    public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (!world.isClient) {
            for (int dir : new int[] {1, -1}) {
                for (int i = 1; i < 1024; i++) {
                    BlockPos p = pos.up(dir * i);
                    if (!world.getBlockState(p).isOf(this)) break;
                    world.removeBlock(p, false);
                }
            }
            if (!player.isCreative()) {
                Block.dropStack(world, pos, new ItemStack(ModItems.ROPE_LADDER));
            }
        }
        return super.onBreak(world, pos, state, player);
    }
}
