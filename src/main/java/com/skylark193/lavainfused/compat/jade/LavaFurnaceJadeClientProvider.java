package com.skylark193.lavainfused.compat.jade;

import com.skylark193.lavainfused.furnace.LavaFurnaceMath;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Renders the live Lava-Infused furnace stats sent by
 * {@link LavaFurnaceJadeServerData}.
 */
public final class LavaFurnaceJadeClientProvider implements IBlockComponentProvider {
    public static final LavaFurnaceJadeClientProvider INSTANCE = new LavaFurnaceJadeClientProvider();

    private LavaFurnaceJadeClientProvider() {}

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (data.getStringOr(LavaFurnaceJadeServerData.KEY_TIER, "").isEmpty()) {
            return;
        }

        int speedPercent = data.getIntOr(LavaFurnaceJadeServerData.KEY_SPEED_PERCENT, 100);
        boolean fuelAdjustment = data.getBooleanOr(LavaFurnaceJadeServerData.KEY_FUEL_ADJUSTMENT, false);
        boolean active = data.getBooleanOr(LavaFurnaceJadeServerData.KEY_ACTIVE, false);
        int itemsLeftTenths = data.getIntOr(LavaFurnaceJadeServerData.KEY_ITEMS_LEFT_TENTHS, 0);
        int fuelRemainingTenths = data.getIntOr(LavaFurnaceJadeServerData.KEY_FUEL_REMAINING_TENTHS, 0);
        int fuelTotalTenths = data.getIntOr(LavaFurnaceJadeServerData.KEY_FUEL_TOTAL_TENTHS, 0);
        int progressPermille = data.getIntOr(LavaFurnaceJadeServerData.KEY_PROGRESS_PERMILLE, 0);
        boolean lavaCoalBonus = data.getBooleanOr(LavaFurnaceJadeServerData.KEY_LAVA_COAL_BONUS, false);

        Component status = Component.translatable(active
                ? "tooltip.lavainfused.jade.status.smelting"
                : fuelRemainingTenths > 0
                        ? "tooltip.lavainfused.jade.status.paused"
                        : "tooltip.lavainfused.jade.status.idle");

        tooltip.add(Component.translatable("tooltip.lavainfused.jade.status", status));
        tooltip.add(Component.translatable("tooltip.lavainfused.jade.speed", speedPercent));
        if (lavaCoalBonus) {
            tooltip.add(Component.translatable("tooltip.lavainfused.jade.lava_coal_bonus"));
        }
        tooltip.add(Component.translatable("tooltip.lavainfused.jade.fuel_adjustment",
                Component.translatable(fuelAdjustment
                        ? "tooltip.lavainfused.jade.on"
                        : "tooltip.lavainfused.jade.off")));
        tooltip.add(Component.translatable("tooltip.lavainfused.jade.progress", progressPermille / 10));
        tooltip.add(Component.translatable("tooltip.lavainfused.jade.items_left",
                LavaFurnaceMath.formatTenths(itemsLeftTenths)));
        tooltip.add(Component.translatable("tooltip.lavainfused.jade.fuel",
                LavaFurnaceMath.formatTenthsSeconds(fuelRemainingTenths),
                LavaFurnaceMath.formatTenthsSeconds(fuelTotalTenths)));
    }

    @Override
    public Identifier getUid() {
        return LavaFurnaceJadePlugin.FURNACE_UID;
    }
}
