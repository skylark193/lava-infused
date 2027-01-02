package com.skylark193.lavainfused.registry;

import java.util.List;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.furnace.FurnaceTier;
import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceBlock;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(LavaInfused.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LavaInfused.MODID);

    public static final DeferredBlock<Block> LAVA_INFUSED_STONE = BLOCKS.registerSimpleBlock(
            "lava_infused_stone",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_COBBLESTONE = BLOCKS.registerSimpleBlock(
            "lava_infused_cobblestone",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_DEEPSLATE = BLOCKS.registerSimpleBlock(
            "lava_infused_deepslate",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_COBBLED_DEEPSLATE = BLOCKS.registerSimpleBlock(
            "lava_infused_cobbled_deepslate",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLED_DEEPSLATE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> LAVA_INFUSED_FURNACE = registerFurnaceBlock(FurnaceTier.BASE);
    public static final DeferredBlock<Block> IRON_LAVA_INFUSED_FURNACE = registerFurnaceBlock(FurnaceTier.IRON);
    public static final DeferredBlock<Block> GOLD_LAVA_INFUSED_FURNACE = registerFurnaceBlock(FurnaceTier.GOLD);
    public static final DeferredBlock<Block> DIAMOND_LAVA_INFUSED_FURNACE = registerFurnaceBlock(FurnaceTier.DIAMOND);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_STONE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_STONE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_COBBLESTONE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_COBBLESTONE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_DEEPSLATE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_DEEPSLATE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_COBBLED_DEEPSLATE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_COBBLED_DEEPSLATE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_FURNACE);
    public static final DeferredItem<BlockItem> IRON_LAVA_INFUSED_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(IRON_LAVA_INFUSED_FURNACE);
    public static final DeferredItem<BlockItem> GOLD_LAVA_INFUSED_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(GOLD_LAVA_INFUSED_FURNACE);
    public static final DeferredItem<BlockItem> DIAMOND_LAVA_INFUSED_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(DIAMOND_LAVA_INFUSED_FURNACE);

    private ModBlocks() {
    }

    private static DeferredBlock<Block> registerFurnaceBlock(FurnaceTier tier) {
        return BLOCKS.registerBlock(
                tier.blockId(),
                properties -> new LavaInfusedFurnaceBlock(tier, properties),
                () -> BlockBehaviour.Properties.ofFullCopy(Blocks.FURNACE)
                        .lightLevel(state -> state.getValue(AbstractFurnaceBlock.LIT) ? 13 : 4)
                        .requiresCorrectToolForDrops());
    }

    public static DeferredBlock<Block> furnaceBlockFor(FurnaceTier tier) {
        return switch (tier) {
            case BASE -> LAVA_INFUSED_FURNACE;
            case IRON -> IRON_LAVA_INFUSED_FURNACE;
            case GOLD -> GOLD_LAVA_INFUSED_FURNACE;
            case DIAMOND -> DIAMOND_LAVA_INFUSED_FURNACE;
        };
    }

    public static DeferredItem<BlockItem> furnaceItemFor(FurnaceTier tier) {
        return switch (tier) {
            case BASE -> LAVA_INFUSED_FURNACE_ITEM;
            case IRON -> IRON_LAVA_INFUSED_FURNACE_ITEM;
            case GOLD -> GOLD_LAVA_INFUSED_FURNACE_ITEM;
            case DIAMOND -> DIAMOND_LAVA_INFUSED_FURNACE_ITEM;
        };
    }

    public static List<DeferredBlock<Block>> furnaceBlocks() {
        return List.of(LAVA_INFUSED_FURNACE, IRON_LAVA_INFUSED_FURNACE, GOLD_LAVA_INFUSED_FURNACE, DIAMOND_LAVA_INFUSED_FURNACE);
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}
