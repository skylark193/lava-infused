package com.skylark193.lavainfused.crusher;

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
 * Single-input crushing recipe for the Lava-Infused Crusher. Extends {@link AbstractCookingRecipe}
 * (itself a {@link SingleItemRecipe}) so vanilla furnace XP awarding, recipe displays and placement
 * info keep working with the inherited {@code AbstractFurnaceBlockEntity} behaviour.
 */
public class CrusherRecipe extends AbstractCookingRecipe {
    public static final int DEFAULT_COOKING_TIME = 200;
    private static final float EXPERIENCE = 0.1F;
    private static final CookingBookInfo BOOK_INFO = new CookingBookInfo(CookingBookCategory.MISC, "");

    public static final MapCodec<CrusherRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleItemRecipe::input),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(CrusherRecipe::resultStack),
            Codec.INT.optionalFieldOf("cookingtime", DEFAULT_COOKING_TIME).forGetter(CrusherRecipe::cookingTime)
    ).apply(instance, CrusherRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrusherRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            Ingredient.CONTENTS_STREAM_CODEC, SingleItemRecipe::input,
            ItemStackTemplate.STREAM_CODEC, CrusherRecipe::resultStack,
            ByteBufCodecs.VAR_INT, CrusherRecipe::cookingTime,
            CrusherRecipe::new);

    public CrusherRecipe(Recipe.CommonInfo commonInfo, Ingredient ingredient, ItemStackTemplate result, int cookingTime) {
        super(commonInfo, BOOK_INFO, ingredient, result, EXPERIENCE, cookingTime);
    }

    public CrusherRecipe(Recipe.CommonInfo commonInfo, Ingredient ingredient, ItemStackTemplate result) {
        this(commonInfo, ingredient, result, DEFAULT_COOKING_TIME);
    }

    private ItemStackTemplate resultStack() {
        return this.result();
    }

    @Override
    public RecipeSerializer<CrusherRecipe> getSerializer() {
        return ModRecipes.CRUSHER_SERIALIZER.get();
    }

    @Override
    public RecipeType<CrusherRecipe> getType() {
        return ModRecipes.CRUSHER_TYPE.get();
    }

    @Override
    protected Item furnaceIcon() {
        return ModBlocks.LAVA_INFUSED_CRUSHER_ITEM.get();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return ModRecipes.CRUSHING_CATEGORY.get();
    }
}
