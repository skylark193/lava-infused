package com.skylark193.lavainfused.registry;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.crusher.CrusherRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final String CRUSHING_ID = "crushing";

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, LavaInfused.MODID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, LavaInfused.MODID);
    public static final DeferredRegister<RecipeBookCategory> RECIPE_BOOK_CATEGORIES = DeferredRegister.create(Registries.RECIPE_BOOK_CATEGORY, LavaInfused.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CrusherRecipe>> CRUSHER_SERIALIZER = RECIPE_SERIALIZERS.register(
            CRUSHING_ID,
            () -> new RecipeSerializer<>(CrusherRecipe.CODEC, CrusherRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeType<?>, RecipeType<CrusherRecipe>> CRUSHER_TYPE = RECIPE_TYPES.register(
            CRUSHING_ID,
            () -> RecipeType.simple(Identifier.fromNamespaceAndPath(LavaInfused.MODID, CRUSHING_ID)));

    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> CRUSHING_CATEGORY = RECIPE_BOOK_CATEGORIES.register(
            CRUSHING_ID,
            RecipeBookCategory::new);

    private ModRecipes() {
    }

    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
        RECIPE_TYPES.register(modEventBus);
        RECIPE_BOOK_CATEGORIES.register(modEventBus);
    }
}
