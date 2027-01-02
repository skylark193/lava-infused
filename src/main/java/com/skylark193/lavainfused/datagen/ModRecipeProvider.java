package com.skylark193.lavainfused.datagen;

import java.util.concurrent.CompletableFuture;

import com.skylark193.lavainfused.registry.ModBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.LAVA_INFUSED_COBBLESTONE.get()),
                        RecipeCategory.BUILDING_BLOCKS,
                        CookingBookCategory.BLOCKS,
                        ModBlocks.LAVA_INFUSED_STONE.get(),
                        0.1F,
                        200)
                .unlockedBy("has_lava_infused_cobblestone", this.has(ModBlocks.LAVA_INFUSED_COBBLESTONE.get()))
                .save(this.output);

        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get()),
                        RecipeCategory.BUILDING_BLOCKS,
                        CookingBookCategory.BLOCKS,
                        ModBlocks.LAVA_INFUSED_DEEPSLATE.get(),
                        0.1F,
                        200)
                .unlockedBy("has_lava_infused_cobbled_deepslate", this.has(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get()))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.LAVA_INFUSED_FURNACE.get())
                .define('#', Ingredient.of(ModBlocks.LAVA_INFUSED_COBBLESTONE.get(), ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get()))
                .pattern("###")
                .pattern("# #")
                .pattern("###")
                .unlockedBy("has_lava_infused_cobblestone", this.has(ModBlocks.LAVA_INFUSED_COBBLESTONE.get()))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.IRON_LAVA_INFUSED_FURNACE.get())
                .define('#', Blocks.IRON_BLOCK)
                .define('F', ModBlocks.LAVA_INFUSED_FURNACE.get())
                .pattern("###")
                .pattern("#F#")
                .pattern("###")
                .unlockedBy("has_lava_infused_furnace", this.has(ModBlocks.LAVA_INFUSED_FURNACE.get()))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get())
                .define('#', Blocks.GOLD_BLOCK)
                .define('F', ModBlocks.IRON_LAVA_INFUSED_FURNACE.get())
                .pattern("###")
                .pattern("#F#")
                .pattern("###")
                .unlockedBy("has_iron_lava_infused_furnace", this.has(ModBlocks.IRON_LAVA_INFUSED_FURNACE.get()))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get())
                .define('#', Blocks.DIAMOND_BLOCK)
                .define('F', ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get())
                .pattern("###")
                .pattern("#F#")
                .pattern("###")
                .unlockedBy("has_gold_lava_infused_furnace", this.has(ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get()))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.LAVA_INFUSED_CRUSHER.get())
                .define('#', Ingredient.of(ModBlocks.LAVA_INFUSED_STONE.get(), ModBlocks.LAVA_INFUSED_DEEPSLATE.get()))
                .pattern("###")
                .pattern("# #")
                .pattern("###")
                .unlockedBy("has_lava_infused_stone", this.has(ModBlocks.LAVA_INFUSED_STONE.get()))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get())
                .define('#', Blocks.IRON_BLOCK)
                .define('C', ModBlocks.LAVA_INFUSED_CRUSHER.get())
                .pattern("###")
                .pattern("#C#")
                .pattern("###")
                .unlockedBy("has_lava_infused_crusher", this.has(ModBlocks.LAVA_INFUSED_CRUSHER.get()))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get())
                .define('#', Blocks.GOLD_BLOCK)
                .define('C', ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get())
                .pattern("###")
                .pattern("#C#")
                .pattern("###")
                .unlockedBy("has_iron_lava_infused_crusher", this.has(ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get()))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get())
                .define('#', Blocks.DIAMOND_BLOCK)
                .define('C', ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get())
                .pattern("###")
                .pattern("#C#")
                .pattern("###")
                .unlockedBy("has_gold_lava_infused_crusher", this.has(ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get()))
                .save(this.output);
    }

    public static final class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Lava-Infused Recipes";
        }
    }
}
