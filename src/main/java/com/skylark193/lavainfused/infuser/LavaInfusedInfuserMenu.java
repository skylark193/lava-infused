package com.skylark193.lavainfused.infuser;

import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceMenu;
import com.skylark193.lavainfused.machine.MachineSupport;
import com.skylark193.lavainfused.registry.ModMenus;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/**
 * Menu for the Lava-Infused Infuser. Reuses the furnace menu layout and synced data slots;
 * only the accepted input items differ (infusable vanilla materials).
 */
public class LavaInfusedInfuserMenu extends LavaInfusedFurnaceMenu {
    public LavaInfusedInfuserMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.LAVA_INFUSER_MENU.get(), containerId, inventory, container, data);
    }

    public LavaInfusedInfuserMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(MachineSupport.CONTAINER_SIZE), new SimpleContainerData(DATA_COUNT));
    }

    @Override
    protected boolean canSmelt(ItemStack stack) {
        return InfuserInputs.isInfusable(stack);
    }
}
