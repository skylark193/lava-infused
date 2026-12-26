package com.skylark193.lavainfused.block;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.crusher.LavaCrusherTier;
import com.skylark193.lavainfused.furnace.LavaFurnaceTier;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.PoweredBlock;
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
    /** Ambient light emitted by every Lava-Infused block. */
    public static final int LIGHT_LEVEL = 4;

    /** Light emitted by a lit Lava-Infused furnace, matching the vanilla furnace. */
    public static final int LIT_FURNACE_LIGHT_LEVEL = 13;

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

    public static final DeferredBlock<DropExperienceBlock> LAVA_INFUSED_COAL_ORE = BLOCKS.registerBlock(
            "lava_infused_coal_ore",
            properties -> new DropExperienceBlock(UniformInt.of(0, 2), properties),
            () -> lavaInfusedProperties(Blocks.COAL_ORE));

    public static final DeferredBlock<DropExperienceBlock> LAVA_INFUSED_REDSTONE_ORE = BLOCKS.registerBlock(
            "lava_infused_redstone_ore",
            properties -> new DropExperienceBlock(UniformInt.of(1, 5), properties),
            () -> lavaInfusedProperties(Blocks.REDSTONE_ORE));

    public static final DeferredBlock<DropExperienceBlock> LAVA_INFUSED_LAPIS_ORE = BLOCKS.registerBlock(
            "lava_infused_lapis_ore",
            properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties),
            () -> lavaInfusedProperties(Blocks.LAPIS_ORE));

    public static final DeferredBlock<DropExperienceBlock> LAVA_INFUSED_DIAMOND_ORE = BLOCKS.registerBlock(
            "lava_infused_diamond_ore",
            properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties),
            () -> lavaInfusedProperties(Blocks.DIAMOND_ORE));

    public static final DeferredBlock<Block> LAVA_INFUSED_COAL_BLOCK = BLOCKS.registerBlock(
            "lava_infused_coal_block",
            Block::new,
            () -> lavaInfusedProperties(Blocks.COAL_BLOCK));

    public static final DeferredBlock<PoweredBlock> LAVA_INFUSED_REDSTONE_BLOCK = BLOCKS.registerBlock(
            "lava_infused_redstone_block",
            PoweredBlock::new,
            () -> lavaInfusedProperties(Blocks.REDSTONE_BLOCK));

    public static final DeferredBlock<Block> LAVA_INFUSED_LAPIS_BLOCK = BLOCKS.registerBlock(
            "lava_infused_lapis_block",
            Block::new,
            () -> lavaInfusedProperties(Blocks.LAPIS_BLOCK));

    public static final DeferredBlock<Block> LAVA_INFUSED_DIAMOND_BLOCK = BLOCKS.registerBlock(
            "lava_infused_diamond_block",
            Block::new,
            () -> lavaInfusedProperties(Blocks.DIAMOND_BLOCK));

    public static final DeferredBlock<LavaFurnaceBlock> LAVA_INFUSED_FURNACE = registerFurnace(LavaFurnaceTier.BASE);

    public static final DeferredBlock<LavaFurnaceBlock> IRON_LAVA_INFUSED_FURNACE = registerFurnace(LavaFurnaceTier.IRON);

    public static final DeferredBlock<LavaFurnaceBlock> GOLD_LAVA_INFUSED_FURNACE = registerFurnace(LavaFurnaceTier.GOLD);

    public static final DeferredBlock<LavaFurnaceBlock> DIAMOND_LAVA_INFUSED_FURNACE = registerFurnace(LavaFurnaceTier.DIAMOND);

    public static final DeferredBlock<LavaCrusherBlock> LAVA_INFUSED_CRUSHER = registerCrusher(LavaCrusherTier.BASE);

    public static final DeferredBlock<LavaCrusherBlock> IRON_LAVA_INFUSED_CRUSHER = registerCrusher(LavaCrusherTier.IRON);

    public static final DeferredBlock<LavaCrusherBlock> GOLD_LAVA_INFUSED_CRUSHER = registerCrusher(LavaCrusherTier.GOLD);

    public static final DeferredBlock<LavaCrusherBlock> DIAMOND_LAVA_INFUSED_CRUSHER = registerCrusher(LavaCrusherTier.DIAMOND);

    private ModBlocks() {}

    /** Returns the registered furnace block for the given tier. */
    public static DeferredBlock<LavaFurnaceBlock> furnace(LavaFurnaceTier tier) {
        return switch (tier) {
            case BASE -> LAVA_INFUSED_FURNACE;
            case IRON -> IRON_LAVA_INFUSED_FURNACE;
            case GOLD -> GOLD_LAVA_INFUSED_FURNACE;
            case DIAMOND -> DIAMOND_LAVA_INFUSED_FURNACE;
        };
    }

    private static DeferredBlock<LavaFurnaceBlock> registerFurnace(LavaFurnaceTier tier) {
        return BLOCKS.registerBlock(
                tier.id(),
                properties -> new LavaFurnaceBlock(tier, properties),
                ModBlocks::furnaceProperties);
    }

    /** Returns the registered crusher block for the given tier. */
    public static DeferredBlock<LavaCrusherBlock> crusher(LavaCrusherTier tier) {
        return switch (tier) {
            case BASE -> LAVA_INFUSED_CRUSHER;
            case IRON -> IRON_LAVA_INFUSED_CRUSHER;
            case GOLD -> GOLD_LAVA_INFUSED_CRUSHER;
            case DIAMOND -> DIAMOND_LAVA_INFUSED_CRUSHER;
        };
    }

    private static DeferredBlock<LavaCrusherBlock> registerCrusher(LavaCrusherTier tier) {
        return BLOCKS.registerBlock(
                tier.id(),
                properties -> new LavaCrusherBlock(tier, properties),
                ModBlocks::furnaceProperties);
    }

    /**
     * Copies the vanilla furnace's break/explosion/sound properties while
     * emitting ambient Lava-Infused light when unlit and vanilla furnace light
     * when actively smelting.
     */
    @SuppressWarnings("deprecation")
    private static BlockBehaviour.Properties furnaceProperties() {
        return BlockBehaviour.Properties.ofLegacyCopy(Blocks.FURNACE)
                .lightLevel(state -> state.getValue(AbstractFurnaceBlock.LIT)
                        ? LIT_FURNACE_LIGHT_LEVEL
                        : LIGHT_LEVEL);
    }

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
