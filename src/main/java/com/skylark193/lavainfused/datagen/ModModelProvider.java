package com.skylark193.lavainfused.datagen;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.registry.ModBlocks;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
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
    }
}
