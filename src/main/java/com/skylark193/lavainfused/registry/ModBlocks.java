package com.skylark193.lavainfused.registry;

import java.util.List;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.crusher.CrusherTier;
import com.skylark193.lavainfused.crusher.LavaInfusedCrusherBlock;
import com.skylark193.lavainfused.furnace.FurnaceTier;
import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceBlock;
import com.skylark193.lavainfused.infuser.InfuserTier;
import com.skylark193.lavainfused.infuser.LavaInfusedInfuserBlock;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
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
    public static final DeferredBlock<Block> LAVA_INFUSED_SMOOTH_STONE = BLOCKS.registerSimpleBlock(
            "lava_infused_smooth_stone",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_STONE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> LAVA_INFUSED_COAL_ORE = BLOCKS.registerSimpleBlock(
            "lava_infused_coal_ore",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.COAL_ORE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_REDSTONE_ORE = BLOCKS.registerSimpleBlock(
            "lava_infused_redstone_ore",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_ORE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_LAPIS_ORE = BLOCKS.registerSimpleBlock(
            "lava_infused_lapis_ore",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.LAPIS_ORE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_DIAMOND_ORE = BLOCKS.registerSimpleBlock(
            "lava_infused_diamond_ore",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_ORE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_IRON_ORE = BLOCKS.registerSimpleBlock(
            "lava_infused_iron_ore",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_GOLD_ORE = BLOCKS.registerSimpleBlock(
            "lava_infused_gold_ore",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_ORE)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> LAVA_INFUSED_COAL_BLOCK = BLOCKS.registerSimpleBlock(
            "lava_infused_coal_block",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.COAL_BLOCK)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_REDSTONE_BLOCK = BLOCKS.registerSimpleBlock(
            "lava_infused_redstone_block",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_BLOCK)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_LAPIS_BLOCK = BLOCKS.registerSimpleBlock(
            "lava_infused_lapis_block",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.LAPIS_BLOCK)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_DIAMOND_BLOCK = BLOCKS.registerSimpleBlock(
            "lava_infused_diamond_block",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_BLOCK)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_IRON_BLOCK = BLOCKS.registerSimpleBlock(
            "lava_infused_iron_block",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
                    .lightLevel(state -> 4)
                    .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LAVA_INFUSED_GOLD_BLOCK = BLOCKS.registerSimpleBlock(
            "lava_infused_gold_block",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK)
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
    public static final DeferredItem<BlockItem> LAVA_INFUSED_SMOOTH_STONE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_SMOOTH_STONE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_COAL_ORE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_COAL_ORE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_REDSTONE_ORE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_REDSTONE_ORE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_LAPIS_ORE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_LAPIS_ORE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_DIAMOND_ORE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_DIAMOND_ORE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_IRON_ORE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_IRON_ORE);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_GOLD_ORE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_GOLD_ORE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_COAL_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_COAL_BLOCK);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_REDSTONE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_REDSTONE_BLOCK);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_LAPIS_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_LAPIS_BLOCK);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_DIAMOND_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_DIAMOND_BLOCK);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_IRON_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_IRON_BLOCK);
    public static final DeferredItem<BlockItem> LAVA_INFUSED_GOLD_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_GOLD_BLOCK);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_FURNACE);
    public static final DeferredItem<BlockItem> IRON_LAVA_INFUSED_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(IRON_LAVA_INFUSED_FURNACE);
    public static final DeferredItem<BlockItem> GOLD_LAVA_INFUSED_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(GOLD_LAVA_INFUSED_FURNACE);
    public static final DeferredItem<BlockItem> DIAMOND_LAVA_INFUSED_FURNACE_ITEM = ITEMS.registerSimpleBlockItem(DIAMOND_LAVA_INFUSED_FURNACE);

    public static final DeferredBlock<Block> LAVA_INFUSED_CRUSHER = registerCrusherBlock(CrusherTier.BASE);
    public static final DeferredBlock<Block> IRON_LAVA_INFUSED_CRUSHER = registerCrusherBlock(CrusherTier.IRON);
    public static final DeferredBlock<Block> GOLD_LAVA_INFUSED_CRUSHER = registerCrusherBlock(CrusherTier.GOLD);
    public static final DeferredBlock<Block> DIAMOND_LAVA_INFUSED_CRUSHER = registerCrusherBlock(CrusherTier.DIAMOND);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_CRUSHER_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSED_CRUSHER);
    public static final DeferredItem<BlockItem> IRON_LAVA_INFUSED_CRUSHER_ITEM = ITEMS.registerSimpleBlockItem(IRON_LAVA_INFUSED_CRUSHER);
    public static final DeferredItem<BlockItem> GOLD_LAVA_INFUSED_CRUSHER_ITEM = ITEMS.registerSimpleBlockItem(GOLD_LAVA_INFUSED_CRUSHER);
    public static final DeferredItem<BlockItem> DIAMOND_LAVA_INFUSED_CRUSHER_ITEM = ITEMS.registerSimpleBlockItem(DIAMOND_LAVA_INFUSED_CRUSHER);

    public static final DeferredBlock<Block> LAVA_INFUSER = registerInfuserBlock(InfuserTier.BASE);
    public static final DeferredBlock<Block> IRON_LAVA_INFUSER = registerInfuserBlock(InfuserTier.IRON);
    public static final DeferredBlock<Block> GOLD_LAVA_INFUSER = registerInfuserBlock(InfuserTier.GOLD);
    public static final DeferredBlock<Block> DIAMOND_LAVA_INFUSER = registerInfuserBlock(InfuserTier.DIAMOND);

    public static final DeferredItem<BlockItem> LAVA_INFUSER_ITEM = ITEMS.registerSimpleBlockItem(LAVA_INFUSER);
    public static final DeferredItem<BlockItem> IRON_LAVA_INFUSER_ITEM = ITEMS.registerSimpleBlockItem(IRON_LAVA_INFUSER);
    public static final DeferredItem<BlockItem> GOLD_LAVA_INFUSER_ITEM = ITEMS.registerSimpleBlockItem(GOLD_LAVA_INFUSER);
    public static final DeferredItem<BlockItem> DIAMOND_LAVA_INFUSER_ITEM = ITEMS.registerSimpleBlockItem(DIAMOND_LAVA_INFUSER);

    private ModBlocks() {
    }

    private static DeferredBlock<Block> registerCrusherBlock(CrusherTier tier) {
        return BLOCKS.registerBlock(
                tier.blockId(),
                properties -> new LavaInfusedCrusherBlock(tier, properties),
                () -> BlockBehaviour.Properties.of()
                        .mapColor(MapColor.STONE)
                        .instrument(NoteBlockInstrument.BASEDRUM)
                        .requiresCorrectToolForDrops()
                        .strength(3.5F, 6.0F)
                        .sound(SoundType.STONE)
                        .lightLevel(state -> 4));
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

    public static List<DeferredBlock<Block>> lavaInfusedOres() {
        return List.of(
                LAVA_INFUSED_COAL_ORE,
                LAVA_INFUSED_REDSTONE_ORE,
                LAVA_INFUSED_LAPIS_ORE,
                LAVA_INFUSED_DIAMOND_ORE,
                LAVA_INFUSED_IRON_ORE,
                LAVA_INFUSED_GOLD_ORE);
    }

    public static List<DeferredBlock<Block>> lavaInfusedStorageBlocks() {
        return List.of(
                LAVA_INFUSED_COAL_BLOCK,
                LAVA_INFUSED_REDSTONE_BLOCK,
                LAVA_INFUSED_LAPIS_BLOCK,
                LAVA_INFUSED_DIAMOND_BLOCK,
                LAVA_INFUSED_IRON_BLOCK,
                LAVA_INFUSED_GOLD_BLOCK);
    }

    public static DeferredBlock<Block> crusherBlockFor(CrusherTier tier) {
        return switch (tier) {
            case BASE -> LAVA_INFUSED_CRUSHER;
            case IRON -> IRON_LAVA_INFUSED_CRUSHER;
            case GOLD -> GOLD_LAVA_INFUSED_CRUSHER;
            case DIAMOND -> DIAMOND_LAVA_INFUSED_CRUSHER;
        };
    }

    public static DeferredItem<BlockItem> crusherItemFor(CrusherTier tier) {
        return switch (tier) {
            case BASE -> LAVA_INFUSED_CRUSHER_ITEM;
            case IRON -> IRON_LAVA_INFUSED_CRUSHER_ITEM;
            case GOLD -> GOLD_LAVA_INFUSED_CRUSHER_ITEM;
            case DIAMOND -> DIAMOND_LAVA_INFUSED_CRUSHER_ITEM;
        };
    }

    public static List<DeferredBlock<Block>> crusherBlocks() {
        return List.of(LAVA_INFUSED_CRUSHER, IRON_LAVA_INFUSED_CRUSHER, GOLD_LAVA_INFUSED_CRUSHER, DIAMOND_LAVA_INFUSED_CRUSHER);
    }

    private static DeferredBlock<Block> registerInfuserBlock(InfuserTier tier) {
        return BLOCKS.registerBlock(
                tier.blockId(),
                properties -> new LavaInfusedInfuserBlock(tier, properties),
                () -> BlockBehaviour.Properties.ofFullCopy(Blocks.FURNACE)
                        .lightLevel(state -> state.getValue(AbstractFurnaceBlock.LIT) ? 13 : 4)
                        .requiresCorrectToolForDrops());
    }

    public static DeferredBlock<Block> infuserBlockFor(InfuserTier tier) {
        return switch (tier) {
            case BASE -> LAVA_INFUSER;
            case IRON -> IRON_LAVA_INFUSER;
            case GOLD -> GOLD_LAVA_INFUSER;
            case DIAMOND -> DIAMOND_LAVA_INFUSER;
        };
    }

    public static DeferredItem<BlockItem> infuserItemFor(InfuserTier tier) {
        return switch (tier) {
            case BASE -> LAVA_INFUSER_ITEM;
            case IRON -> IRON_LAVA_INFUSER_ITEM;
            case GOLD -> GOLD_LAVA_INFUSER_ITEM;
            case DIAMOND -> DIAMOND_LAVA_INFUSER_ITEM;
        };
    }

    public static List<DeferredBlock<Block>> infuserBlocks() {
        return List.of(LAVA_INFUSER, IRON_LAVA_INFUSER, GOLD_LAVA_INFUSER, DIAMOND_LAVA_INFUSER);
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }
}
