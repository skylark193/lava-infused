package com.skylark193.lavainfused.client.data;

import java.util.stream.Stream;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.block.ModBlocks;
import com.skylark193.lavainfused.dust.DustCatalog;
import com.skylark193.lavainfused.item.ModItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/**
 * Blockstate and model generation for Lava-Infused blocks.
 *
 * <p>{@link ModelProvider} automatically emits item definitions pointing at
 * these block models for every registered {@code BlockItem}.</p>
 */
public final class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, LavaInfused.MODID);
    }

    @Override
    protected void registerModels(
            BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_STONE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_COBBLESTONE.get());
        blockModels.createAxisAlignedPillarBlock(
                ModBlocks.LAVA_INFUSED_DEEPSLATE.get(), TexturedModel.COLUMN);
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_COAL_ORE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_LAPIS_ORE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_COAL_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_LAPIS_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK.get());
        blockModels.createFurnace(
                ModBlocks.LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(
                ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(
                ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(
                ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(
                ModBlocks.LAVA_INFUSED_CRUSHER.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(
                ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(
                ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(
                ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get(), TexturedModel.ORIENTABLE_ONLY_TOP);

        itemModels.generateFlatItem(ModItems.LAVA_INFUSED_COAL.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LAVA_INFUSED_REDSTONE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LAVA_INFUSED_LAPIS_LAZULI.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LAVA_INFUSED_DIAMOND.get(), ModelTemplates.FLAT_ITEM);

        // Shared base model for dust items generated at runtime by DustCatalog.
        ModelTemplates.FLAT_ITEM.create(
                Identifier.fromNamespaceAndPath(LavaInfused.MODID, "item/generic_dust"),
                TextureMapping.layer0(new Material(
                        Identifier.fromNamespaceAndPath(LavaInfused.MODID, "item/generic_dust"))),
                itemModels.modelOutput);
    }

    /**
     * Excludes runtime-generated dust items so item definition validation does
     * not require hand-written item definitions for them; DynamicDustPack emits
     * their definitions instead.
     */
    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return super.getKnownItems()
                .filter(holder -> !DustCatalog.isGeneratedDust(holder.value()));
    }
}
