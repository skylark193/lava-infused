package com.skylark193.lavainfused.compat.jei;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.skylark193.lavainfused.furnace.FurnaceTier;
import com.skylark193.lavainfused.machine.MachineSupport;

import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Dynamically produces fuel recipes for one furnace tier. JEI calls these methods on every lookup
 * without caching, so live config changes and fuel tag reloads are reflected immediately.
 */
public class FurnaceFuelRecipePlugin implements ISimpleRecipeManagerPlugin<FurnaceFuelRecipe> {
    private final FurnaceTier tier;
    private final IIngredientManager ingredientManager;

    public FurnaceFuelRecipePlugin(FurnaceTier tier, IIngredientManager ingredientManager) {
        this.tier = tier;
        this.ingredientManager = ingredientManager;
    }

    public FurnaceTier tier() {
        return this.tier;
    }

    private static int vanillaBurnTicks(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (MachineSupport.isLavaInfusedCoal(stack)) {
            return MachineSupport.LAVA_COAL_MACHINE_BURN_TICKS;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return 0;
        }
        return Math.max(0, stack.getBurnTime(RecipeType.SMELTING, level.fuelValues()));
    }

    private static ItemStack single(ItemStack stack) {
        return stack.copyWithCount(1);
    }

    @Override
    public boolean isHandledInput(ITypedIngredient<?> input) {
        return input.getItemStack().map(stack -> vanillaBurnTicks(stack) > 0).orElse(false);
    }

    @Override
    public boolean isHandledOutput(ITypedIngredient<?> output) {
        return false;
    }

    @Override
    public List<FurnaceFuelRecipe> getRecipesForInput(ITypedIngredient<?> input) {
        return input.getItemStack()
                .filter(stack -> vanillaBurnTicks(stack) > 0)
                .map(stack -> List.of(new FurnaceFuelRecipe(single(stack), vanillaBurnTicks(stack))))
                .orElse(List.of());
    }

    @Override
    public List<FurnaceFuelRecipe> getRecipesForOutput(ITypedIngredient<?> output) {
        return List.of();
    }

    @Override
    public List<FurnaceFuelRecipe> getAllRecipes() {
        List<FurnaceFuelRecipe> recipes = new ArrayList<>();
        for (ItemStack stack : this.ingredientManager.getAllItemStacks()) {
            if (stack.isEmpty()) {
                continue;
            }
            int burn = vanillaBurnTicks(stack);
            if (burn > 0) {
                recipes.add(new FurnaceFuelRecipe(single(stack), burn));
            }
        }
        recipes.sort(Comparator.comparingInt(FurnaceFuelRecipe::vanillaBurnTicks)
                .thenComparing(recipe -> recipe.input().getItem().getDescriptionId()));
        return List.copyOf(recipes);
    }
}
