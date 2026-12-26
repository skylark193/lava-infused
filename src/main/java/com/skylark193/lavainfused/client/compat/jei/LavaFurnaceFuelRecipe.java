package com.skylark193.lavainfused.client.compat.jei;

import java.util.List;

import com.skylark193.lavainfused.furnace.LavaFurnaceTier;

import net.minecraft.world.item.ItemStack;

/**
 * One fuel entry shown in a tier's JEI fuel category.
 *
 * @param tier furnace tier whose current config speed/fuel setting is displayed
 * @param inputs matching fuel item stacks
 * @param burnTicks vanilla burn time in ticks
 */
public record LavaFurnaceFuelRecipe(LavaFurnaceTier tier, List<ItemStack> inputs, int burnTicks) {
    public LavaFurnaceFuelRecipe {
        inputs = List.copyOf(inputs);
    }
}
