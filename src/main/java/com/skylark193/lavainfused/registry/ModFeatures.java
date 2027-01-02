package com.skylark193.lavainfused.registry;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.worldgen.LavaOreConfiguration;
import com.skylark193.lavainfused.worldgen.LavaOreFeature;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, LavaInfused.MODID);

    public static final DeferredHolder<Feature<?>, LavaOreFeature> LAVA_ORE = FEATURES.register(
            "lava_ore",
            () -> new LavaOreFeature(LavaOreConfiguration.CODEC));

    private ModFeatures() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }
}
