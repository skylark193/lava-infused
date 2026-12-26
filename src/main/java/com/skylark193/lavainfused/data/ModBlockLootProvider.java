package com.skylark193.lavainfused.data;

import java.util.Set;

import com.skylark193.lavainfused.block.ModBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

/**
 * Block loot tables for Lava-Infused blocks.
 *
 * <p>Lava-Infused Stone and Deepslate drop their cobbled counterparts unless
 * mined with Silk Touch, mirroring vanilla stone and deepslate.</p>
 */
public final class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.VANILLA_SET, registries);
    }

    @Override
    protected void generate() {
        this.add(ModBlocks.LAVA_INFUSED_STONE.get(),
                this.createSingleItemTableWithSilkTouch(
                        ModBlocks.LAVA_INFUSED_STONE.get(),
                        ModBlocks.LAVA_INFUSED_COBBLESTONE.get()));
        this.add(ModBlocks.LAVA_INFUSED_DEEPSLATE.get(),
                this.createSingleItemTableWithSilkTouch(
                        ModBlocks.LAVA_INFUSED_DEEPSLATE.get(),
                        ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get()));
        this.add(ModBlocks.LAVA_INFUSED_COBBLESTONE.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_COBBLESTONE.get()));
        this.add(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get()));
        this.add(ModBlocks.LAVA_INFUSED_FURNACE.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_FURNACE.get()));
        this.add(ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(),
                this.createSingleItemTable(ModBlocks.IRON_LAVA_INFUSED_FURNACE.get()));
        this.add(ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(),
                this.createSingleItemTable(ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get()));
        this.add(ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get(),
                this.createSingleItemTable(ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get()));
        this.add(ModBlocks.LAVA_INFUSED_CRUSHER.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_CRUSHER.get()));
        this.add(ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get(),
                this.createSingleItemTable(ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get()));
        this.add(ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get(),
                this.createSingleItemTable(ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get()));
        this.add(ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get(),
                this.createSingleItemTable(ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get()));
    }

    /**
     * Restricts generation to this mod's blocks so vanilla tables are not
     * reported as missing.
     */
    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream()
                .map(holder -> (Block) holder.get())
                .toList();
    }
}
