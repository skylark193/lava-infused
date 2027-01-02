package com.skylark193.lavainfused.client;

import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceMenu;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LavaInfusedFurnaceScreen extends AbstractLavaInfusedMachineScreen<LavaInfusedFurnaceMenu> {
    public LavaInfusedFurnaceScreen(LavaInfusedFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected Component getInfoTitle() {
        return Component.translatable("gui.lavainfused.furnace.info_title");
    }

    @Override
    protected Component getInfoTooltip() {
        return Component.translatable("gui.lavainfused.furnace.info");
    }
}
