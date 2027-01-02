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
            ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get());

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
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return KNOWN_BLOCKS;
    }
}
