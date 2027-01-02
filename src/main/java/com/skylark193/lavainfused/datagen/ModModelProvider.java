package com.skylark193.lavainfused.datagen;

import java.util.stream.Stream;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.dust.AutoDustItem;
import com.skylark193.lavainfused.registry.ModBlocks;
import com.skylark193.lavainfused.registry.ModItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, LavaInfused.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_STONE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_COBBLESTONE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_DEEPSLATE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_SMOOTH_STONE.get());

        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_COAL_ORE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_LAPIS_ORE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_IRON_ORE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_GOLD_ORE.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_COAL_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_LAPIS_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_IRON_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.LAVA_INFUSED_GOLD_BLOCK.get());

        itemModels.generateFlatItem(ModItems.LAVA_INFUSED_COAL.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LAVA_INFUSED_REDSTONE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LAVA_INFUSED_LAPIS_LAZULI.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LAVA_INFUSED_DIAMOND.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LAVA_INFUSED_IRON_INGOT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LAVA_INFUSED_GOLD_INGOT.get(), ModelTemplates.FLAT_ITEM);

        for (DeferredItem<? extends Item> tool : ModItems.lavaInfusedTools()) {
            itemModels.generateFlatItem(tool.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        }

        blockModels.createFurnace(ModBlocks.LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);

        blockModels.createTrivialBlock(ModBlocks.LAVA_INFUSED_CRUSHER.get(), TexturedModel.CUBE_TOP_BOTTOM);
        blockModels.createTrivialBlock(ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get(), TexturedModel.CUBE_TOP_BOTTOM);
        blockModels.createTrivialBlock(ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get(), TexturedModel.CUBE_TOP_BOTTOM);
        blockModels.createTrivialBlock(ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get(), TexturedModel.CUBE_TOP_BOTTOM);

        blockModels.createFurnace(ModBlocks.LAVA_INFUSER.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(ModBlocks.IRON_LAVA_INFUSER.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(ModBlocks.GOLD_LAVA_INFUSER.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(ModBlocks.DIAMOND_LAVA_INFUSER.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return super.getKnownItems().filter(holder -> !(holder.value() instanceof AutoDustItem));
    }
}
