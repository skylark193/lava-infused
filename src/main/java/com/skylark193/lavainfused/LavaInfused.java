package com.skylark193.lavainfused;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.skylark193.lavainfused.block.ModBlocks;
import com.skylark193.lavainfused.block.entity.ModBlockEntities;
import com.skylark193.lavainfused.config.LavaInfusedConfig;
import com.skylark193.lavainfused.creative.ModCreativeTabs;
import com.skylark193.lavainfused.data.DataGenerators;
import com.skylark193.lavainfused.dust.DustRecipeInjector;
import com.skylark193.lavainfused.dust.DustRegistry;
import com.skylark193.lavainfused.dust.DynamicDustPack;
import com.skylark193.lavainfused.inventory.ModMenus;
import com.skylark193.lavainfused.item.ModItems;
import com.skylark193.lavainfused.world.ModFeatures;
import com.skylark193.lavainfused.world.RetroactiveGeneration;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Common entry point for Lava-Infused.
 *
 * <p>Registries, configuration, data generation, and world events are wired
 * here while content lives in dedicated packages.</p>
 */
@Mod(LavaInfused.MODID)
public final class LavaInfused {
    /** Unique mod id; must match {@code mod_id} in {@code gradle.properties}. */
    public static final String MODID = "lavainfused";

    /** Human-readable mod name; must match {@code mod_name} in {@code gradle.properties}. */
    public static final String NAME = "Lava-Infused";

    /** Shared SLF4J logger. */
    public static final Logger LOGGER = LogUtils.getLogger();

    public LavaInfused(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);

        // Runs last so dusts from every other mod are already in the item registry.
        modEventBus.addListener(EventPriority.LOWEST, DustRegistry::onRegister);
        modEventBus.addListener(DynamicDustPack::onAddPackFinders);

        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, LavaInfusedConfig.SPEC);

        modEventBus.addListener(DataGenerators::gatherClientData);
        modEventBus.addListener(DataGenerators::gatherServerData);

        NeoForge.EVENT_BUS.addListener(DustRecipeInjector::onModifyRecipeJsons);
        NeoForge.EVENT_BUS.addListener(RetroactiveGeneration::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(RetroactiveGeneration::onServerTick);
        NeoForge.EVENT_BUS.addListener(RetroactiveGeneration::onServerStopping);

        LOGGER.info("Initializing {} ({})", NAME, MODID);
    }
}
