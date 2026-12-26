package com.skylark193.lavainfused.data;

import java.util.concurrent.CompletableFuture;

import com.skylark193.lavainfused.block.ModBlocks;
import com.skylark193.lavainfused.item.ModItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

/**
 * Recipes for Lava-Infused blocks: smelting cobbled forms back into their
 * smooth forms, mirroring vanilla stone and deepslate, smelting Lava-Infused
 * ores into their items, condensing nine items into storage blocks, and
 * tiered crafting recipes for the Lava-Infused furnaces and crushers.
 */
public final class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        this.smelt(ModBlocks.LAVA_INFUSED_COBBLESTONE.get(), ModBlocks.LAVA_INFUSED_STONE.get());
        this.smelt(
                ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get(),
                ModBlocks.LAVA_INFUSED_DEEPSLATE.get());

        this.smelt(ModBlocks.LAVA_INFUSED_COAL_ORE.get(), ModItems.LAVA_INFUSED_COAL.get(),
                RecipeCategory.MISC, CookingBookCategory.MISC, 0.1F);
        this.smelt(ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get(), ModItems.LAVA_INFUSED_REDSTONE.get(),
                RecipeCategory.MISC, CookingBookCategory.MISC, 0.7F);
        this.smelt(ModBlocks.LAVA_INFUSED_LAPIS_ORE.get(), ModItems.LAVA_INFUSED_LAPIS_LAZULI.get(),
                RecipeCategory.MISC, CookingBookCategory.MISC, 0.2F);
        this.smelt(ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(), ModItems.LAVA_INFUSED_DIAMOND.get(),
                RecipeCategory.MISC, CookingBookCategory.MISC, 1.0F);

        this.compress(ModItems.LAVA_INFUSED_COAL.get(), ModBlocks.LAVA_INFUSED_COAL_BLOCK.get());
        this.compress(ModItems.LAVA_INFUSED_REDSTONE.get(), ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK.get());
        this.compress(ModItems.LAVA_INFUSED_LAPIS_LAZULI.get(), ModBlocks.LAVA_INFUSED_LAPIS_BLOCK.get());
        this.compress(ModItems.LAVA_INFUSED_DIAMOND.get(), ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK.get());

        // Mirror vanilla's misc category for furnaces.
        this.shaped(RecipeCategory.MISC, ModBlocks.LAVA_INFUSED_FURNACE.get())
                .define('C', Ingredient.of(
                        ModBlocks.LAVA_INFUSED_COBBLESTONE.get(),
                        ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get()))
                .pattern("CCC")
                .pattern("C C")
                .pattern("CCC")
                .unlockedBy("has_lava_infused_cobblestone",
                        this.has(ModBlocks.LAVA_INFUSED_COBBLESTONE.get()))
                .unlockedBy("has_lava_infused_cobbled_deepslate",
                        this.has(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get()))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.IRON_LAVA_INFUSED_FURNACE.get())
                .define('I', Items.IRON_BLOCK)
                .define('F', ModBlocks.LAVA_INFUSED_FURNACE.get())
                .pattern("III")
                .pattern("IFI")
                .pattern("III")
                .unlockedBy("has_iron_block", this.has(Items.IRON_BLOCK))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get())
                .define('G', Items.GOLD_BLOCK)
                .define('F', ModBlocks.IRON_LAVA_INFUSED_FURNACE.get())
                .pattern("GGG")
                .pattern("GFG")
                .pattern("GGG")
                .unlockedBy("has_gold_block", this.has(Items.GOLD_BLOCK))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get())
                .define('D', Items.DIAMOND_BLOCK)
                .define('F', ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get())
                .pattern("DDD")
                .pattern("DFD")
                .pattern("DDD")
                .unlockedBy("has_diamond_block", this.has(Items.DIAMOND_BLOCK))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.LAVA_INFUSED_CRUSHER.get())
                .define('C', Ingredient.of(
                        ModBlocks.LAVA_INFUSED_STONE.get(),
                        ModBlocks.LAVA_INFUSED_DEEPSLATE.get()))
                .pattern("CCC")
                .pattern("C C")
                .pattern("CCC")
                .unlockedBy("has_lava_infused_stone",
                        this.has(ModBlocks.LAVA_INFUSED_STONE.get()))
                .unlockedBy("has_lava_infused_deepslate",
                        this.has(ModBlocks.LAVA_INFUSED_DEEPSLATE.get()))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get())
                .define('B', Items.IRON_BLOCK)
                .define('C', ModItems.LAVA_INFUSED_CRUSHER.get())
                .pattern("BBB")
                .pattern("BCB")
                .pattern("BBB")
                .unlockedBy("has_iron_block", this.has(Items.IRON_BLOCK))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get())
                .define('B', Items.GOLD_BLOCK)
                .define('C', ModItems.IRON_LAVA_INFUSED_CRUSHER.get())
                .pattern("BBB")
                .pattern("BCB")
                .pattern("BBB")
                .unlockedBy("has_gold_block", this.has(Items.GOLD_BLOCK))
                .save(this.output);

        this.shaped(RecipeCategory.MISC, ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get())
                .define('B', Items.DIAMOND_BLOCK)
                .define('C', ModItems.GOLD_LAVA_INFUSED_CRUSHER.get())
                .pattern("BBB")
                .pattern("BCB")
                .pattern("BBB")
                .unlockedBy("has_diamond_block", this.has(Items.DIAMOND_BLOCK))
                .save(this.output);
    }

    private void smelt(ItemLike input, ItemLike result) {
        this.smelt(input, result, RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, 0.1F);
    }

    private void smelt(
            ItemLike input,
            ItemLike result,
            RecipeCategory category,
            CookingBookCategory cookingCategory,
            float experience) {
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(input),
                        category,
                        cookingCategory,
                        result,
                        experience,
                        200)
                .unlockedBy(getHasName(input), this.has(input))
                .save(this.output);
    }

    private void compress(ItemLike ingredient, ItemLike result) {
        this.shaped(RecipeCategory.BUILDING_BLOCKS, result)
                .define('#', ingredient)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy(getHasName(ingredient), this.has(ingredient))
                .save(this.output);
    }

    /** Recipe provider runner registered with {@code GatherDataEvent}. */
    public static final class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(
                HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Lava-Infused recipes";
        }
    }
}
