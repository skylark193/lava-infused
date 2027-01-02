package com.skylark193.lavainfused.registry;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.crusher.LavaInfusedCrusherMenu;
import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceMenu;
import com.skylark193.lavainfused.infuser.LavaInfusedInfuserMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, LavaInfused.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<LavaInfusedFurnaceMenu>> LAVA_INFUSED_FURNACE_MENU = MENUS.register(
            "lava_infused_furnace",
            () -> new MenuType<>(LavaInfusedFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<LavaInfusedCrusherMenu>> LAVA_INFUSED_CRUSHER_MENU = MENUS.register(
            "lava_infused_crusher",
            () -> new MenuType<>(LavaInfusedCrusherMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<LavaInfusedInfuserMenu>> LAVA_INFUSER_MENU = MENUS.register(
            "lava_infuser",
            () -> new MenuType<>(LavaInfusedInfuserMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenus() {
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
