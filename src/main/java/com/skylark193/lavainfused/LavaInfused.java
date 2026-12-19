package com.skylark193.lavainfused;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.skylark193.lavainfused.gametest.ModGameTests;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Main mod entry point for Lava Infused.
 *
 * <p>The mod id here must match {@code mod_id} in {@code gradle.properties}, the resource
 * namespaces, and the {@code modId} entry in {@code META-INF/neoforge.mods.toml}.</p>
 */
@Mod(LavaInfused.MODID)
public class LavaInfused {
    public static final String MODID = "lavainfused";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LavaInfused(IEventBus modEventBus) {
        // Register GameTest function bodies on the mod event bus.
        ModGameTests.TEST_FUNCTIONS.register(modEventBus);

        LOGGER.info("Lava Infused loaded");
    }
}
