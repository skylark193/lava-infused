package com.skylark193.lavainfused.datagen;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.registry.ModBlocks;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.data.PackOutput;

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

        blockModels.createFurnace(ModBlocks.LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
        blockModels.createFurnace(ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get(), TexturedModel.ORIENTABLE_ONLY_TOP);
    }
}
