package com.skylark193.lavainfused.inventory;

import com.skylark193.lavainfused.furnace.LavaFurnaceMath;
import com.skylark193.lavainfused.furnace.LavaFurnaceTier;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Menu shared by all four Lava-Infused furnace tiers.
 *
 * <p>Slots 0-3 mirror vanilla furnace data (lit progress, lit total, cooking
 * progress, cooking total) and slots 4-10 expose the tier, config speed, fuel
 * adjustment state, and live fuel information for the GUI.</p>
 */
public class LavaFurnaceMenu extends AbstractFurnaceMenu {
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
    public static final int DATA_COUNT = 11;

    private final ContainerData furnaceData;

    /** Client-side constructor used by {@link net.minecraft.world.inventory.MenuType}. */
    public LavaFurnaceMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(3), new SimpleContainerData(DATA_COUNT));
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
    }

    /** Configured cooking speed percentage for this furnace tier. */
    public int getSpeedPercent() {
        return furnaceData.get(DATA_SPEED_PERCENT);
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
