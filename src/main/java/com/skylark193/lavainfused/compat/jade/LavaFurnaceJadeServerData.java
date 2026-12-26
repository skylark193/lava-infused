package com.skylark193.lavainfused.compat.jade;

import com.skylark193.lavainfused.block.entity.LavaFurnaceBlockEntity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

/**
 * Sends live Lava-Infused furnace stats to clients looking at the block with
 * Jade.
 */
public final class LavaFurnaceJadeServerData implements IServerDataProvider<BlockAccessor> {
    public static final LavaFurnaceJadeServerData INSTANCE = new LavaFurnaceJadeServerData();

    public static final String KEY_SPEED_PERCENT = "lavainfused:speed_percent";
    public static final String KEY_FUEL_ADJUSTMENT = "lavainfused:fuel_adjustment";
    public static final String KEY_ACTIVE = "lavainfused:active";
    public static final String KEY_ITEMS_LEFT_TENTHS = "lavainfused:items_left_tenths";
    public static final String KEY_FUEL_REMAINING_TENTHS = "lavainfused:fuel_remaining_tenths";
    public static final String KEY_FUEL_TOTAL_TENTHS = "lavainfused:fuel_total_tenths";
    public static final String KEY_PROGRESS_PERMILLE = "lavainfused:progress_permille";
    public static final String KEY_TIER = "lavainfused:tier";
    public static final String KEY_LAVA_COAL_BONUS = "lavainfused:lava_coal_bonus";

    private LavaFurnaceJadeServerData() {}

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof LavaFurnaceBlockEntity furnace)) {
            return;
        }
        data.putInt(KEY_SPEED_PERCENT, furnace.getCurrentSpeedPercent());
        data.putBoolean(KEY_FUEL_ADJUSTMENT, furnace.isFuelAdjustmentEnabled());
        data.putBoolean(KEY_ACTIVE, furnace.isActivelySmelting());
        data.putInt(KEY_ITEMS_LEFT_TENTHS, clampToInt(furnace.getItemsLeftTenths()));
        data.putInt(KEY_FUEL_REMAINING_TENTHS, clampToInt(furnace.getFuelRemainingTenthsSeconds()));
        data.putInt(KEY_FUEL_TOTAL_TENTHS, clampToInt(furnace.getFuelTotalTenthsSeconds()));
        data.putInt(KEY_PROGRESS_PERMILLE, furnace.getProgressPermille());
        data.putString(KEY_TIER, furnace.tier().id());
        data.putBoolean(KEY_LAVA_COAL_BONUS, furnace.isLavaCoalBonusActive());
    }

    @Override
    public boolean shouldRequestData(BlockAccessor accessor) {
        return accessor.getBlockEntity() instanceof LavaFurnaceBlockEntity;
    }

    @Override
    public Identifier getUid() {
        return LavaFurnaceJadePlugin.FURNACE_UID;
    }

    private static int clampToInt(long value) {
        return (int) Math.clamp(value, 0L, Integer.MAX_VALUE);
    }
}
