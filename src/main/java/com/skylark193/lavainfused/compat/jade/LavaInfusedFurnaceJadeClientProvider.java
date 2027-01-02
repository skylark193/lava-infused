package com.skylark193.lavainfused.compat.jade;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum LavaInfusedFurnaceJadeClientProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final Identifier UID = Identifier.fromNamespaceAndPath(LavaInfused.MODID, "lava_furnace_stats");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        LavaInfusedFurnaceJadeProvider.INSTANCE.decodeFromData(accessor).ifPresent(data -> {
            tooltip.add(Component.translatable("jade.lavainfused.speed", data.speedPercent()), UID);
            tooltip.add(Component.translatable("jade.lavainfused.items_left", data.itemsLeft()), UID);
            if (data.litTotalTime() > 0) {
                tooltip.add(
                        Component.translatable("jade.lavainfused.fuel", data.litTimeRemaining() / 20, data.litTotalTime() / 20),
                        UID);
            }
            tooltip.add(Component.translatable("jade.lavainfused.progress", data.progressPermille() / 10), UID);
            tooltip.add(
                    Component.translatable(data.adjustEnabled()
                            ? "jade.lavainfused.fuel_adjust.on"
                            : "jade.lavainfused.fuel_adjust.off"),
                    UID);
            tooltip.add(
                    Component.translatable(data.active()
                            ? "jade.lavainfused.state.active"
                            : "jade.lavainfused.state.idle"),
                    UID);
        });
    }
}
