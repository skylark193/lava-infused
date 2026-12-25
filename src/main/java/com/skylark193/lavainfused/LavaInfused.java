package com.skylark193.lavainfused;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Common entry point for Lava-Infused.
 *
 * <p>This is a clean NeoForge mod skeleton: gameplay registries, events, and
 * content live in dedicated packages as they are added.</p>
 */
@Mod(LavaInfused.MODID)
public final class LavaInfused {
    /** Unique mod id; must match {@code mod_id} in {@code gradle.properties}. */
    public static final String MODID = "lavainfused";

    /** Human-readable mod name; must match {@code mod_name} in {@code gradle.properties}. */
    public static final String NAME = "Lava-Infused";

    /** Shared SLF4J logger. */
    public static final Logger LOGGER = LogUtils.getLogger();

    public LavaInfused(IEventBus modEventBus) {
        LOGGER.info("Initializing {} ({})", NAME, MODID);
    }
}
