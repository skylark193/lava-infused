package com.skylark193.lavainfused.world;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Custom worldgen feature registrations. */
public final class ModFeatures {
    /** Deferred register for mod features. */
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, LavaInfused.MODID);

    public static final DeferredHolder<Feature<?>, LavaVeinReplacementFeature> LAVA_VEIN_REPLACEMENT =
            FEATURES.register("lava_vein_replacement",
                    () -> new LavaVeinReplacementFeature(LavaVeinReplacementConfig.CODEC));

    private ModFeatures() {}
}
