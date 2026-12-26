package com.skylark193.lavainfused.block.entity;

import com.skylark193.lavainfused.block.LavaFurnaceBlock;
import com.skylark193.lavainfused.config.LavaInfusedConfig;
import com.skylark193.lavainfused.fuel.LavaCoalBonus;
import com.skylark193.lavainfused.furnace.LavaFurnaceMath;
import com.skylark193.lavainfused.furnace.LavaFurnaceTier;
import com.skylark193.lavainfused.inventory.LavaFurnaceMenu;
import com.skylark193.lavainfused.item.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Block entity for all tiered Lava-Infused furnaces.
 *
 * <p>Extends the vanilla furnace block entity for inventory, hopper, recipe
 * award, and loot behaviour while replacing the cooking loop with a
 * configurable units-based accelerator. The vanilla private cooking fields are
 * mirrored each tick through the inherited {@code dataAccess} so Jade's
 * built-in furnace provider can keep displaying the input/progress/output
 * row.</p>
 */
public class LavaFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
    /** Container slot holding extra outputs produced by the Lava-Infused Coal bonus. */
    public static final int SLOT_BONUS_RESULT = 3;

    private static final int[] SLOTS_FOR_UP = {SLOT_INPUT};
    private static final int[] SLOTS_FOR_DOWN = {SLOT_RESULT, SLOT_BONUS_RESULT, SLOT_FUEL};
    private static final int[] SLOTS_FOR_SIDES = {SLOT_FUEL};

    private static final String TAG_COOKING_PROGRESS_UNITS = "lava_cooking_progress_units";
    private static final String TAG_COOKING_TOTAL_TICKS = "lava_cooking_total_ticks";
    private static final String TAG_LAST_COOKING_TOTAL_TICKS = "lava_last_cooking_total_ticks";
    private static final String TAG_FUEL_REMAINING_UNITS = "lava_fuel_remaining_units";
    private static final String TAG_FUEL_TOTAL_UNITS = "lava_fuel_total_units";
    private static final String TAG_LAVA_COAL_FUEL = "lava_coal_fuel";

    private final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> lavaQuickCheck =
            RecipeManager.createCheck(RecipeType.SMELTING);

    private long cookingProgressUnits;
    private int cookingTotalTimeTicks;
    /** Last loaded recipe's cook time, kept so stored fuel can show an estimate while idle. */
    private int lastCookingTotalTimeTicks;
    private long fuelRemainingUnits;
    private long fuelTotalUnits;
    /** Whether the current fuel charge came from Lava-Infused Coal. */
    private boolean lavaCoalFuel;
    private boolean active;

    /** Set when the input changes inside a transfer transaction; flushed on root commit. */
    private boolean furnaceNeedsCookingReset;
    private final SnapshotJournal<Boolean> furnaceCookingResetJournal = new SnapshotJournal<>() {
        @Override
        protected Boolean createSnapshot() {
            return furnaceNeedsCookingReset;
        }

        @Override
        protected void revertToSnapshot(Boolean snapshot) {
            furnaceNeedsCookingReset = snapshot;
        }

        @Override
        protected void onRootCommit(Boolean originalState) {
            if (furnaceNeedsCookingReset) {
                if (level instanceof ServerLevel) {
                    resetCookingProgress();
                    syncProgressMirror();
                }
                furnaceNeedsCookingReset = false;
            }
        }
    };

    private final ContainerData furnaceData = new ContainerData() {
        @Override
        public int get(int dataId) {
            return switch (dataId) {
                case LavaFurnaceMenu.DATA_LIT_PROGRESS -> active
                        ? Math.max(1, LavaFurnaceMath.litProgressPermille(fuelRemainingUnits, fuelTotalUnits))
                        : 0;
                case LavaFurnaceMenu.DATA_LIT_TOTAL -> 1000;
                case LavaFurnaceMenu.DATA_COOKING_PROGRESS -> clampShort(
                        Math.min(Math.min(cookingProgressUnits / LavaFurnaceMath.UNITS_PER_TICK,
                                Math.max(0, cookingTotalTimeTicks)), Short.MAX_VALUE));
                case LavaFurnaceMenu.DATA_COOKING_TOTAL -> clampShort(cookingTotalTimeTicks);
                case LavaFurnaceMenu.DATA_SPEED_PERCENT -> getCurrentSpeedPercent();
                case LavaFurnaceMenu.DATA_FUEL_ADJUSTMENT -> isFuelAdjustmentEnabled() ? 1 : 0;
                case LavaFurnaceMenu.DATA_ITEMS_LEFT_TENTHS -> clampShort(getItemsLeftTenths());
                case LavaFurnaceMenu.DATA_FUEL_REMAINING_TENTHS -> clampShort(getFuelRemainingTenthsSeconds());
                case LavaFurnaceMenu.DATA_FUEL_TOTAL_TENTHS -> clampShort(getFuelTotalTenthsSeconds());
                case LavaFurnaceMenu.DATA_ACTIVE -> active ? 1 : 0;
                case LavaFurnaceMenu.DATA_TIER -> tier().ordinal();
                case LavaFurnaceMenu.DATA_LAVA_COAL_BONUS -> isLavaCoalBonusActive() ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int dataId, int value) {
            // Server-side container data is derived each tick; the client uses SimpleContainerData.
        }

        @Override
        public int getCount() {
            return LavaFurnaceMenu.DATA_COUNT;
        }
    };

    public LavaFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAVA_FURNACE.get(), pos, state, RecipeType.SMELTING);
        this.items = NonNullList.withSize(SLOT_BONUS_RESULT + 1, ItemStack.EMPTY);
    }

    /** Tier of this furnace, derived from the block instance. */
    public LavaFurnaceTier tier() {
        return getBlockState().getBlock() instanceof LavaFurnaceBlock block
                ? block.tier()
                : LavaFurnaceTier.BASE;
    }

    /** Live configured speed percentage for this tier. */
    public int getConfiguredSpeedPercent() {
        return LavaInfusedConfig.getFurnaceSpeedPercent(tier());
    }

    /** Whether the current fuel charge is Lava-Infused Coal and still burning. */
    public boolean isLavaCoalBonusActive() {
        return lavaCoalFuel && fuelRemainingUnits > 0L;
    }

    /** Effective speed percentage including the Lava-Infused Coal bonus while it burns. */
    public int getCurrentSpeedPercent() {
        return LavaCoalBonus.effectiveSpeedPercent(getConfiguredSpeedPercent(), isLavaCoalBonusActive());
    }

    /** Whether fuel burn time is currently adjusted for speed. */
    public boolean isFuelAdjustmentEnabled() {
        return LavaInfusedConfig.isFurnaceFuelAdjustmentEnabled();
    }

    /** Whether the furnace consumed fuel and cooked this tick. */
    public boolean isActivelySmelting() {
        return active;
    }

    /** Remaining fuel in internal units. */
    public long getFuelRemainingUnits() {
        return fuelRemainingUnits;
    }

    /** Items smeltable from remaining fuel, in tenths of an item. */
    public int getItemsLeftTenths() {
        int cookTicks = cookingTotalTimeTicks > 0 ? cookingTotalTimeTicks
                : lastCookingTotalTimeTicks > 0 ? lastCookingTotalTimeTicks
                : LavaFurnaceMath.DEFAULT_COOK_TIME_TICKS;
        return clampShort(LavaFurnaceMath.itemsLeftTenths(fuelRemainingUnits, cookTicks));
    }

    /** Remaining fuel duration in tenths of a second at current speed. */
    public long getFuelRemainingTenthsSeconds() {
        return LavaFurnaceMath.fuelDurationTenthsSeconds(fuelRemainingUnits, getCurrentSpeedPercent());
    }

    /** Total duration of the current fuel charge in tenths of a second at current speed. */
    public long getFuelTotalTenthsSeconds() {
        return LavaFurnaceMath.fuelDurationTenthsSeconds(fuelTotalUnits, getCurrentSpeedPercent());
    }

    /** Cooking progress in permille (0..1000). */
    public int getProgressPermille() {
        if (cookingTotalTimeTicks <= 0) {
            return 0;
        }
        return LavaFurnaceMath.progressPermille(
                cookingProgressUnits, LavaFurnaceMath.targetUnits(cookingTotalTimeTicks));
    }

    /** Cooking progress in whole vanilla-style ticks for display. */
    public int getCookingProgressTicks() {
        return clampShort(cookingProgressUnits / LavaFurnaceMath.UNITS_PER_TICK);
    }

    /** Current recipe's vanilla cook time in ticks, or 0 when none is loaded. */
    public int getCookingTotalTimeTicks() {
        return cookingTotalTimeTicks;
    }

    @Override
    public Component getDefaultName() {
        return Component.translatable(tier().translationKey());
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new LavaFurnaceMenu(containerId, inventory, this, this.furnaceData);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.cookingProgressUnits = Math.max(0L, input.getLongOr(TAG_COOKING_PROGRESS_UNITS, 0L));
        this.cookingTotalTimeTicks = Math.max(0, input.getIntOr(TAG_COOKING_TOTAL_TICKS, 0));
        this.lastCookingTotalTimeTicks = Math.max(this.cookingTotalTimeTicks,
                input.getIntOr(TAG_LAST_COOKING_TOTAL_TICKS, 0));
        this.fuelRemainingUnits = Math.max(0L, input.getLongOr(TAG_FUEL_REMAINING_UNITS, 0L));
        this.fuelTotalUnits = Math.max(this.fuelRemainingUnits, input.getLongOr(TAG_FUEL_TOTAL_UNITS, 0L));
        this.lavaCoalFuel = input.getBooleanOr(TAG_LAVA_COAL_FUEL, false) && this.fuelRemainingUnits > 0L;
        this.active = false;
        this.syncProgressMirror();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong(TAG_COOKING_PROGRESS_UNITS, this.cookingProgressUnits);
        output.putInt(TAG_COOKING_TOTAL_TICKS, this.cookingTotalTimeTicks);
        output.putInt(TAG_LAST_COOKING_TOTAL_TICKS, this.lastCookingTotalTimeTicks);
        output.putLong(TAG_FUEL_REMAINING_UNITS, this.fuelRemainingUnits);
        output.putLong(TAG_FUEL_TOTAL_UNITS, this.fuelTotalUnits);
        output.putBoolean(TAG_LAVA_COAL_FUEL, this.lavaCoalFuel);
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        if (direction == Direction.DOWN) {
            return SLOTS_FOR_DOWN;
        }
        return direction == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack itemStack) {
        if (slot == SLOT_RESULT || slot == SLOT_BONUS_RESULT) {
            return false;
        }
        if (slot == SLOT_FUEL) {
            if (this.level == null) {
                return false;
            }
            return itemStack.getBurnTime(RecipeType.SMELTING, this.level.fuelValues()) > 0
                    || itemStack.is(Items.BUCKET) && !this.items.get(SLOT_FUEL).is(Items.BUCKET);
        }
        return slot == SLOT_INPUT;
    }

    @Override
    public void setItem(int slot, ItemStack itemStack, boolean insideTransaction) {
        ItemStack oldStack = this.items.get(slot);
        boolean same = !itemStack.isEmpty() && ItemStack.isSameItemSameComponents(oldStack, itemStack);
        super.setItem(slot, itemStack, insideTransaction);
        if (slot == SLOT_INPUT && !same && !insideTransaction && this.level instanceof ServerLevel) {
            resetCookingProgress();
            syncProgressMirror();
        }
    }

    @Override
    public void onTransfer(int slot, int amountChange, TransactionContext transaction) {
        if (slot == SLOT_INPUT) {
            int currentAmount = getItem(slot).getCount();
            if (currentAmount == 0 || currentAmount == amountChange) {
                furnaceCookingResetJournal.updateSnapshots(transaction);
                furnaceNeedsCookingReset = true;
            }
        }
    }

    /** Clears cooking progress and stops active processing, preserving stored fuel. */
    private void resetCookingProgress() {
        boolean hadProgress = cookingProgressUnits != 0L || cookingTotalTimeTicks != 0;
        cookingProgressUnits = 0L;
        cookingTotalTimeTicks = 0;
        active = false;
        if (hadProgress) {
            setChanged();
        }
    }

    /** Mirrors progress into the vanilla private fields read by Jade's built-in furnace provider. */
    private void syncProgressMirror() {
        int total = clampShort(Math.max(0, cookingTotalTimeTicks));
        int progress = Math.min(clampShort(cookingProgressUnits / LavaFurnaceMath.UNITS_PER_TICK), total);
        this.dataAccess.set(DATA_COOKING_PROGRESS, progress);
        this.dataAccess.set(DATA_COOKING_TOTAL_TIME, total);
    }

    private static int clampShort(long value) {
        return (int) Math.clamp(value, 0L, Short.MAX_VALUE);
    }

    /**
     * Server tick for a Lava-Infused furnace.
     *
     * <p>Fuel is only charged when a valid recipe and room in both the normal
     * and bonus output slots exist, and stored fuel pauses when the furnace is
     * idle or blocked so no fuel is wasted. While a Lava-Infused Coal charge
     * burns, speed is boosted and finished items roll for an extra bonus
     * output.</p>
     */
    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, LavaFurnaceBlockEntity entity) {
        boolean changed = false;
        int configuredSpeed = entity.getConfiguredSpeedPercent();
        boolean adjustFuel = entity.isFuelAdjustmentEnabled();

        ItemStack input = entity.items.get(SLOT_INPUT);
        ItemStack fuel = entity.items.get(SLOT_FUEL);

        RecipeHolder<? extends AbstractCookingRecipe> recipe = null;
        ItemStack burnResult = ItemStack.EMPTY;

        if (!input.isEmpty()) {
            SingleRecipeInput recipeInput = new SingleRecipeInput(input);
            recipe = entity.lavaQuickCheck.getRecipeFor(recipeInput, level).orElse(null);
            if (recipe != null) {
                burnResult = recipe.value().assemble(recipeInput);
                if (burnResult.isEmpty() || !entity.isOutputCompatible(burnResult)) {
                    recipe = null;
                    burnResult = ItemStack.EMPTY;
                }
            }
        }

        if (recipe == null) {
            // No valid recipe: clear partial progress but keep any stored fuel for the next item.
            if (entity.cookingProgressUnits != 0L || entity.cookingTotalTimeTicks != 0) {
                entity.cookingProgressUnits = 0L;
                entity.cookingTotalTimeTicks = 0;
                changed = true;
            }
            entity.active = false;
        } else {
            int recipeCookTicks = recipe.value().cookingTime();
            if (entity.cookingTotalTimeTicks != recipeCookTicks) {
                entity.cookingTotalTimeTicks = recipeCookTicks;
                changed = true;
            }
            if (entity.lastCookingTotalTimeTicks != recipeCookTicks) {
                entity.lastCookingTotalTimeTicks = recipeCookTicks;
                changed = true;
            }
            long targetUnits = LavaFurnaceMath.targetUnits(recipeCookTicks);

            // Both output slots must have room for a result before processing starts.
            if (!entity.canAcceptResult(burnResult)) {
                entity.active = false;
            } else {
                if (entity.fuelRemainingUnits <= 0L && !fuel.isEmpty()) {
                    boolean lavaCoal = fuel.is(ModItems.LAVA_INFUSED_COAL.get());
                    int burnTicks = LavaCoalBonus.machineBurnTicks(
                            entity.getBurnDuration(level.fuelValues(), fuel), lavaCoal);
                    long newFuelUnits = LavaFurnaceMath.fuelUnits(burnTicks, configuredSpeed, adjustFuel);
                    if (newFuelUnits > 0L) {
                        consumeFuel(entity.items, fuel);
                        entity.fuelRemainingUnits = newFuelUnits;
                        entity.fuelTotalUnits = newFuelUnits;
                        entity.lavaCoalFuel = lavaCoal;
                        changed = true;
                    }
                }

                if (entity.fuelRemainingUnits > 0L) {
                    boolean lavaCoalBonus = entity.lavaCoalFuel;
                    int activeSpeed = LavaCoalBonus.effectiveSpeedPercent(configuredSpeed, lavaCoalBonus);
                    long step = Math.min((long) activeSpeed, entity.fuelRemainingUnits);
                    entity.fuelRemainingUnits -= step;
                    entity.cookingProgressUnits += step;
                    entity.active = true;
                    changed = true;

                    while (entity.cookingProgressUnits >= targetUnits) {
                        if (input.isEmpty()) {
                            entity.cookingProgressUnits = 0L;
                            entity.cookingTotalTimeTicks = 0;
                            break;
                        }
                        if (!entity.canAcceptResult(burnResult)) {
                            break;
                        }
                        boolean doubleOutput = lavaCoalBonus
                                && LavaCoalBonus.shouldDoubleOutput(level.getRandom().nextFloat());
                        burn(entity.items, input, burnResult, doubleOutput);
                        entity.setRecipeUsed(recipe);
                        entity.cookingProgressUnits -= targetUnits;
                        changed = true;
                        if (input.isEmpty()) {
                            entity.cookingProgressUnits = 0L;
                            entity.cookingTotalTimeTicks = 0;
                            break;
                        }
                    }

                    if (entity.fuelRemainingUnits <= 0L) {
                        entity.fuelTotalUnits = 0L;
                        if (entity.lavaCoalFuel) {
                            entity.lavaCoalFuel = false;
                            changed = true;
                        }
                    }
                } else {
                    entity.active = false;
                }
            }
        }

        boolean wasLit = state.getValue(AbstractFurnaceBlock.LIT);
        boolean lit = entity.active;
        if (wasLit != lit) {
            state = state.setValue(AbstractFurnaceBlock.LIT, lit);
            level.setBlock(pos, state, 3);
            changed = true;
        }

        entity.syncProgressMirror();

        if (changed) {
            setChanged(level, pos, state);
        }
    }

    private boolean isOutputCompatible(ItemStack burnResult) {
        return isSlotCompatible(SLOT_RESULT, burnResult) && isSlotCompatible(SLOT_BONUS_RESULT, burnResult);
    }

    private boolean isSlotCompatible(int slot, ItemStack burnResult) {
        ItemStack resultStack = this.items.get(slot);
        return resultStack.isEmpty() || ItemStack.isSameItemSameComponents(resultStack, burnResult);
    }

    private boolean canAcceptResult(ItemStack burnResult) {
        return canAcceptInSlot(SLOT_RESULT, burnResult) && canAcceptInSlot(SLOT_BONUS_RESULT, burnResult);
    }

    private boolean canAcceptInSlot(int slot, ItemStack burnResult) {
        ItemStack resultStack = this.items.get(slot);
        if (resultStack.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(resultStack, burnResult)) {
            return false;
        }
        int combined = resultStack.getCount() + burnResult.getCount();
        int maxResultCount = Math.min(this.getMaxStackSize(), burnResult.getMaxStackSize());
        return combined <= maxResultCount;
    }

    private static void consumeFuel(NonNullList<ItemStack> items, ItemStack fuel) {
        ItemStackTemplate remainder = fuel.getCraftingRemainder();
        fuel.shrink(1);
        if (fuel.isEmpty()) {
            items.set(SLOT_FUEL, remainder != null ? remainder.create() : ItemStack.EMPTY);
        }
    }

    private static void burn(NonNullList<ItemStack> items, ItemStack inputItemStack, ItemStack result,
            boolean doubleOutput) {
        ItemStack resultItemStack = items.get(SLOT_RESULT);
        if (resultItemStack.isEmpty()) {
            items.set(SLOT_RESULT, result.copy());
        } else {
            resultItemStack.grow(result.getCount());
        }

        if (doubleOutput) {
            ItemStack bonusStack = items.get(SLOT_BONUS_RESULT);
            if (bonusStack.isEmpty()) {
                items.set(SLOT_BONUS_RESULT, result.copy());
            } else {
                bonusStack.grow(result.getCount());
            }
        }

        if (inputItemStack.is(Items.WET_SPONGE) && !items.get(SLOT_FUEL).isEmpty() && items.get(SLOT_FUEL).is(Items.BUCKET)) {
            items.set(SLOT_FUEL, new ItemStack(Items.WATER_BUCKET));
        }

        inputItemStack.shrink(1);
    }
}
