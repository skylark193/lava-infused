package com.skylark193.lavainfused.datagen;

import java.util.concurrent.CompletableFuture;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.registry.ModBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, LavaInfused.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                ModBlocks.LAVA_INFUSED_STONE.get(),
                ModBlocks.LAVA_INFUSED_COBBLESTONE.get(),
                ModBlocks.LAVA_INFUSED_DEEPSLATE.get(),
                ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get(),
                ModBlocks.LAVA_INFUSED_COAL_ORE.get(),
                ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get(),
                ModBlocks.LAVA_INFUSED_LAPIS_ORE.get(),
                ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(),
                ModBlocks.LAVA_INFUSED_IRON_ORE.get(),
                ModBlocks.LAVA_INFUSED_GOLD_ORE.get(),
                ModBlocks.LAVA_INFUSED_COAL_BLOCK.get(),
                ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK.get(),
                ModBlocks.LAVA_INFUSED_LAPIS_BLOCK.get(),
                ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK.get(),
                ModBlocks.LAVA_INFUSED_IRON_BLOCK.get(),
                ModBlocks.LAVA_INFUSED_GOLD_BLOCK.get(),
                ModBlocks.LAVA_INFUSED_FURNACE.get(),
                ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(),
                ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(),
                ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get(),
                ModBlocks.LAVA_INFUSED_CRUSHER.get(),
                ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get(),
                ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get(),
                ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get(),
                ModBlocks.LAVA_INFUSED_SMOOTH_STONE.get(),
                ModBlocks.LAVA_INFUSER.get(),
                ModBlocks.IRON_LAVA_INFUSER.get(),
                ModBlocks.GOLD_LAVA_INFUSER.get(),
                ModBlocks.DIAMOND_LAVA_INFUSER.get());
        this.tag(BlockTags.NEEDS_STONE_TOOL).add(
                ModBlocks.LAVA_INFUSED_STONE.get(),
                ModBlocks.LAVA_INFUSED_COBBLESTONE.get(),
                ModBlocks.LAVA_INFUSED_DEEPSLATE.get(),
                ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get(),
                ModBlocks.LAVA_INFUSED_LAPIS_ORE.get(),
                ModBlocks.LAVA_INFUSED_LAPIS_BLOCK.get(),
                ModBlocks.LAVA_INFUSED_IRON_ORE.get(),
                ModBlocks.LAVA_INFUSED_IRON_BLOCK.get(),
                ModBlocks.LAVA_INFUSED_FURNACE.get(),
                ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(),
                ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(),
                ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get(),
                ModBlocks.LAVA_INFUSED_CRUSHER.get(),
                ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get(),
                ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get(),
                ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get(),
                ModBlocks.LAVA_INFUSER.get(),
                ModBlocks.IRON_LAVA_INFUSER.get(),
                ModBlocks.GOLD_LAVA_INFUSER.get(),
                ModBlocks.DIAMOND_LAVA_INFUSER.get());
        this.tag(BlockTags.NEEDS_IRON_TOOL).add(
                ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get(),
                ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(),
                ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK.get(),
                ModBlocks.LAVA_INFUSED_GOLD_ORE.get(),
                ModBlocks.LAVA_INFUSED_GOLD_BLOCK.get());
        this.tag(BlockTags.COAL_ORES).add(ModBlocks.LAVA_INFUSED_COAL_ORE.get());
        this.tag(BlockTags.REDSTONE_ORES).add(ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get());
        this.tag(BlockTags.LAPIS_ORES).add(ModBlocks.LAVA_INFUSED_LAPIS_ORE.get());
        this.tag(BlockTags.DIAMOND_ORES).add(ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get());
        this.tag(BlockTags.IRON_ORES).add(ModBlocks.LAVA_INFUSED_IRON_ORE.get());
        this.tag(BlockTags.GOLD_ORES).add(ModBlocks.LAVA_INFUSED_GOLD_ORE.get());
    }
}
