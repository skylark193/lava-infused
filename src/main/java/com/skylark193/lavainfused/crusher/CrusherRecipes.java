package com.skylark193.lavainfused.crusher;

import com.skylark193.lavainfused.dust.DustCatalog;
import com.skylark193.lavainfused.item.ModItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Resolves the Lava-Infused crusher output for an input item.
 *
 * <p>Lava-Infused ores crush directly into
 * {@link LavaCrusherMath#LAVA_ORE_OUTPUT_COUNT} of their material item. Every
 * other crushable input goes through {@link DustCatalog} for raw ore to dust
 * crushing.</p>
 */
public final class CrusherRecipes {
    private CrusherRecipes() {}

    /** Result stack produced by crushing one of the given item, or empty when invalid. */
    public static ItemStack resultFor(Item item) {
        ItemStack lavaOre = lavaOreResult(item);
        if (!lavaOre.isEmpty()) {
            return lavaOre;
        }
        DustCatalog.DustEntry dustEntry = DustCatalog.entryForRawOre(item);
        if (dustEntry == null) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(dustEntry.dustItem(), LavaCrusherMath.OUTPUT_COUNT);
    }

    /** Whether the item can be crushed. */
    public static boolean isCrushable(Item item) {
        return !resultFor(item).isEmpty();
    }

    private static ItemStack lavaOreResult(Item item) {
        Item output = lavaOreOutput(item);
        return output == null ? ItemStack.EMPTY : new ItemStack(output, LavaCrusherMath.LAVA_ORE_OUTPUT_COUNT);
    }

    private static Item lavaOreOutput(Item item) {
        if (item == ModItems.LAVA_INFUSED_COAL_ORE.get()) {
            return ModItems.LAVA_INFUSED_COAL.get();
        }
        if (item == ModItems.LAVA_INFUSED_REDSTONE_ORE.get()) {
            return ModItems.LAVA_INFUSED_REDSTONE.get();
        }
        if (item == ModItems.LAVA_INFUSED_LAPIS_ORE.get()) {
            return ModItems.LAVA_INFUSED_LAPIS_LAZULI.get();
        }
        if (item == ModItems.LAVA_INFUSED_DIAMOND_ORE.get()) {
            return ModItems.LAVA_INFUSED_DIAMOND.get();
        }
        return null;
    }
}
