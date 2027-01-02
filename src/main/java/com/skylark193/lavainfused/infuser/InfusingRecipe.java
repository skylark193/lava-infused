package com.skylark193.lavainfused.infuser;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skylark193.lavainfused.registry.ModBlocks;
import com.skylark193.lavainfused.registry.ModRecipes;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;

/**
 * Single-input infusing recipe for the Lava-Infused Infuser. Extends {@link AbstractCookingRecipe}
 * (itself a {@link SingleItemRecipe}) so vanilla furnace XP awarding, recipe displays and placement
 * info keep working with the inherited {@code AbstractFurnaceBlockEntity} behaviour.
 */
public class InfusingRecipe extends AbstractCookingRecipe {
    public static final int DEFAULT_COOKING_TIME = 800;
    private static final float EXPERIENCE = 0.1F;
    private static final CookingBookInfo BOOK_INFO = new CookingBookInfo(CookingBookCategory.MISC, "");

    public static final MapCodec<InfusingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleItemRecipe::input),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(InfusingRecipe::resultStack),
            Codec.INT.fieldOf("cookingtime").orElse(DEFAULT_COOKING_TIME).forGetter(InfusingRecipe::cookingTime)
    ).apply(instance, InfusingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, InfusingRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            Ingredient.CONTENTS_STREAM_CODEC, SingleItemRecipe::input,
            ItemStackTemplate.STREAM_CODEC, InfusingRecipe::resultStack,
            ByteBufCodecs.VAR_INT, InfusingRecipe::cookingTime,
            InfusingRecipe::new);

    public InfusingRecipe(Recipe.CommonInfo commonInfo, Ingredient ingredient, ItemStackTemplate result, int cookingTime) {
        super(commonInfo, BOOK_INFO, ingredient, result, EXPERIENCE, cookingTime);
    }

    public InfusingRecipe(Recipe.CommonInfo commonInfo, Ingredient ingredient, ItemStackTemplate result) {
        this(commonInfo, ingredient, result, DEFAULT_COOKING_TIME);
    }

    private ItemStackTemplate resultStack() {
        return this.result();
    }

    @Override
    public RecipeSerializer<InfusingRecipe> getSerializer() {
        return ModRecipes.INFUSING_SERIALIZER.get();
    }

    @Override
    public RecipeType<InfusingRecipe> getType() {
        return ModRecipes.INFUSING_TYPE.get();
    }

    @Override
    protected Item furnaceIcon() {
        return ModBlocks.LAVA_INFUSER_ITEM.get();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return ModRecipes.INFUSING_CATEGORY.get();
    }
}
