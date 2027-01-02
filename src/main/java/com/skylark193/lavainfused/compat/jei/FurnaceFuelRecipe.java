package com.skylark193.lavainfused.compat.jei;

import net.minecraft.world.item.ItemStack;

/**
 * JEI-only representation of a fuel item. The stack is a single-item copy; burn time is the vanilla
 * value in furnace ticks (or the Lava-Infused Furnace/Crusher burn time for Lava-Infused Coal)
 * before tier speed and fuel adjustment are applied.
 */
public record FurnaceFuelRecipe(ItemStack input, int vanillaBurnTicks) {
}
