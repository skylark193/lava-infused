package com.skylark193.lavainfused.inventory;

import com.skylark193.lavainfused.crusher.CrusherRecipes;
import com.skylark193.lavainfused.crusher.LavaCrusherMath;
import com.skylark193.lavainfused.crusher.LavaCrusherTier;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Menu shared by all four Lava-Infused crusher tiers.
 *
 * <p>Mirrors the vanilla furnace layout: ore input at (56, 17), fuel at
 * (56, 53), crushed output at (116, 35), and a bonus output slot at (134, 35)
 * for extra outputs from the Lava-Infused Coal bonus. Menu slot indices are:
 * 0 input, 1 fuel, 2 result, 3-38 player inventory, 39 bonus output
 * (container slot 3). Data slots 0-3 mirror the furnace-style progress
 * fields, while 4-11 expose tier, current speed, fuel adjustment, live fuel
 * information, and Lava-Infused Coal bonus state for the GUI.</p>
 */
public class LavaCrusherMenu extends AbstractContainerMenu {
    public static final int INGREDIENT_SLOT = 0;
    public static final int FUEL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    public static final int BONUS_RESULT_SLOT = 3;
    public static final int SLOT_COUNT = 4;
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

    private static final int INV_SLOT_START = 3;
    private static final int INV_SLOT_END = 30;
    private static final int HOTBAR_SLOT_START = 30;
    private static final int HOTBAR_SLOT_END = 39;

    private final Container container;
    private final ContainerData crusherData;
    protected final Level level;

    /** Client-side constructor used by {@link net.minecraft.world.inventory.MenuType}. */
    public LavaCrusherMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(SLOT_COUNT), new SimpleContainerData(DATA_COUNT));
    }

    /** Server-side constructor receiving the block entity's live container and data. */
    public LavaCrusherMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.LAVA_CRUSHER.get(), containerId);
        checkContainerSize(container, SLOT_COUNT);
        checkContainerDataCount(data, DATA_COUNT);
        this.container = container;
        this.crusherData = data;
        this.level = inventory.player.level();

        this.addSlot(new Slot(container, INGREDIENT_SLOT, 56, 17) {
            @Override
            public boolean mayPlace(ItemStack itemStack) {
                return CrusherRecipes.isCrushable(itemStack.getItem());
            }
        });
        this.addSlot(new Slot(container, FUEL_SLOT, 56, 53) {
            @Override
            public boolean mayPlace(ItemStack itemStack) {
                return itemStack.getBurnTime(RecipeType.SMELTING, LavaCrusherMenu.this.level.fuelValues()) > 0;
            }
        });
        this.addSlot(new FurnaceResultSlot(inventory.player, container, RESULT_SLOT, 116, 35));
        this.addStandardInventorySlots(inventory, 8, 84);
        this.addSlot(new FurnaceResultSlot(inventory.player, container, BONUS_RESULT_SLOT, BONUS_SLOT_X, BONUS_SLOT_Y));
        this.addDataSlots(data);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    /** Whether the stack has a crusher result. */
    public boolean canCrush(ItemStack itemStack) {
        return CrusherRecipes.isCrushable(itemStack.getItem());
    }

    /** Whether the stack is valid crusher fuel. */
    public boolean isFuel(ItemStack itemStack) {
        return itemStack.getBurnTime(RecipeType.SMELTING, this.level.fuelValues()) > 0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex == RESULT_SLOT || slotIndex == BONUS_RESULT_MENU_SLOT) {
                if (!this.moveItemStackTo(stack, INV_SLOT_START, HOTBAR_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, clicked);
            } else if (slotIndex != FUEL_SLOT && slotIndex != INGREDIENT_SLOT) {
                if (this.canCrush(stack)) {
                    if (!this.moveItemStackTo(stack, INGREDIENT_SLOT, INGREDIENT_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (this.isFuel(stack)) {
                    if (!this.moveItemStackTo(stack, FUEL_SLOT, FUEL_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (slotIndex >= INV_SLOT_START && slotIndex < INV_SLOT_END) {
                    if (!this.moveItemStackTo(stack, HOTBAR_SLOT_START, HOTBAR_SLOT_END, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (slotIndex >= HOTBAR_SLOT_START && slotIndex < HOTBAR_SLOT_END
                        && !this.moveItemStackTo(stack, INV_SLOT_START, INV_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, INV_SLOT_START, HOTBAR_SLOT_END, false)) {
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

    /** Crushing progress as a 0..1 fraction. */
    public float getBurnProgress() {
        int current = this.crusherData.get(DATA_COOKING_PROGRESS);
        int total = this.crusherData.get(DATA_COOKING_TOTAL);
        return total != 0 && current != 0 ? clampFraction((float) current / total) : 0.0F;
    }

    /** Remaining fuel as a 0..1 fraction for the flame indicator. */
    public float getLitProgress() {
        int litDuration = this.crusherData.get(DATA_LIT_TOTAL);
        if (litDuration == 0) {
            litDuration = 1000;
        }
        return clampFraction((float) this.crusherData.get(DATA_LIT_PROGRESS) / litDuration);
    }

    /** Whether stored fuel is currently burning. */
    public boolean isLit() {
        return this.crusherData.get(DATA_LIT_PROGRESS) > 0;
    }

    private static float clampFraction(float value) {
        return Math.clamp(value, 0.0F, 1.0F);
    }

    /** Current crushing speed percentage, including the Lava-Infused Coal bonus while it burns. */
    public int getSpeedPercent() {
        return crusherData.get(DATA_SPEED_PERCENT);
    }

    /** Whether the current fuel charge is burning Lava-Infused Coal. */
    public boolean isLavaCoalBonusActive() {
        return crusherData.get(DATA_LAVA_COAL_BONUS) != 0;
    }

    /** Whether fuel burn time is adjusted for crusher speed. */
    public boolean isFuelAdjustmentEnabled() {
        return crusherData.get(DATA_FUEL_ADJUSTMENT) != 0;
    }

    /** Crushing cycles still powered by remaining fuel, in tenths of a cycle. */
    public int getItemsLeftTenths() {
        return crusherData.get(DATA_ITEMS_LEFT_TENTHS);
    }

    /** Remaining fuel duration in tenths of a second. */
    public int getFuelRemainingTenthsSeconds() {
        return crusherData.get(DATA_FUEL_REMAINING_TENTHS);
    }

    /** Total duration of the current fuel charge in tenths of a second. */
    public int getFuelTotalTenthsSeconds() {
        return crusherData.get(DATA_FUEL_TOTAL_TENTHS);
    }

    /** Whether the crusher is actively consuming fuel and crushing this tick. */
    public boolean isActivelyCrushing() {
        return crusherData.get(DATA_ACTIVE) != 0;
    }

    /** Current crushing cycle time in ticks, falling back to 200 when unknown. */
    public int getCookingTotalTimeTicks() {
        int total = crusherData.get(DATA_COOKING_TOTAL);
        return total > 0 ? total : LavaCrusherMath.DEFAULT_CRUSH_TIME_TICKS;
    }

    /** Tier of the crusher this menu belongs to. */
    public LavaCrusherTier getTier() {
        int ordinal = crusherData.get(DATA_TIER);
        LavaCrusherTier[] tiers = LavaCrusherTier.values();
        return ordinal >= 0 && ordinal < tiers.length ? tiers[ordinal] : LavaCrusherTier.BASE;
    }
}
