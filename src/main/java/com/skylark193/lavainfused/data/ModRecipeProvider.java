package com.skylark193.lavainfused.data;

import java.util.concurrent.CompletableFuture;

import com.skylark193.lavainfused.block.ModBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

/**
 * Recipes for Lava-Infused blocks: smelting cobbled forms back into their
 * smooth forms, mirroring vanilla stone and deepslate.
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
    }

    private void smelt(ItemLike input, ItemLike result) {
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(input),
                        RecipeCategory.BUILDING_BLOCKS,
                        CookingBookCategory.BLOCKS,
                        result,
                        0.1F,
                        200)
                .unlockedBy(getHasName(input), this.has(input))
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
