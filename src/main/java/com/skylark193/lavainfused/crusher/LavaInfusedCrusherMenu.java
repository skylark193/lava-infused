package com.skylark193.lavainfused.crusher;

import com.skylark193.lavainfused.dust.DynamicDusts;
import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceMenu;
import com.skylark193.lavainfused.registry.ModMenus;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/**
 * Menu for the Lava-Infused Crusher. Reuses the furnace menu layout and synced data slots;
 * only the accepted input items differ (raw ores instead of furnace-smeltable items).
 */
public class LavaInfusedCrusherMenu extends LavaInfusedFurnaceMenu {
    public LavaInfusedCrusherMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.LAVA_INFUSED_CRUSHER_MENU.get(), containerId, inventory, container, data);
    }

    public LavaInfusedCrusherMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(3), new SimpleContainerData(DATA_COUNT));
    }

    @Override
    protected boolean canSmelt(ItemStack stack) {
        return DynamicDusts.isRawOre(stack);
    }
}
