package com.skylark193.lavainfused.crusher;

import com.skylark193.lavainfused.dust.DynamicDusts;
import com.skylark193.lavainfused.registry.ModBlocks;

import net.minecraft.world.item.ItemStack;

/** Input predicate shared by the crusher menu, block entity and recipe book. */
public final class CrusherInputs {
    private CrusherInputs() {
    }

    public static boolean isCrushable(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return DynamicDusts.isRawOre(stack)
                || stack.is(ModBlocks.LAVA_INFUSED_COAL_ORE_ITEM.get())
                || stack.is(ModBlocks.LAVA_INFUSED_REDSTONE_ORE_ITEM.get())
                || stack.is(ModBlocks.LAVA_INFUSED_LAPIS_ORE_ITEM.get())
                || stack.is(ModBlocks.LAVA_INFUSED_DIAMOND_ORE_ITEM.get())
                || stack.is(ModBlocks.LAVA_INFUSED_IRON_ORE_ITEM.get())
                || stack.is(ModBlocks.LAVA_INFUSED_GOLD_ORE_ITEM.get());
    }
}
