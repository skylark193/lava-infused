package com.skylark193.lavainfused.creative;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.dust.DustCatalog;
import com.skylark193.lavainfused.item.ModItems;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Creative mode tab holding every block and item added by the mod.
 */
public final class ModCreativeTabs {
    /** Translation key for the creative tab title. */
    public static final String LAVA_INFUSED_TITLE_KEY = "itemGroup." + LavaInfused.MODID + ".lava_infused";

    /** Deferred register for all mod creative tabs. */
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LavaInfused.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LAVA_INFUSED_TAB =
            CREATIVE_MODE_TABS.register("lava_infused", () -> CreativeModeTab.builder()
                    .title(Component.translatable(LAVA_INFUSED_TITLE_KEY))
                    .icon(() -> new ItemStack(ModItems.LAVA_INFUSED_STONE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.LAVA_INFUSED_STONE.get());
                        output.accept(ModItems.LAVA_INFUSED_COBBLESTONE.get());
                        output.accept(ModItems.LAVA_INFUSED_DEEPSLATE.get());
                        output.accept(ModItems.LAVA_INFUSED_COBBLED_DEEPSLATE.get());
                        output.accept(ModItems.LAVA_INFUSED_COAL_ORE.get());
                        output.accept(ModItems.LAVA_INFUSED_REDSTONE_ORE.get());
                        output.accept(ModItems.LAVA_INFUSED_LAPIS_ORE.get());
                        output.accept(ModItems.LAVA_INFUSED_DIAMOND_ORE.get());
                        output.accept(ModItems.LAVA_INFUSED_COAL_BLOCK.get());
                        output.accept(ModItems.LAVA_INFUSED_REDSTONE_BLOCK.get());
                        output.accept(ModItems.LAVA_INFUSED_LAPIS_BLOCK.get());
                        output.accept(ModItems.LAVA_INFUSED_DIAMOND_BLOCK.get());
                        output.accept(ModItems.LAVA_INFUSED_COAL.get());
                        output.accept(ModItems.LAVA_INFUSED_REDSTONE.get());
                        output.accept(ModItems.LAVA_INFUSED_LAPIS_LAZULI.get());
                        output.accept(ModItems.LAVA_INFUSED_DIAMOND.get());
                        output.accept(ModItems.LAVA_INFUSED_FURNACE.get());
                        output.accept(ModItems.IRON_LAVA_INFUSED_FURNACE.get());
                        output.accept(ModItems.GOLD_LAVA_INFUSED_FURNACE.get());
                        output.accept(ModItems.DIAMOND_LAVA_INFUSED_FURNACE.get());
                        output.accept(ModItems.LAVA_INFUSED_CRUSHER.get());
                        output.accept(ModItems.IRON_LAVA_INFUSED_CRUSHER.get());
                        output.accept(ModItems.GOLD_LAVA_INFUSED_CRUSHER.get());
                        output.accept(ModItems.DIAMOND_LAVA_INFUSED_CRUSHER.get());
                        for (DustCatalog.DustEntry entry : DustCatalog.generatedEntries()) {
                            output.accept(entry.dustItem());
                        }
                    })
                    .build());

    private ModCreativeTabs() {}
}
