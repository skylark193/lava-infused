package com.skylark193.lavainfused.datagen;

import java.util.concurrent.CompletableFuture;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.crusher.CrusherRecipe;
import com.skylark193.lavainfused.registry.ModBlocks;
import com.skylark193.lavainfused.registry.ModItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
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

        // Condensing: 9 Lava-Infused items -> storage block.
        this.shaped(RecipeCategory.MISC, ModBlocks.LAVA_INFUSED_COAL_BLOCK.get())
                .define('#', ModItems.LAVA_INFUSED_COAL.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_lava_infused_coal", this.has(ModItems.LAVA_INFUSED_COAL.get()))
                .save(this.output);
        this.shaped(RecipeCategory.MISC, ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK.get())
                .define('#', ModItems.LAVA_INFUSED_REDSTONE.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_lava_infused_redstone", this.has(ModItems.LAVA_INFUSED_REDSTONE.get()))
                .save(this.output);
        this.shaped(RecipeCategory.MISC, ModBlocks.LAVA_INFUSED_LAPIS_BLOCK.get())
                .define('#', ModItems.LAVA_INFUSED_LAPIS_LAZULI.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_lava_infused_lapis_lazuli", this.has(ModItems.LAVA_INFUSED_LAPIS_LAZULI.get()))
                .save(this.output);
        this.shaped(RecipeCategory.MISC, ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK.get())
                .define('#', ModItems.LAVA_INFUSED_DIAMOND.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_lava_infused_diamond", this.has(ModItems.LAVA_INFUSED_DIAMOND.get()))
                .save(this.output);

        // Smelting: Lava-Infused ores -> Lava-Infused items.
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.LAVA_INFUSED_COAL_ORE.get()),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        ModItems.LAVA_INFUSED_COAL.get(),
                        0.1F,
                        200)
                .unlockedBy("has_lava_infused_coal_ore", this.has(ModBlocks.LAVA_INFUSED_COAL_ORE.get()))
                .save(this.output);
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get()),
                        RecipeCategory.BUILDING_BLOCKS,
                        CookingBookCategory.BLOCKS,
                        ModItems.LAVA_INFUSED_REDSTONE.get(),
                        0.7F,
                        200)
                .unlockedBy("has_lava_infused_redstone_ore", this.has(ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get()))
                .save(this.output);
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.LAVA_INFUSED_LAPIS_ORE.get()),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        ModItems.LAVA_INFUSED_LAPIS_LAZULI.get(),
                        0.2F,
                        200)
                .unlockedBy("has_lava_infused_lapis_ore", this.has(ModBlocks.LAVA_INFUSED_LAPIS_ORE.get()))
                .save(this.output);
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get()),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        ModItems.LAVA_INFUSED_DIAMOND.get(),
                        1.0F,
                        200)
                .unlockedBy("has_lava_infused_diamond_ore", this.has(ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get()))
                .save(this.output);

        // Crushing: Lava-Infused ores -> 3 Lava-Infused items.
        this.crushingRecipe(ModBlocks.LAVA_INFUSED_COAL_ORE.get(), ModItems.LAVA_INFUSED_COAL.get());
        this.crushingRecipe(ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get(), ModItems.LAVA_INFUSED_REDSTONE.get());
        this.crushingRecipe(ModBlocks.LAVA_INFUSED_LAPIS_ORE.get(), ModItems.LAVA_INFUSED_LAPIS_LAZULI.get());
        this.crushingRecipe(ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(), ModItems.LAVA_INFUSED_DIAMOND.get());
        this.crushingRecipe(ModBlocks.LAVA_INFUSED_IRON_ORE.get(), ModItems.LAVA_INFUSED_IRON_INGOT.get());
        this.crushingRecipe(ModBlocks.LAVA_INFUSED_GOLD_ORE.get(), ModItems.LAVA_INFUSED_GOLD_INGOT.get());

        // Condensing: 9 Lava-Infused ingots -> storage block.
        this.shaped(RecipeCategory.MISC, ModBlocks.LAVA_INFUSED_IRON_BLOCK.get())
                .define('#', ModItems.LAVA_INFUSED_IRON_INGOT.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_lava_infused_iron_ingot", this.has(ModItems.LAVA_INFUSED_IRON_INGOT.get()))
                .save(this.output);
        this.shaped(RecipeCategory.MISC, ModBlocks.LAVA_INFUSED_GOLD_BLOCK.get())
                .define('#', ModItems.LAVA_INFUSED_GOLD_INGOT.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .unlockedBy("has_lava_infused_gold_ingot", this.has(ModItems.LAVA_INFUSED_GOLD_INGOT.get()))
                .save(this.output);

        // Smelting: Lava-Infused iron/gold ore -> Lava-Infused ingots.
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.LAVA_INFUSED_IRON_ORE.get()),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        ModItems.LAVA_INFUSED_IRON_INGOT.get(),
                        0.7F,
                        200)
                .unlockedBy("has_lava_infused_iron_ore", this.has(ModBlocks.LAVA_INFUSED_IRON_ORE.get()))
                .save(this.output);
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModBlocks.LAVA_INFUSED_GOLD_ORE.get()),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        ModItems.LAVA_INFUSED_GOLD_INGOT.get(),
                        1.0F,
                        200)
                .unlockedBy("has_lava_infused_gold_ore", this.has(ModBlocks.LAVA_INFUSED_GOLD_ORE.get()))
                .save(this.output);

        // Tools: stone, iron, gold and diamond tiers.
        Ingredient stoneMaterial = Ingredient.of(
                ModBlocks.LAVA_INFUSED_STONE.get(),
                ModBlocks.LAVA_INFUSED_COBBLESTONE.get(),
                ModBlocks.LAVA_INFUSED_DEEPSLATE.get(),
                ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get());
        this.toolSet(stoneMaterial, "has_lava_infused_cobblestone", ModBlocks.LAVA_INFUSED_COBBLESTONE.get(),
                ModItems.LAVA_INFUSED_STONE_PICKAXE.get(),
                ModItems.LAVA_INFUSED_STONE_SHOVEL.get(),
                ModItems.LAVA_INFUSED_STONE_AXE.get(),
                ModItems.LAVA_INFUSED_STONE_SWORD.get(),
                ModItems.LAVA_INFUSED_STONE_HOE.get());
        this.toolSet(Ingredient.of(ModItems.LAVA_INFUSED_IRON_INGOT.get()),
                "has_lava_infused_iron_ingot", ModItems.LAVA_INFUSED_IRON_INGOT.get(),
                ModItems.LAVA_INFUSED_IRON_PICKAXE.get(),
                ModItems.LAVA_INFUSED_IRON_SHOVEL.get(),
                ModItems.LAVA_INFUSED_IRON_AXE.get(),
                ModItems.LAVA_INFUSED_IRON_SWORD.get(),
                ModItems.LAVA_INFUSED_IRON_HOE.get());
        this.toolSet(Ingredient.of(ModItems.LAVA_INFUSED_GOLD_INGOT.get()),
                "has_lava_infused_gold_ingot", ModItems.LAVA_INFUSED_GOLD_INGOT.get(),
                ModItems.LAVA_INFUSED_GOLD_PICKAXE.get(),
                ModItems.LAVA_INFUSED_GOLD_SHOVEL.get(),
                ModItems.LAVA_INFUSED_GOLD_AXE.get(),
                ModItems.LAVA_INFUSED_GOLD_SWORD.get(),
                ModItems.LAVA_INFUSED_GOLD_HOE.get());
        this.toolSet(Ingredient.of(ModItems.LAVA_INFUSED_DIAMOND.get()),
                "has_lava_infused_diamond", ModItems.LAVA_INFUSED_DIAMOND.get(),
                ModItems.LAVA_INFUSED_DIAMOND_PICKAXE.get(),
                ModItems.LAVA_INFUSED_DIAMOND_SHOVEL.get(),
                ModItems.LAVA_INFUSED_DIAMOND_AXE.get(),
                ModItems.LAVA_INFUSED_DIAMOND_SWORD.get(),
                ModItems.LAVA_INFUSED_DIAMOND_HOE.get());
    }

    private void toolSet(Ingredient material, String unlockName, ItemLike unlockItem,
            ItemLike pickaxe, ItemLike shovel, ItemLike axe, ItemLike sword, ItemLike hoe) {
        this.shaped(RecipeCategory.TOOLS, pickaxe)
                .define('#', Items.STICK)
                .define('X', material)
                .pattern("XXX")
                .pattern(" # ")
                .pattern(" # ")
                .unlockedBy(unlockName, this.has(unlockItem))
                .save(this.output);
        this.shaped(RecipeCategory.TOOLS, shovel)
                .define('#', Items.STICK)
                .define('X', material)
                .pattern("X")
                .pattern("#")
                .pattern("#")
                .unlockedBy(unlockName, this.has(unlockItem))
                .save(this.output);
        this.shaped(RecipeCategory.TOOLS, axe)
                .define('#', Items.STICK)
                .define('X', material)
                .pattern("XX")
                .pattern("X#")
                .pattern(" #")
                .unlockedBy(unlockName, this.has(unlockItem))
                .save(this.output);
        this.shaped(RecipeCategory.COMBAT, sword)
                .define('#', Items.STICK)
                .define('X', material)
                .pattern("X")
                .pattern("X")
                .pattern("#")
                .unlockedBy(unlockName, this.has(unlockItem))
                .save(this.output);
        this.shaped(RecipeCategory.TOOLS, hoe)
                .define('#', Items.STICK)
                .define('X', material)
                .pattern("XX")
                .pattern(" #")
                .pattern(" #")
                .unlockedBy(unlockName, this.has(unlockItem))
                .save(this.output);
    }

    private void crushingRecipe(ItemLike oreBlock, Item result) {
        Identifier oreId = BuiltInRegistries.ITEM.getKey(oreBlock.asItem());
        Identifier id = Identifier.fromNamespaceAndPath(LavaInfused.MODID, oreId.getPath() + "_crushing");
        ResourceKey<Recipe<?>> recipeKey = ResourceKey.create(Registries.RECIPE, id);
        CrusherRecipe recipe = new CrusherRecipe(
                RecipeBuilder.createCraftingCommonInfo(true),
                Ingredient.of(oreBlock),
                new ItemStackTemplate(result, 3),
                200);
        RecipeUnlockAdvancementBuilder advancementBuilder = new RecipeUnlockAdvancementBuilder();
        advancementBuilder.unlockedBy("has_" + oreId.getPath(), this.has(oreBlock));
        this.output.accept(recipeKey, recipe, advancementBuilder.build(this.output, recipeKey, RecipeCategory.MISC));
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
