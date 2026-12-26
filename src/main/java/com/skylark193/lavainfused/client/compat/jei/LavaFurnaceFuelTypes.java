package com.skylark193.lavainfused.client.compat.jei;

import java.util.EnumMap;
import java.util.Map;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.furnace.LavaFurnaceTier;

import mezz.jei.api.recipe.types.IRecipeType;

/**
 * JEI recipe types for each tier's dynamically adjusted fuel category.
 */
public final class LavaFurnaceFuelTypes {
    private static final Map<LavaFurnaceTier, IRecipeType<LavaFurnaceFuelRecipe>> TYPES =
            new EnumMap<>(LavaFurnaceTier.class);

    static {
        for (LavaFurnaceTier tier : LavaFurnaceTier.values()) {
            TYPES.put(tier, IRecipeType.create(
                    LavaInfused.MODID,
                    "lava_furnace_fuel_" + tier.id(),
                    LavaFurnaceFuelRecipe.class));
        }
    }

    private LavaFurnaceFuelTypes() {}

    /** Returns the fuel recipe type for the given furnace tier. */
    public static IRecipeType<LavaFurnaceFuelRecipe> typeFor(LavaFurnaceTier tier) {
        return TYPES.get(tier);
    }
}
