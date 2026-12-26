package com.skylark193.lavainfused.block;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Block registrations for Lava-Infused content.
 *
 * <p>Each block copies its vanilla counterpart's properties and adds the mod's
 * light level and placement rules.</p>
 */
public final class ModBlocks {
    /** Light emitted by every Lava-Infused block. */
    public static final int LIGHT_LEVEL = 4;

    /** Deferred register for all mod blocks. */
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(LavaInfused.MODID);

    public static final DeferredBlock<Block> LAVA_INFUSED_STONE = BLOCKS.registerBlock(
            "lava_infused_stone",
            Block::new,
            () -> lavaInfusedProperties(Blocks.STONE));

    public static final DeferredBlock<Block> LAVA_INFUSED_COBBLESTONE = BLOCKS.registerBlock(
            "lava_infused_cobblestone",
            Block::new,
            () -> lavaInfusedProperties(Blocks.COBBLESTONE));

    public static final DeferredBlock<RotatedPillarBlock> LAVA_INFUSED_DEEPSLATE = BLOCKS.registerBlock(
            "lava_infused_deepslate",
            RotatedPillarBlock::new,
            () -> lavaInfusedProperties(Blocks.DEEPSLATE));

    public static final DeferredBlock<Block> LAVA_INFUSED_COBBLED_DEEPSLATE = BLOCKS.registerBlock(
            "lava_infused_cobbled_deepslate",
            Block::new,
            () -> lavaInfusedProperties(Blocks.COBBLED_DEEPSLATE));

    private ModBlocks() {}

    /**
     * Copies a vanilla block's behaviour while keeping this mod's description
     * id and emitting {@link #LIGHT_LEVEL} light.
     *
     * <p>{@code ofFullCopy} would also copy the vanilla description id and make
     * these blocks use vanilla translation keys, so the legacy copy is used.</p>
     */
    @SuppressWarnings("deprecation")
    private static BlockBehaviour.Properties lavaInfusedProperties(Block vanilla) {
        return BlockBehaviour.Properties.ofLegacyCopy(vanilla).lightLevel(state -> LIGHT_LEVEL);
    }
}
