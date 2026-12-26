package com.skylark193.lavainfused.inventory;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Menu type registrations for Lava-Infused content.
 */
public final class ModMenus {
    /** Deferred register for all mod menu types. */
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, LavaInfused.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<LavaFurnaceMenu>> LAVA_FURNACE =
            MENUS.register("lava_furnace", () -> new MenuType<>(
                    LavaFurnaceMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<LavaCrusherMenu>> LAVA_CRUSHER =
            MENUS.register("lava_crusher", () -> new MenuType<>(
                    LavaCrusherMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));

    private ModMenus() {}
}
