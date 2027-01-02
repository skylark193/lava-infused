package com.skylark193.lavainfused.furnace;

import com.skylark193.lavainfused.Config;
import com.skylark193.lavainfused.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Tiered lava furnace. Fuel is stored as an internal energy reserve (1 vanilla fuel tick = 1000 energy)
 * so that fuel burn time can be scaled live by the configured tier speed and fuel adjustment toggle.
 */
public class LavaInfusedFurnaceBlockEntity extends AbstractFurnaceBlockEntity implements ContainerData {
    public static final int DATA_COUNT = 12;
    public static final int DEFAULT_COOKING_GOAL = 20000;
    private static final int ENERGY_PER_FUEL_TICK = 1000;
    private static final int PROGRESS_PERMILLE_MAX = 1000;
    private static final int ENERGY_SCALE = 100;

    private int fuelEnergyRemaining;
    private int fuelEnergyTotal;
    private int cookingProgress;
    private int cookingGoal = DEFAULT_COOKING_GOAL;
    private @Nullable ResourceKey<Recipe<?>> trackedRecipeId;
    private ItemStack trackedInput = ItemStack.EMPTY;
    private boolean active = false;

    private final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> recipeCheck = RecipeManager.createCheck(RecipeType.SMELTING);

    public LavaInfusedFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAVA_INFUSED_FURNACE.get(), pos, state, RecipeType.SMELTING);
    }

    public FurnaceTier tier() {
        Block block = this.getBlockState().getBlock();
        if (block instanceof LavaInfusedFurnaceBlock furnaceBlock) {
            return furnaceBlock.tier();
        }
        return FurnaceTier.BASE;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.fuelEnergyRemaining = Math.max(0, input.getIntOr("fuel_energy_remaining", 0));
        this.fuelEnergyTotal = Math.max(this.fuelEnergyRemaining, input.getIntOr("fuel_energy_total", 0));
        this.cookingProgress = Math.max(0, input.getIntOr("cooking_progress", 0));
        int savedGoal = input.getIntOr("cooking_goal", DEFAULT_COOKING_GOAL);
        this.cookingGoal = savedGoal > 0 ? savedGoal : DEFAULT_COOKING_GOAL;
        this.trackedRecipeId = null;
        this.trackedInput = ItemStack.EMPTY;
        this.active = false;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("fuel_energy_remaining", this.fuelEnergyRemaining);
        output.putInt("fuel_energy_total", this.fuelEnergyTotal);
        output.putInt("cooking_progress", this.cookingProgress);
        output.putInt("cooking_goal", this.cookingGoal);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(this.getBlockState().getBlock().getDescriptionId());
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new LavaInfusedFurnaceMenu(containerId, inventory, this, this);
    }

    public void tick(ServerLevel level, BlockPos pos, BlockState state) {
        int speed = Config.speedPercent(this.tier());
        boolean adjust = Config.fuelAdjustmentEnabled();

        ItemStack input = this.items.get(SLOT_INPUT);
        ItemStack fuel = this.items.get(SLOT_FUEL);
        boolean changed = false;

        RecipeHolder<? extends AbstractCookingRecipe> recipe = null;
        if (!input.isEmpty()) {
            recipe = this.recipeCheck.getRecipeFor(new SingleRecipeInput(input), level).orElse(null);
        }

        boolean canSmelt = false;
        ItemStack result = ItemStack.EMPTY;
        if (recipe != null) {
            result = recipe.value().assemble(new SingleRecipeInput(input));
            canSmelt = !result.isEmpty() && canBurn(this.items, this.getMaxStackSize(), result);
        }

        if (recipe == null) {
            this.cookingProgress = 0;
            this.active = false;
            this.trackedRecipeId = null;
            this.trackedInput = ItemStack.EMPTY;
            this.cookingGoal = DEFAULT_COOKING_GOAL;
        } else {
            this.cookingGoal = Math.max(1, recipe.value().cookingTime()) * ENERGY_SCALE;
            if (this.trackedRecipeId != null
                    && (!this.trackedRecipeId.equals(recipe.id()) || !ItemStack.isSameItemSameComponents(this.trackedInput, input))) {
                this.cookingProgress = 0;
            }
            this.trackedRecipeId = recipe.id();
            this.trackedInput = input.copy();
            this.active = false;

            if (canSmelt) {
                if (this.fuelEnergyRemaining <= 0 && !fuel.isEmpty()) {
                    int baseBurnTicks = this.getBurnDuration(level.fuelValues(), fuel);
                    if (baseBurnTicks > 0) {
                        long energy = (long) baseBurnTicks * ENERGY_PER_FUEL_TICK;
                        int clampedEnergy = (int) Math.min(Integer.MAX_VALUE, energy);
                        this.fuelEnergyRemaining = clampedEnergy;
                        this.fuelEnergyTotal = clampedEnergy;
                        consumeFuel(this.items, fuel);
                        changed = true;
                    }
                }

                if (this.fuelEnergyRemaining > 0) {
                    int consume = adjust ? Math.max(1, speed * 10) : ENERGY_PER_FUEL_TICK;
                    consume = Math.min(consume, this.fuelEnergyRemaining);
                    this.fuelEnergyRemaining -= consume;
                    this.cookingProgress += speed;
                    this.active = true;

                    if (this.cookingProgress >= this.cookingGoal) {
                        this.cookingProgress -= this.cookingGoal;
                        if (this.cookingProgress < 0) {
                            this.cookingProgress = 0;
                        }
                        burn(this.items, input, result);
                        this.setRecipeUsed(recipe);
                        changed = true;
                    }
                }
            }
        }

        boolean lit = this.fuelEnergyRemaining > 0 && canSmelt;
        if (state.getValue(AbstractFurnaceBlock.LIT) != lit) {
            state = state.setValue(AbstractFurnaceBlock.LIT, lit);
            level.setBlock(pos, state, 3);
            changed = true;
        }

        if (changed) {
            setChanged(level, pos, state);
        }
    }

    public int speedPercent() {
        return Config.speedPercent(this.tier());
    }

    public boolean isFuelAdjustmentEnabled() {
        return Config.fuelAdjustmentEnabled();
    }

    /** Effective fuel ticks remaining at the current speed and fuel adjustment settings. */
    public int getLitTimeRemaining() {
        return this.effectiveTicks(this.fuelEnergyRemaining);
    }

    /** Effective total fuel ticks of the currently reserved fuel. */
    public int getLitTotalTime() {
        return this.effectiveTicks(this.fuelEnergyTotal);
    }

    private int effectiveTicks(int energy) {
        if (energy <= 0) {
            return 0;
        }
        if (Config.fuelAdjustmentEnabled()) {
            int speed = Math.max(1, Config.speedPercent(this.tier()));
            return (int) Math.ceil(energy / (10.0 * speed));
        }
        return (int) Math.ceil(energy / (double) ENERGY_PER_FUEL_TICK);
    }

    /** Number of items the currently reserved fuel can still smelt, assuming uninterrupted smelting. */
    public int getItemsLeftToBurn() {
        if (this.fuelEnergyRemaining <= 0 || this.cookingGoal <= 0) {
            return 0;
        }
        int speed = Config.speedPercent(this.tier());
        int cookTimeTicks = Math.max(1, this.cookingGoal / ENERGY_SCALE);
        double items;
        if (Config.fuelAdjustmentEnabled()) {
            items = Math.floor(this.fuelEnergyRemaining / (cookTimeTicks * 1000.0) + 1.0e-9);
        } else {
            items = Math.floor(this.fuelEnergyRemaining * (double) speed / (cookTimeTicks * 100000.0) + 1.0e-9);
        }
        if (items <= 0.0) {
            return 0;
        }
        return (int) Math.min(Short.MAX_VALUE, items);
    }

    public int getProgressPermille() {
        if (this.cookingGoal <= 0) {
            return 0;
        }
        int permille = (int) Math.floor((double) this.cookingProgress / (double) this.cookingGoal * PROGRESS_PERMILLE_MAX);
        return Math.max(0, Math.min(PROGRESS_PERMILLE_MAX, permille));
    }

    public boolean isActive() {
        return this.active;
    }

    public boolean hasReservedFuel() {
        return this.fuelEnergyRemaining > 0;
    }

    public int getTierOrdinal() {
        return this.tier().ordinal();
    }

    @Override
    public int getCount() {
        return DATA_COUNT;
    }

    @Override
    public int get(int id) {
        switch (id) {
            case 0: {
                int remaining = this.getLitTimeRemaining();
                int total = this.getLitTotalTime();
                if (total > Short.MAX_VALUE) {
                    return total <= 0 ? 0 : (int) Math.floor((double) remaining / (double) total * Short.MAX_VALUE);
                }
                return remaining;
            }
            case 1:
                return Math.min(this.getLitTotalTime(), Short.MAX_VALUE);
            case 2:
                return this.getProgressPermille();
            case 3:
                return PROGRESS_PERMILLE_MAX;
            case 4:
                return this.getLitTimeRemaining() & 0xFFFF;
            case 5:
                return (this.getLitTimeRemaining() >>> 16) & 0xFFFF;
            case 6:
                return this.getLitTotalTime() & 0xFFFF;
            case 7:
                return (this.getLitTotalTime() >>> 16) & 0xFFFF;
            case 8:
                return this.speedPercent();
            case 9:
                return Math.min(this.getItemsLeftToBurn(), Short.MAX_VALUE);
            case 10:
                return this.getTierOrdinal();
            case 11: {
                int flags = 0;
                if (this.hasReservedFuel()) {
                    flags |= 1;
                }
                if (this.active) {
                    flags |= 2;
                }
                if (this.isFuelAdjustmentEnabled()) {
                    flags |= 4;
                }
                if (this.active) {
                    flags |= 8;
                }
                return flags;
            }
            default:
                return 0;
        }
    }

    @Override
    public void set(int id, int value) {
        // Server-side data lives in this block entity directly; client-side data uses SimpleContainerData.
    }

    private static void consumeFuel(NonNullList<ItemStack> items, ItemStack fuel) {
        ItemStackTemplate remainder = fuel.getCraftingRemainder();
        fuel.shrink(1);
        if (fuel.isEmpty()) {
            items.set(SLOT_FUEL, remainder != null ? remainder.create() : ItemStack.EMPTY);
        }
    }

    private static boolean canBurn(NonNullList<ItemStack> items, int maxStackSize, ItemStack burnResult) {
        ItemStack resultItemStack = items.get(SLOT_RESULT);
        if (resultItemStack.isEmpty()) {
            return true;
        } else if (!ItemStack.isSameItemSameComponents(resultItemStack, burnResult)) {
            return false;
        } else {
            int resultCount = resultItemStack.getCount() + burnResult.getCount();
            int maxResultCount = Math.min(maxStackSize, burnResult.getMaxStackSize());
            return resultCount <= maxResultCount;
        }
    }

    private static void burn(NonNullList<ItemStack> items, ItemStack inputItemStack, ItemStack result) {
        ItemStack resultItemStack = items.get(SLOT_RESULT);
        if (resultItemStack.isEmpty()) {
            items.set(SLOT_RESULT, result.copy());
        } else {
            resultItemStack.grow(result.getCount());
        }

        if (inputItemStack.is(Items.WET_SPONGE) && !items.get(SLOT_FUEL).isEmpty() && items.get(SLOT_FUEL).is(Items.BUCKET)) {
            items.set(SLOT_FUEL, new ItemStack(Items.WATER_BUCKET));
        }

        inputItemStack.shrink(1);
    }
}
