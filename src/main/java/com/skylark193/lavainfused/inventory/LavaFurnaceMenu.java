package com.skylark193.lavainfused.inventory;

import com.skylark193.lavainfused.furnace.LavaFurnaceMath;
import com.skylark193.lavainfused.furnace.LavaFurnaceTier;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Menu shared by all four Lava-Infused furnace tiers.
 *
 * <p>Contains the vanilla input, fuel, and result slots plus a bonus output
 * slot at (134, 35) that collects extra outputs from the Lava-Infused Coal
 * bonus. Menu slot indices are: 0 input, 1 fuel, 2 result, 3-38 player
 * inventory, 39 bonus output (container slot 3). Data slots 0-3 mirror vanilla
 * furnace data (lit progress, lit total, cooking progress, cooking total) and
 * slots 4-11 expose the tier, current speed, fuel adjustment state, live fuel
 * information, and Lava-Infused Coal bonus state for the GUI.</p>
 */
public class LavaFurnaceMenu extends AbstractFurnaceMenu {
    public static final int BONUS_RESULT_SLOT = 3;
    public static final int BONUS_RESULT_MENU_SLOT = 39;
    public static final int BONUS_SLOT_X = 134;
    public static final int BONUS_SLOT_Y = 35;

    public static final int DATA_LIT_PROGRESS = 0;
    public static final int DATA_LIT_TOTAL = 1;
    public static final int DATA_COOKING_PROGRESS = 2;
    public static final int DATA_COOKING_TOTAL = 3;
    public static final int DATA_SPEED_PERCENT = 4;
    public static final int DATA_FUEL_ADJUSTMENT = 5;
    public static final int DATA_ITEMS_LEFT_TENTHS = 6;
    public static final int DATA_FUEL_REMAINING_TENTHS = 7;
    public static final int DATA_FUEL_TOTAL_TENTHS = 8;
    public static final int DATA_ACTIVE = 9;
    public static final int DATA_TIER = 10;
    public static final int DATA_LAVA_COAL_BONUS = 11;
    public static final int DATA_COUNT = 12;

    private final ContainerData furnaceData;

    /** Client-side constructor used by {@link net.minecraft.world.inventory.MenuType}. */
    public LavaFurnaceMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(BONUS_RESULT_SLOT + 1),
                new SimpleContainerData(DATA_COUNT));
    }

    /** Server-side constructor receiving the block entity's live container and data. */
    public LavaFurnaceMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(
                ModMenus.LAVA_FURNACE.get(),
                RecipeType.SMELTING,
                RecipePropertySet.FURNACE_INPUT,
                RecipeBookType.FURNACE,
                containerId,
                inventory,
                container,
                data);
        checkContainerDataCount(data, DATA_COUNT);
        this.furnaceData = data;
        this.addSlot(new FurnaceResultSlot(inventory.player, container, BONUS_RESULT_SLOT, BONUS_SLOT_X, BONUS_SLOT_Y));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex == RESULT_SLOT || slotIndex == BONUS_RESULT_MENU_SLOT) {
                if (!this.moveItemStackTo(stack, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, clicked);
            } else if (slotIndex != FUEL_SLOT && slotIndex != INGREDIENT_SLOT) {
                if (this.canSmelt(stack)) {
                    if (!this.moveItemStackTo(stack, INGREDIENT_SLOT, INGREDIENT_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (this.isFuel(stack)) {
                    if (!this.moveItemStackTo(stack, FUEL_SLOT, FUEL_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (slotIndex >= 3 && slotIndex < 30) {
                    if (!this.moveItemStackTo(stack, 30, 39, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (slotIndex >= 30 && slotIndex < 39
                        && !this.moveItemStackTo(stack, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 3, 39, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stack.getCount() == clicked.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stack);
        }
        return clicked;
    }

    /** Current cooking speed percentage, including the Lava-Infused Coal bonus while it burns. */
    public int getSpeedPercent() {
        return furnaceData.get(DATA_SPEED_PERCENT);
    }

    /** Whether the current fuel charge is burning Lava-Infused Coal. */
    public boolean isLavaCoalBonusActive() {
        return furnaceData.get(DATA_LAVA_COAL_BONUS) != 0;
    }

    /** Whether fuel burn time is adjusted for furnace speed. */
    public boolean isFuelAdjustmentEnabled() {
        return furnaceData.get(DATA_FUEL_ADJUSTMENT) != 0;
    }

    /** Items smeltable from remaining fuel, in tenths of an item. */
    public int getItemsLeftTenths() {
        return furnaceData.get(DATA_ITEMS_LEFT_TENTHS);
    }

    /** Remaining fuel duration in tenths of a second. */
    public int getFuelRemainingTenthsSeconds() {
        return furnaceData.get(DATA_FUEL_REMAINING_TENTHS);
    }

    /** Total duration of the current fuel charge in tenths of a second. */
    public int getFuelTotalTenthsSeconds() {
        return furnaceData.get(DATA_FUEL_TOTAL_TENTHS);
    }

    /** Whether the furnace is actively consuming fuel and cooking this tick. */
    public boolean isActivelySmelting() {
        return furnaceData.get(DATA_ACTIVE) != 0;
    }

    /** Current recipe's vanilla cook time in ticks, falling back to 200 when unknown. */
    public int getCookingTotalTimeTicks() {
        int total = furnaceData.get(DATA_COOKING_TOTAL);
        return total > 0 ? total : LavaFurnaceMath.DEFAULT_COOK_TIME_TICKS;
    }

    /** Tier of the furnace this menu belongs to. */
    public LavaFurnaceTier getTier() {
        int ordinal = furnaceData.get(DATA_TIER);
        LavaFurnaceTier[] tiers = LavaFurnaceTier.values();
        return ordinal >= 0 && ordinal < tiers.length ? tiers[ordinal] : LavaFurnaceTier.BASE;
    }
}
