package com.skylark193.lavainfused.machine;

import com.skylark193.lavainfused.registry.ModItems;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

/**
 * Shared slot layout and Lava-Infused Coal bonus rules for the Lava-Infused Furnace and Crusher.
 * Both machines keep the vanilla input/fuel/result slots and add a bonus output slot.
 */
public final class MachineSupport {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_RESULT = 2;
    public static final int SLOT_BONUS_RESULT = 3;
    public static final int CONTAINER_SIZE = 4;
    public static final int BONUS_SLOT_X = 138;
    public static final int BONUS_SLOT_Y = 35;
    public static final int LAVA_COAL_VANILLA_BURN_TICKS = 2400;
    public static final int LAVA_COAL_MACHINE_BURN_TICKS = 3200;
    public static final int LAVA_COAL_SPEED_BONUS = 25;
    public static final float LAVA_COAL_DOUBLE_OUTPUT_CHANCE = 0.10F;

    private MachineSupport() {
    }

    public static boolean isLavaInfusedCoal(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModItems.LAVA_INFUSED_COAL.get());
    }

    /** Adds the flat Lava-Infused Coal speed bonus in percentage points to the tier's base speed. */
    public static int effectiveSpeedPercent(int baseSpeed, boolean bonusActive) {
        return bonusActive ? baseSpeed + LAVA_COAL_SPEED_BONUS : baseSpeed;
    }

    public static boolean canAcceptOutput(ItemStack existing, int maxStackSize, ItemStack result) {
        if (existing.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(existing, result)) {
            return false;
        }
        int limit = Math.min(maxStackSize, result.getMaxStackSize());
        return existing.getCount() + result.getCount() <= limit;
    }

    public static void addResult(NonNullList<ItemStack> items, int slot, ItemStack result) {
        if (result.isEmpty()) {
            return;
        }
        ItemStack existing = items.get(slot);
        if (existing.isEmpty()) {
            items.set(slot, result.copy());
            return;
        }
        if (!canAcceptOutput(existing, existing.getMaxStackSize(), result)) {
            return;
        }
        existing.grow(result.getCount());
    }

    /** Returns the machine-specific burn duration for a fuel stack, overriding Lava-Infused Coal. */
    public static int machineBurnTicks(ItemStack stack, int vanillaBurnTicks) {
        return isLavaInfusedCoal(stack) ? LAVA_COAL_MACHINE_BURN_TICKS : vanillaBurnTicks;
    }
}
