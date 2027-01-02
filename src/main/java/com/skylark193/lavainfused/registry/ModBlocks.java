package com.skylark193.lavainfused.registry;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.world.item.BlockItem;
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

    public static final DeferredItem<BlockItem> LAVA_INFUSED_STONE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_STONE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_COBBLESTONE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_COBBLESTONE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_DEEPSLATE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_DEEPSLATE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_COBBLED_DEEPSLATE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_COBBLED_DEEPSLATE);

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}
