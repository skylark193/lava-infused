package com.skylark193.lavainfused.client;

import com.skylark193.lavainfused.infuser.LavaInfusedInfuserMenu;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Screen for the Lava-Infused Infuser. Reuses the furnace screen layout, progress sprites and info
 * fly-out, only changing the fly-out title/tooltip translation keys.
 */
@OnlyIn(Dist.CLIENT)
public class LavaInfusedInfuserScreen extends AbstractLavaInfusedMachineScreen<LavaInfusedInfuserMenu> {
    public LavaInfusedInfuserScreen(LavaInfusedInfuserMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected Component getInfoTitle() {
        return Component.translatable("gui.lavainfused.infuser.info_title");
    }

    @Override
    protected Component getInfoTooltip() {
        return Component.translatable("gui.lavainfused.infuser.info");
    }

    @Override
    protected Component getActiveStateText() {
        return Component.translatable("gui.lavainfused.infuser.state.active");
    }

    @Override
    protected Component getIdleStateText() {
        return Component.translatable("gui.lavainfused.infuser.state.idle");
    }
}
