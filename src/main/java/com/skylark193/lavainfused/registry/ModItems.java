package com.skylark193.lavainfused.registry;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LavaInfused.MODID);

    public static final DeferredItem<Item> LAVA_INFUSED_COAL = ITEMS.registerSimpleItem(
            "lava_infused_coal",
            () -> new Item.Properties());
    public static final DeferredItem<Item> LAVA_INFUSED_REDSTONE = ITEMS.registerSimpleItem(
            "lava_infused_redstone",
            () -> new Item.Properties());
    public static final DeferredItem<Item> LAVA_INFUSED_LAPIS_LAZULI = ITEMS.registerSimpleItem(
            "lava_infused_lapis_lazuli",
            () -> new Item.Properties());
    public static final DeferredItem<Item> LAVA_INFUSED_DIAMOND = ITEMS.registerSimpleItem(
            "lava_infused_diamond",
            () -> new Item.Properties());

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
