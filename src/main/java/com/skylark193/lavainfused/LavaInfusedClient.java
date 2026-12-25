package com.skylark193.lavainfused;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/**
 * Client-only entry point. This class is never loaded on a dedicated server.
 */
@Mod(value = LavaInfused.MODID, dist = Dist.CLIENT)
public final class LavaInfusedClient {
    public LavaInfusedClient() {
        // Client-only registrations (renderers, key mappings, screens) go here.
    }
}
