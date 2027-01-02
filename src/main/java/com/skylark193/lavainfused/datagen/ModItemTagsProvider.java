package com.skylark193.lavainfused.datagen;

import java.util.concurrent.CompletableFuture;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.registry.ModBlocks;
import com.skylark193.lavainfused.registry.ModItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, LavaInfused.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        this.tag(ItemTags.PICKAXES).add(
                ModItems.LAVA_INFUSED_STONE_PICKAXE.get(),
                ModItems.LAVA_INFUSED_IRON_PICKAXE.get(),
                ModItems.LAVA_INFUSED_GOLD_PICKAXE.get(),
                ModItems.LAVA_INFUSED_DIAMOND_PICKAXE.get());
        this.tag(ItemTags.SHOVELS).add(
                ModItems.LAVA_INFUSED_STONE_SHOVEL.get(),
                ModItems.LAVA_INFUSED_IRON_SHOVEL.get(),
                ModItems.LAVA_INFUSED_GOLD_SHOVEL.get(),
                ModItems.LAVA_INFUSED_DIAMOND_SHOVEL.get());
        this.tag(ItemTags.AXES).add(
                ModItems.LAVA_INFUSED_STONE_AXE.get(),
                ModItems.LAVA_INFUSED_IRON_AXE.get(),
                ModItems.LAVA_INFUSED_GOLD_AXE.get(),
                ModItems.LAVA_INFUSED_DIAMOND_AXE.get());
        this.tag(ItemTags.SWORDS).add(
                ModItems.LAVA_INFUSED_STONE_SWORD.get(),
                ModItems.LAVA_INFUSED_IRON_SWORD.get(),
                ModItems.LAVA_INFUSED_GOLD_SWORD.get(),
                ModItems.LAVA_INFUSED_DIAMOND_SWORD.get());
        this.tag(ItemTags.HOES).add(
                ModItems.LAVA_INFUSED_STONE_HOE.get(),
                ModItems.LAVA_INFUSED_IRON_HOE.get(),
                ModItems.LAVA_INFUSED_GOLD_HOE.get(),
                ModItems.LAVA_INFUSED_DIAMOND_HOE.get());

        this.tag(ItemTags.COAL_ORES).add(ModBlocks.LAVA_INFUSED_COAL_ORE_ITEM.get());
        this.tag(ItemTags.REDSTONE_ORES).add(ModBlocks.LAVA_INFUSED_REDSTONE_ORE_ITEM.get());
        this.tag(ItemTags.LAPIS_ORES).add(ModBlocks.LAVA_INFUSED_LAPIS_ORE_ITEM.get());
        this.tag(ItemTags.DIAMOND_ORES).add(ModBlocks.LAVA_INFUSED_DIAMOND_ORE_ITEM.get());
        this.tag(ItemTags.IRON_ORES).add(ModBlocks.LAVA_INFUSED_IRON_ORE_ITEM.get());
        this.tag(ItemTags.GOLD_ORES).add(ModBlocks.LAVA_INFUSED_GOLD_ORE_ITEM.get());

        this.tag(Tags.Items.INGOTS_IRON).add(ModItems.LAVA_INFUSED_IRON_INGOT.get());
        this.tag(Tags.Items.INGOTS_GOLD).add(ModItems.LAVA_INFUSED_GOLD_INGOT.get());
    }
}
