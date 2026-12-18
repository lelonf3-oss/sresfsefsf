package com.fivefold.block;

import static com.fivefold.FivefoldMod.id;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

public final class ModBlocks {
    private ModBlocks() {}

    public static final Block LOG_PEELER = Registry.register(Registries.BLOCK, id("log_peeler"),
            new PeelerBlock(AbstractBlock.Settings.create().strength(3.5f).requiresTool()
                    .sounds(BlockSoundGroup.METAL)));

    public static final BlockEntityType<PeelerBlockEntity> PEELER_BE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, id("log_peeler"),
            BlockEntityType.Builder.create(PeelerBlockEntity::new, LOG_PEELER).build(null));

    public static final Block ROPE_LADDER = Registry.register(Registries.BLOCK, id("rope_ladder"),
            new RopeLadderBlock(AbstractBlock.Settings.create().strength(0.4f).sounds(BlockSoundGroup.WOOL)
                    .nonOpaque().noCollision().dropsNothing().pistonBehavior(PistonBehavior.DESTROY)));

    public static void init() {}
}
