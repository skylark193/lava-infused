package com.skylark193.lavainfused.dust;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Late item-registry hook that builds the dynamic dust catalog.
 */
public final class DustRegistry {
    private DustRegistry() {}

    /** Listener registered with {@code EventPriority.LOWEST} so other mods' items exist first. */
    public static void onRegister(RegisterEvent event) {
        if (!Registries.ITEM.equals(event.getRegistryKey())) {
            return;
        }
        Registry<Item> registry = event.getRegistry(Registries.ITEM);
        if (registry != null) {
            DustCatalog.buildAndRegister(registry);
        }
    }
}
