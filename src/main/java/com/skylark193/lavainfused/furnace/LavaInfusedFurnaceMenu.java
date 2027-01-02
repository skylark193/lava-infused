package com.skylark193.lavainfused.furnace;

import com.skylark193.lavainfused.registry.ModMenus;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;

public class LavaInfusedFurnaceMenu extends AbstractFurnaceMenu {
    public static final int DATA_COUNT = 12;
    private static final int DATA_LIT_REMAINING_LOW = 4;
    private static final int DATA_LIT_REMAINING_HIGH = 5;
    private static final int DATA_LIT_TOTAL_LOW = 6;
    private static final int DATA_LIT_TOTAL_HIGH = 7;
    private static final int DATA_SPEED_PERCENT = 8;
    private static final int DATA_ITEMS_LEFT = 9;
    private static final int DATA_TIER_ORDINAL = 10;
    private static final int DATA_FLAGS = 11;
    private static final int FLAG_RESERVED_FUEL = 1;
    private static final int FLAG_ACTIVE = 2;
    private static final int FLAG_FUEL_ADJUSTED = 4;

    private final ContainerData data;

    protected LavaInfusedFurnaceMenu(MenuType<?> menuType, int containerId, Inventory inventory, Container container, ContainerData data) {
        super(
                menuType,
                RecipeType.SMELTING,
                RecipePropertySet.FURNACE_INPUT,
                RecipeBookType.FURNACE,
                containerId,
                inventory,
                container,
                data);
        this.data = data;
    }

    public LavaInfusedFurnaceMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        this(ModMenus.LAVA_INFUSED_FURNACE_MENU.get(), containerId, inventory, container, data);
    }

    public LavaInfusedFurnaceMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(3), new SimpleContainerData(DATA_COUNT));
    }

    public int getSpeedPercent() {
        return this.data.get(DATA_SPEED_PERCENT);
    }

    public int getItemsLeft() {
        return this.data.get(DATA_ITEMS_LEFT);
    }

    public int getTierOrdinal() {
        return this.data.get(DATA_TIER_ORDINAL);
    }

    public FurnaceTier getTier() {
        return FurnaceTier.byOrdinal(this.getTierOrdinal());
    }

    public int getFlags() {
        return this.data.get(DATA_FLAGS);
    }

    public boolean isProcessing() {
        return (this.getFlags() & FLAG_ACTIVE) != 0;
    }

    public boolean isFuelAdjusted() {
        return (this.getFlags() & FLAG_FUEL_ADJUSTED) != 0;
    }

    public boolean hasReservedFuel() {
        return (this.getFlags() & FLAG_RESERVED_FUEL) != 0;
    }

    public int getLitTimeRemaining() {
        return ((this.data.get(DATA_LIT_REMAINING_HIGH) & 0xFFFF) << 16) | (this.data.get(DATA_LIT_REMAINING_LOW) & 0xFFFF);
    }

    public int getLitTotalTime() {
        return ((this.data.get(DATA_LIT_TOTAL_HIGH) & 0xFFFF) << 16) | (this.data.get(DATA_LIT_TOTAL_LOW) & 0xFFFF);
    }

    public int getProgressPermille() {
        return this.data.get(2);
    }

    public int getProgressPercent() {
        return this.getProgressPermille() / 10;
    }
}
