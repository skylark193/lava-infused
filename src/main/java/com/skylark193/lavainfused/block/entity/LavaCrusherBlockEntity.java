package com.skylark193.lavainfused.block.entity;

import com.skylark193.lavainfused.block.LavaCrusherBlock;
import com.skylark193.lavainfused.config.LavaInfusedConfig;
import com.skylark193.lavainfused.crusher.CrusherRecipes;
import com.skylark193.lavainfused.crusher.LavaCrusherMath;
import com.skylark193.lavainfused.crusher.LavaCrusherTier;
import com.skylark193.lavainfused.fuel.LavaCoalBonus;
import com.skylark193.lavainfused.inventory.LavaCrusherMenu;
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
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Block entity for all tiered Lava-Infused crushers.
 *
 * <p>Extends the vanilla furnace block entity for inventory, hopper, loot, and
 * fuel-slot behaviour while replacing the cooking loop with a configurable
 * units-based accelerator. Lava-Infused ores crush into
 * {@link LavaCrusherMath#LAVA_ORE_OUTPUT_COUNT} material items and raw ores
 * crush into {@link LavaCrusherMath#OUTPUT_COUNT} dusts through
 * {@link CrusherRecipes}.</p>
 */
public class LavaCrusherBlockEntity extends AbstractFurnaceBlockEntity {
    /** Container slot holding extra outputs produced by the Lava-Infused Coal bonus. */
    public static final int SLOT_BONUS_RESULT = 3;

    private static final int[] SLOTS_FOR_UP = {SLOT_INPUT};
    private static final int[] SLOTS_FOR_DOWN = {SLOT_RESULT, SLOT_BONUS_RESULT, SLOT_FUEL};
    private static final int[] SLOTS_FOR_SIDES = {SLOT_FUEL};

    private static final String TAG_PROGRESS_UNITS = "lava_crusher_progress_units";
    private static final String TAG_FUEL_REMAINING_UNITS = "lava_crusher_fuel_remaining_units";
    private static final String TAG_FUEL_TOTAL_UNITS = "lava_crusher_fuel_total_units";
    private static final String TAG_LAVA_COAL_FUEL = "lava_crusher_lava_coal_fuel";

    private long cookingProgressUnits;
    private long fuelRemainingUnits;
    private long fuelTotalUnits;
    /** Whether the current fuel charge came from Lava-Infused Coal. */
    private boolean lavaCoalFuel;
    private boolean active;

    /** Set when the input changes inside a transfer transaction; flushed on root commit. */
    private boolean crusherNeedsCookingReset;
    private final SnapshotJournal<Boolean> crusherCookingResetJournal = new SnapshotJournal<>() {
        @Override
        protected Boolean createSnapshot() {
            return crusherNeedsCookingReset;
        }

        @Override
        protected void revertToSnapshot(Boolean snapshot) {
            crusherNeedsCookingReset = snapshot;
        }

        @Override
        protected void onRootCommit(Boolean originalState) {
            if (crusherNeedsCookingReset) {
                if (level instanceof ServerLevel) {
                    resetCookingProgress();
                    syncProgressMirror();
                }
                crusherNeedsCookingReset = false;
            }
        }
    };

    private final ContainerData crusherData = new ContainerData() {
        @Override
        public int get(int dataId) {
            return switch (dataId) {
                case LavaCrusherMenu.DATA_LIT_PROGRESS -> active
                        ? Math.max(1, LavaCrusherMath.litProgressPermille(fuelRemainingUnits, fuelTotalUnits))
                        : 0;
                case LavaCrusherMenu.DATA_LIT_TOTAL -> 1000;
                case LavaCrusherMenu.DATA_COOKING_PROGRESS -> clampShort(
                        Math.min(cookingProgressUnits / LavaCrusherMath.UNITS_PER_TICK,
                                LavaCrusherMath.DEFAULT_CRUSH_TIME_TICKS));
                case LavaCrusherMenu.DATA_COOKING_TOTAL -> LavaCrusherMath.DEFAULT_CRUSH_TIME_TICKS;
                case LavaCrusherMenu.DATA_SPEED_PERCENT -> getCurrentSpeedPercent();
                case LavaCrusherMenu.DATA_FUEL_ADJUSTMENT -> isFuelAdjustmentEnabled() ? 1 : 0;
                case LavaCrusherMenu.DATA_ITEMS_LEFT_TENTHS -> clampShort(getItemsLeftTenths());
                case LavaCrusherMenu.DATA_FUEL_REMAINING_TENTHS -> clampShort(getFuelRemainingTenthsSeconds());
                case LavaCrusherMenu.DATA_FUEL_TOTAL_TENTHS -> clampShort(getFuelTotalTenthsSeconds());
                case LavaCrusherMenu.DATA_ACTIVE -> active ? 1 : 0;
                case LavaCrusherMenu.DATA_TIER -> tier().ordinal();
                case LavaCrusherMenu.DATA_LAVA_COAL_BONUS -> isLavaCoalBonusActive() ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int dataId, int value) {
            // Server-side container data is derived each tick; the client uses SimpleContainerData.
        }

        @Override
        public int getCount() {
            return LavaCrusherMenu.DATA_COUNT;
        }
    };

    public LavaCrusherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAVA_CRUSHER.get(), pos, state, RecipeType.SMELTING);
        this.items = NonNullList.withSize(SLOT_BONUS_RESULT + 1, ItemStack.EMPTY);
    }

    /** Tier of this crusher, derived from the block instance. */
    public LavaCrusherTier tier() {
        return getBlockState().getBlock() instanceof LavaCrusherBlock block
                ? block.tier()
                : LavaCrusherTier.BASE;
    }

    /** Live configured crushing speed percentage for this tier. */
    public int getConfiguredSpeedPercent() {
        return LavaInfusedConfig.getCrusherSpeedPercent(tier());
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
        return LavaInfusedConfig.isCrusherFuelAdjustmentEnabled();
    }

    /** Whether the crusher consumed fuel and crushed this tick. */
    public boolean isActivelyCrushing() {
        return active;
    }

    /** Items crushable from remaining fuel, in tenths of a cycle. */
    public int getItemsLeftTenths() {
        return clampShort(LavaCrusherMath.cyclesLeftTenths(
                fuelRemainingUnits, LavaCrusherMath.DEFAULT_CRUSH_TIME_TICKS));
    }

    /** Remaining fuel duration in tenths of a second at current speed. */
    public long getFuelRemainingTenthsSeconds() {
        return LavaCrusherMath.fuelDurationTenthsSeconds(fuelRemainingUnits, getCurrentSpeedPercent());
    }

    /** Total duration of the current fuel charge in tenths of a second at current speed. */
    public long getFuelTotalTenthsSeconds() {
        return LavaCrusherMath.fuelDurationTenthsSeconds(fuelTotalUnits, getCurrentSpeedPercent());
    }

    /** Crushing progress in permille (0..1000). */
    public int getProgressPermille() {
        return LavaCrusherMath.progressPermille(
                cookingProgressUnits,
                LavaCrusherMath.targetUnits(LavaCrusherMath.DEFAULT_CRUSH_TIME_TICKS));
    }

    /** Crushing progress in whole ticks for display. */
    public int getCookingProgressTicks() {
        return clampShort(cookingProgressUnits / LavaCrusherMath.UNITS_PER_TICK);
    }

    @Override
    public Component getDefaultName() {
        return Component.translatable(tier().translationKey());
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new LavaCrusherMenu(containerId, inventory, this, this.crusherData);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack itemStack) {
        if (slot == SLOT_RESULT || slot == SLOT_BONUS_RESULT) {
            return false;
        }
        if (slot == SLOT_INPUT) {
            return CrusherRecipes.isCrushable(itemStack.getItem());
        }
        if (slot == SLOT_FUEL) {
            return this.level != null
                    && itemStack.getBurnTime(RecipeType.SMELTING, this.level.fuelValues()) > 0;
        }
        return false;
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        if (direction == Direction.DOWN) {
            return SLOTS_FOR_DOWN;
        }
        return direction == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.cookingProgressUnits = Math.max(0L, input.getLongOr(TAG_PROGRESS_UNITS, 0L));
        this.fuelRemainingUnits = Math.max(0L, input.getLongOr(TAG_FUEL_REMAINING_UNITS, 0L));
        this.fuelTotalUnits = Math.max(this.fuelRemainingUnits, input.getLongOr(TAG_FUEL_TOTAL_UNITS, 0L));
        this.lavaCoalFuel = input.getBooleanOr(TAG_LAVA_COAL_FUEL, false) && this.fuelRemainingUnits > 0L;
        this.active = false;
        this.syncProgressMirror();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong(TAG_PROGRESS_UNITS, this.cookingProgressUnits);
        output.putLong(TAG_FUEL_REMAINING_UNITS, this.fuelRemainingUnits);
        output.putLong(TAG_FUEL_TOTAL_UNITS, this.fuelTotalUnits);
        output.putBoolean(TAG_LAVA_COAL_FUEL, this.lavaCoalFuel);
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
                crusherCookingResetJournal.updateSnapshots(transaction);
                crusherNeedsCookingReset = true;
            }
        }
    }

    /** Clears crushing progress and stops active processing, preserving stored fuel. */
    private void resetCookingProgress() {
        boolean hadProgress = cookingProgressUnits != 0L;
        cookingProgressUnits = 0L;
        active = false;
        if (hadProgress) {
            setChanged();
        }
    }

    /** Mirrors progress and fuel burn into the vanilla private fields read by Jade and vanilla data slots. */
    private void syncProgressMirror() {
        int total = LavaCrusherMath.DEFAULT_CRUSH_TIME_TICKS;
        int progress = Math.min(clampShort(cookingProgressUnits / LavaCrusherMath.UNITS_PER_TICK), total);
        this.dataAccess.set(DATA_COOKING_PROGRESS, progress);
        this.dataAccess.set(DATA_COOKING_TOTAL_TIME, total);

        int litRemaining = active
                ? LavaCrusherMath.litProgressPermille(fuelRemainingUnits, fuelTotalUnits)
                : 0;
        this.dataAccess.set(LavaCrusherMenu.DATA_LIT_PROGRESS, litRemaining);
        this.dataAccess.set(LavaCrusherMenu.DATA_LIT_TOTAL, litRemaining > 0 ? 1000 : 0);
    }

    private static int clampShort(long value) {
        return (int) Math.clamp(value, 0L, Short.MAX_VALUE);
    }

    /**
     * Server tick for a Lava-Infused crusher.
     *
     * <p>Fuel is only charged when the input has a crushing result and both the
     * normal and bonus output slots have room, and stored fuel pauses while
     * idle or blocked so no fuel is wasted. While a Lava-Infused Coal charge
     * burns, speed is boosted and finished items roll for an extra bonus
     * output.</p>
     */
    public static void serverTick(
            ServerLevel level, BlockPos pos, BlockState state, LavaCrusherBlockEntity entity) {
        boolean changed = false;
        int configuredSpeed = entity.getConfiguredSpeedPercent();
        boolean adjustFuel = entity.isFuelAdjustmentEnabled();

        ItemStack input = entity.items.get(SLOT_INPUT);
        ItemStack fuel = entity.items.get(SLOT_FUEL);

        ItemStack crushResult = input.isEmpty()
                ? ItemStack.EMPTY
                : CrusherRecipes.resultFor(input.getItem());

        if (crushResult.isEmpty() || !entity.isOutputCompatible(crushResult)) {
            // No valid crushing recipe: clear partial progress but keep stored fuel.
            if (entity.cookingProgressUnits != 0L) {
                entity.cookingProgressUnits = 0L;
                changed = true;
            }
            entity.active = false;
        } else {
            long targetUnits = LavaCrusherMath.targetUnits(LavaCrusherMath.DEFAULT_CRUSH_TIME_TICKS);

            // Both output slots must have room for a result before processing starts.
            if (!entity.canAcceptResult(crushResult)) {
                entity.active = false;
            } else {
                if (entity.fuelRemainingUnits <= 0L && !fuel.isEmpty()) {
                    boolean lavaCoal = fuel.is(ModItems.LAVA_INFUSED_COAL.get());
                    int burnTicks = LavaCoalBonus.machineBurnTicks(
                            entity.getBurnDuration(level.fuelValues(), fuel), lavaCoal);
                    long newFuelUnits = LavaCrusherMath.fuelUnits(burnTicks, configuredSpeed, adjustFuel);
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
                            break;
                        }
                        if (!entity.canAcceptResult(crushResult)) {
                            break;
                        }
                        boolean doubleOutput = lavaCoalBonus
                                && LavaCoalBonus.shouldDoubleOutput(level.getRandom().nextFloat());
                        burn(entity.items, input, crushResult, doubleOutput);
                        entity.cookingProgressUnits -= targetUnits;
                        changed = true;
                        if (input.isEmpty()) {
                            entity.cookingProgressUnits = 0L;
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

    private boolean isOutputCompatible(ItemStack crushResult) {
        return isSlotCompatible(SLOT_RESULT, crushResult) && isSlotCompatible(SLOT_BONUS_RESULT, crushResult);
    }

    private boolean isSlotCompatible(int slot, ItemStack crushResult) {
        ItemStack resultStack = this.items.get(slot);
        return resultStack.isEmpty() || ItemStack.isSameItemSameComponents(resultStack, crushResult);
    }

    private boolean canAcceptResult(ItemStack crushResult) {
        return canAcceptInSlot(SLOT_RESULT, crushResult) && canAcceptInSlot(SLOT_BONUS_RESULT, crushResult);
    }

    private boolean canAcceptInSlot(int slot, ItemStack crushResult) {
        ItemStack resultStack = this.items.get(slot);
        if (resultStack.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(resultStack, crushResult)) {
            return false;
        }
        int combined = resultStack.getCount() + crushResult.getCount();
        int maxResultCount = Math.min(this.getMaxStackSize(), crushResult.getMaxStackSize());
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

        inputItemStack.shrink(1);
    }
}
