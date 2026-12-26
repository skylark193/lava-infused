package com.skylark193.lavainfused.item;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.block.ModBlocks;
import com.skylark193.lavainfused.crusher.LavaCrusherTier;
import com.skylark193.lavainfused.furnace.LavaFurnaceTier;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Item registrations for Lava-Infused content.
 */
public final class ModItems {
    /** Deferred register for all mod items. */
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LavaInfused.MODID);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_STONE = ITEMS.registerSimpleBlockItem(
            "lava_infused_stone", ModBlocks.LAVA_INFUSED_STONE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_COBBLESTONE = ITEMS.registerSimpleBlockItem(
            "lava_infused_cobblestone", ModBlocks.LAVA_INFUSED_COBBLESTONE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_DEEPSLATE = ITEMS.registerSimpleBlockItem(
            "lava_infused_deepslate", ModBlocks.LAVA_INFUSED_DEEPSLATE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_COBBLED_DEEPSLATE = ITEMS.registerSimpleBlockItem(
            "lava_infused_cobbled_deepslate", ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_COAL_ORE = ITEMS.registerSimpleBlockItem(
            "lava_infused_coal_ore", ModBlocks.LAVA_INFUSED_COAL_ORE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_REDSTONE_ORE = ITEMS.registerSimpleBlockItem(
            "lava_infused_redstone_ore", ModBlocks.LAVA_INFUSED_REDSTONE_ORE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_LAPIS_ORE = ITEMS.registerSimpleBlockItem(
            "lava_infused_lapis_ore", ModBlocks.LAVA_INFUSED_LAPIS_ORE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_DIAMOND_ORE = ITEMS.registerSimpleBlockItem(
            "lava_infused_diamond_ore", ModBlocks.LAVA_INFUSED_DIAMOND_ORE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_COAL_BLOCK = ITEMS.registerSimpleBlockItem(
            "lava_infused_coal_block", ModBlocks.LAVA_INFUSED_COAL_BLOCK);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_REDSTONE_BLOCK = ITEMS.registerSimpleBlockItem(
            "lava_infused_redstone_block", ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_LAPIS_BLOCK = ITEMS.registerSimpleBlockItem(
            "lava_infused_lapis_block", ModBlocks.LAVA_INFUSED_LAPIS_BLOCK);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_DIAMOND_BLOCK = ITEMS.registerSimpleBlockItem(
            "lava_infused_diamond_block", ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK);

    public static final DeferredItem<Item> LAVA_INFUSED_COAL = ITEMS.registerSimpleItem(
            "lava_infused_coal");

    public static final DeferredItem<Item> LAVA_INFUSED_REDSTONE = ITEMS.registerSimpleItem(
            "lava_infused_redstone");

    public static final DeferredItem<Item> LAVA_INFUSED_LAPIS_LAZULI = ITEMS.registerSimpleItem(
            "lava_infused_lapis_lazuli");

    public static final DeferredItem<Item> LAVA_INFUSED_DIAMOND = ITEMS.registerSimpleItem(
            "lava_infused_diamond");

    public static final DeferredItem<BlockItem> LAVA_INFUSED_FURNACE = ITEMS.registerSimpleBlockItem(
            "lava_infused_furnace", ModBlocks.LAVA_INFUSED_FURNACE);

    public static final DeferredItem<BlockItem> IRON_LAVA_INFUSED_FURNACE = ITEMS.registerSimpleBlockItem(
            "iron_lava_infused_furnace", ModBlocks.IRON_LAVA_INFUSED_FURNACE);

    public static final DeferredItem<BlockItem> GOLD_LAVA_INFUSED_FURNACE = ITEMS.registerSimpleBlockItem(
            "gold_lava_infused_furnace", ModBlocks.GOLD_LAVA_INFUSED_FURNACE);

    public static final DeferredItem<BlockItem> DIAMOND_LAVA_INFUSED_FURNACE = ITEMS.registerSimpleBlockItem(
            "diamond_lava_infused_furnace", ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_CRUSHER = ITEMS.registerSimpleBlockItem(
            "lava_infused_crusher", ModBlocks.LAVA_INFUSED_CRUSHER);

    public static final DeferredItem<BlockItem> IRON_LAVA_INFUSED_CRUSHER = ITEMS.registerSimpleBlockItem(
            "iron_lava_infused_crusher", ModBlocks.IRON_LAVA_INFUSED_CRUSHER);

    public static final DeferredItem<BlockItem> GOLD_LAVA_INFUSED_CRUSHER = ITEMS.registerSimpleBlockItem(
            "gold_lava_infused_crusher", ModBlocks.GOLD_LAVA_INFUSED_CRUSHER);

    public static final DeferredItem<BlockItem> DIAMOND_LAVA_INFUSED_CRUSHER = ITEMS.registerSimpleBlockItem(
            "diamond_lava_infused_crusher", ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER);

    private ModItems() {}

    /** Returns the block item for the given furnace tier. */
    public static DeferredItem<BlockItem> furnace(LavaFurnaceTier tier) {
        return switch (tier) {
            case BASE -> LAVA_INFUSED_FURNACE;
            case IRON -> IRON_LAVA_INFUSED_FURNACE;
            case GOLD -> GOLD_LAVA_INFUSED_FURNACE;
            case DIAMOND -> DIAMOND_LAVA_INFUSED_FURNACE;
        };
    }

    /** Returns the block item for the given crusher tier. */
    public static DeferredItem<BlockItem> crusher(LavaCrusherTier tier) {
        return switch (tier) {
            case BASE -> LAVA_INFUSED_CRUSHER;
            case IRON -> IRON_LAVA_INFUSED_CRUSHER;
            case GOLD -> GOLD_LAVA_INFUSED_CRUSHER;
            case DIAMOND -> DIAMOND_LAVA_INFUSED_CRUSHER;
        };
    }
}
