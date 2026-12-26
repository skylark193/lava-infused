package com.skylark193.lavainfused.item;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.block.ModBlocks;

import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Item registrations for Lava-Infused content.
 */
public final class ModItems {
    /** Deferred register for all mod items. */
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LavaInfused.MODID);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_STONE = ITEMS.registerSimpleBlockItem(
            "lava_infused_stone", ModBlocks.LAVA_INFUSED_STONE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_COBBLESTONE = ITEMS.registerSimpleBlockItem(
            "lava_infused_cobblestone", ModBlocks.LAVA_INFUSED_COBBLESTONE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_DEEPSLATE = ITEMS.registerSimpleBlockItem(
            "lava_infused_deepslate", ModBlocks.LAVA_INFUSED_DEEPSLATE);

    public static final DeferredItem<BlockItem> LAVA_INFUSED_COBBLED_DEEPSLATE = ITEMS.registerSimpleBlockItem(
            "lava_infused_cobbled_deepslate", ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE);

    private ModItems() {}
}
