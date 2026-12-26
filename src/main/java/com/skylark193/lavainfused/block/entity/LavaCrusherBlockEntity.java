package com.skylark193.lavainfused.block.entity;

import com.skylark193.lavainfused.block.LavaCrusherBlock;
import com.skylark193.lavainfused.config.LavaInfusedConfig;
import com.skylark193.lavainfused.crusher.LavaCrusherMath;
import com.skylark193.lavainfused.crusher.LavaCrusherTier;
import com.skylark193.lavainfused.dust.DustCatalog;
import com.skylark193.lavainfused.inventory.LavaCrusherMenu;

import net.minecraft.core.BlockPos;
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
 * fuel-slot behaviour while replacing the cooking loop with raw-ore detection
 * through {@link DustCatalog} and a configurable units-based accelerator. Every
 * raw ore maps to one dust item and yields
 * {@link LavaCrusherMath#OUTPUT_COUNT} dusts per ore.</p>
 */
public class LavaCrusherBlockEntity extends AbstractFurnaceBlockEntity {
    private static final String TAG_PROGRESS_UNITS = "lava_crusher_progress_units";
    private static final String TAG_FUEL_REMAINING_UNITS = "lava_crusher_fuel_remaining_units";
    private static final String TAG_FUEL_TOTAL_UNITS = "lava_crusher_fuel_total_units";

    private long cookingProgressUnits;
    private long fuelRemainingUnits;
    private long fuelTotalUnits;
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
                case LavaCrusherMenu.DATA_SPEED_PERCENT -> getConfiguredSpeedPercent();
                case LavaCrusherMenu.DATA_FUEL_ADJUSTMENT -> isFuelAdjustmentEnabled() ? 1 : 0;
                case LavaCrusherMenu.DATA_ITEMS_LEFT_TENTHS -> clampShort(getItemsLeftTenths());
                case LavaCrusherMenu.DATA_FUEL_REMAINING_TENTHS -> clampShort(getFuelRemainingTenthsSeconds());
                case LavaCrusherMenu.DATA_FUEL_TOTAL_TENTHS -> clampShort(getFuelTotalTenthsSeconds());
                case LavaCrusherMenu.DATA_ACTIVE -> active ? 1 : 0;
                case LavaCrusherMenu.DATA_TIER -> tier().ordinal();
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
        return LavaCrusherMath.fuelDurationTenthsSeconds(fuelRemainingUnits, getConfiguredSpeedPercent());
    }

    /** Total duration of the current fuel charge in tenths of a second at current speed. */
    public long getFuelTotalTenthsSeconds() {
        return LavaCrusherMath.fuelDurationTenthsSeconds(fuelTotalUnits, getConfiguredSpeedPercent());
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
        if (slot == SLOT_RESULT) {
            return false;
        }
        if (slot == SLOT_INPUT) {
            return DustCatalog.entryForRawOre(itemStack.getItem()) != null;
        }
        if (slot == SLOT_FUEL) {
            return this.level != null
                    && itemStack.getBurnTime(RecipeType.SMELTING, this.level.fuelValues()) > 0;
        }
        return false;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.cookingProgressUnits = Math.max(0L, input.getLongOr(TAG_PROGRESS_UNITS, 0L));
        this.fuelRemainingUnits = Math.max(0L, input.getLongOr(TAG_FUEL_REMAINING_UNITS, 0L));
        this.fuelTotalUnits = Math.max(this.fuelRemainingUnits, input.getLongOr(TAG_FUEL_TOTAL_UNITS, 0L));
        this.active = false;
        this.syncProgressMirror();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong(TAG_PROGRESS_UNITS, this.cookingProgressUnits);
        output.putLong(TAG_FUEL_REMAINING_UNITS, this.fuelRemainingUnits);
        output.putLong(TAG_FUEL_TOTAL_UNITS, this.fuelTotalUnits);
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
     * <p>Fuel is only charged when the input is a crushable raw ore and the
     * output slot has room, and stored fuel pauses while idle or blocked so no
     * fuel is wasted.</p>
     */
    public static void serverTick(
            ServerLevel level, BlockPos pos, BlockState state, LavaCrusherBlockEntity entity) {
        boolean changed = false;
        int speed = entity.getConfiguredSpeedPercent();
        boolean adjustFuel = entity.isFuelAdjustmentEnabled();

        ItemStack input = entity.items.get(SLOT_INPUT);
        ItemStack fuel = entity.items.get(SLOT_FUEL);

        DustCatalog.DustEntry dustEntry = input.isEmpty()
                ? null
                : DustCatalog.entryForRawOre(input.getItem());
        ItemStack crushResult = dustEntry == null
                ? ItemStack.EMPTY
                : new ItemStack(dustEntry.dustItem(), LavaCrusherMath.OUTPUT_COUNT);

        if (dustEntry == null || crushResult.isEmpty() || !entity.isOutputCompatible(crushResult)) {
            // No valid raw ore recipe: clear partial progress but keep stored fuel.
            if (entity.cookingProgressUnits != 0L) {
                entity.cookingProgressUnits = 0L;
                changed = true;
            }
            entity.active = false;
        } else {
            long targetUnits = LavaCrusherMath.targetUnits(LavaCrusherMath.DEFAULT_CRUSH_TIME_TICKS);

            // Only actively process when the output can accept one full result.
            if (!entity.canAcceptResult(crushResult)) {
                entity.active = false;
            } else {
                if (entity.fuelRemainingUnits <= 0L && !fuel.isEmpty()) {
                    int burnTicks = entity.getBurnDuration(level.fuelValues(), fuel);
                    long newFuelUnits = LavaCrusherMath.fuelUnits(burnTicks, speed, adjustFuel);
                    if (newFuelUnits > 0L) {
                        consumeFuel(entity.items, fuel);
                        entity.fuelRemainingUnits = newFuelUnits;
                        entity.fuelTotalUnits = newFuelUnits;
                        changed = true;
                    }
                }

                if (entity.fuelRemainingUnits > 0L) {
                    long step = Math.min((long) speed, entity.fuelRemainingUnits);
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
                        burn(entity.items, input, crushResult);
                        entity.cookingProgressUnits -= targetUnits;
                        changed = true;
                        if (input.isEmpty()) {
                            entity.cookingProgressUnits = 0L;
                            break;
                        }
                    }

                    if (entity.fuelRemainingUnits <= 0L) {
                        entity.fuelTotalUnits = 0L;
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
        ItemStack resultStack = this.items.get(SLOT_RESULT);
        return resultStack.isEmpty() || ItemStack.isSameItemSameComponents(resultStack, crushResult);
    }

    private boolean canAcceptResult(ItemStack crushResult) {
        ItemStack resultStack = this.items.get(SLOT_RESULT);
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

    private static void burn(NonNullList<ItemStack> items, ItemStack inputItemStack, ItemStack result) {
        ItemStack resultItemStack = items.get(SLOT_RESULT);
        if (resultItemStack.isEmpty()) {
            items.set(SLOT_RESULT, result.copy());
        } else {
            resultItemStack.grow(result.getCount());
        }
        inputItemStack.shrink(1);
    }
}
