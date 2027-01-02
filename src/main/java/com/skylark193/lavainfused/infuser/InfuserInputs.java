package com.skylark193.lavainfused.infuser;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Input predicate shared by the infuser menu, block entity and recipe book. */
public final class InfuserInputs {
    private InfuserInputs() {
    }

    public static boolean isInfusable(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.is(Items.COAL)
                || stack.is(Items.REDSTONE)
                || stack.is(Items.LAPIS_LAZULI)
                || stack.is(Items.DIAMOND)
                || stack.is(Items.IRON_INGOT)
                || stack.is(Items.GOLD_INGOT)
                || stack.is(Items.COAL_BLOCK)
                || stack.is(Items.REDSTONE_BLOCK)
                || stack.is(Items.LAPIS_BLOCK)
                || stack.is(Items.DIAMOND_BLOCK)
                || stack.is(Items.IRON_BLOCK)
                || stack.is(Items.GOLD_BLOCK)
                || stack.is(Items.STONE)
                || stack.is(Items.COBBLESTONE)
                || stack.is(Items.DEEPSLATE)
                || stack.is(Items.COBBLED_DEEPSLATE)
                || stack.is(Items.SMOOTH_STONE);
    }
}
