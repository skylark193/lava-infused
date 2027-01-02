package com.skylark193.lavainfused.datagen;

import java.util.List;
import java.util.Set;

import com.skylark193.lavainfused.registry.ModBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

public class ModBlockLoot extends BlockLootSubProvider {
    private static final List<Block> KNOWN_BLOCKS = List.of(
            ModBlocks.LAVA_INFUSED_STONE.get(),
            ModBlocks.LAVA_INFUSED_COBBLESTONE.get(),
            ModBlocks.LAVA_INFUSED_DEEPSLATE.get(),
            ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get(),
            ModBlocks.LAVA_INFUSED_FURNACE.get(),
            ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(),
            ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(),
            ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get());

    public ModBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        Block stone = ModBlocks.LAVA_INFUSED_STONE.get();
        Block cobblestone = ModBlocks.LAVA_INFUSED_COBBLESTONE.get();
        Block deepslate = ModBlocks.LAVA_INFUSED_DEEPSLATE.get();
        Block cobbledDeepslate = ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get();

        this.add(stone, this.createSingleItemTableWithSilkTouch(stone, cobblestone));
        this.dropSelf(cobblestone);
        this.add(deepslate, this.createSingleItemTableWithSilkTouch(deepslate, cobbledDeepslate));
        this.dropSelf(cobbledDeepslate);

        Block furnace = ModBlocks.LAVA_INFUSED_FURNACE.get();
        Block ironFurnace = ModBlocks.IRON_LAVA_INFUSED_FURNACE.get();
        Block goldFurnace = ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get();
        Block diamondFurnace = ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get();

        this.add(furnace, this::createNameableBlockEntityTable);
        this.add(ironFurnace, this::createNameableBlockEntityTable);
        this.add(goldFurnace, this::createNameableBlockEntityTable);
        this.add(diamondFurnace, this::createNameableBlockEntityTable);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return KNOWN_BLOCKS;
    }
}
